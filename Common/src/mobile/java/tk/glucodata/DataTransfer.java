/*      This file is part of Juggluco, an Android app to receive and display         */
/*      glucose values from Freestyle Libre 2 and 3 sensors.                         */
/*                                                                                   */
/*      Juggluco is free software: you can redistribute it and/or modify             */
/*      it under the terms of the GNU General Public License as published            */
/*      by the Free Software Foundation, either version 3 of the License, or         */
/*      (at your option) any later version.                                          */

package tk.glucodata;

import static tk.glucodata.MainActivity.REQUEST_BACKUP_OPEN;
import static tk.glucodata.MainActivity.REQUEST_BACKUP_SAVE;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.DocumentsContract;
import android.text.format.Formatter;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Export of settings and data to a ZIP file and import of such a file.
 *
 * Export uses the Storage Access Framework (ACTION_CREATE_DOCUMENT), so the
 * user can store the ZIP on the device, on an SD card or in any installed
 * cloud provider such as Google Drive. No Google libraries are needed.
 *
 * Import extracts the chosen parts into a staging directory and quits the
 * app. {@link DataTransferPending#apply} swaps the files in at the next start,
 * because the native library keeps them memory mapped while the app runs.
 *
 * ZIP layout: {@code manifest.json} first, then {@code files/<path below
 * getFilesDir()>} and {@code prefs/<name>.xml}.
 */
public final class DataTransfer {
    private static final String LOG_ID = "DataTransfer";
    private static final int FORMAT = 1;
    private static final String MANIFEST = "manifest.json";
    private static final String FILES_PREFIX = "files/";
    private static final String PREFS_PREFIX = "prefs/";
    private static final int MAX_MANIFEST = 1 << 20;

    private static final AtomicBoolean busy = new AtomicBoolean(false);

    private static final class Category {
        final String id;
        final int label;
        final String[] files; // top level names in getFilesDir()
        final boolean prefs;

        Category(String id, int label, boolean prefs, String... files) {
            this.id = id;
            this.label = label;
            this.files = files;
            this.prefs = prefs;
        }
    }

    private static final Category[] CATEGORIES = {
            new Category("settings", R.string.dt_cat_settings, true, "settings.dat", "privkey.pem", "fullchain.pem", "additions"),
            new Category("connections", R.string.dt_cat_connections, false, "backup.dat", "orbackup.dat"),
            new Category("glucose", R.string.dt_cat_glucose, false, "sensors"),
            new Category("amounts", R.string.dt_cat_amounts, false, "nums", "meals.dat"),
    };

    private static final String[] EXCLUDED_PREFS = {"com.google", "androidx.", "WebView", "com.android."};

    /** One file to put in the ZIP. */
    private static final class Item {
        final Category category;
        final File file;
        final String entry;

        Item(Category category, File file, String entry) {
            this.category = category;
            this.file = file;
            this.entry = entry;
        }
    }

    private static List<Category> exportSelection = null;
    private static Uri importUri = null;

    private DataTransfer() {
    }

    private static Category categoryById(String id) {
        for (Category c : CATEGORIES)
            if (c.id.equals(id))
                return c;
        return null;
    }

    private static Category categoryOfFile(String top) {
        for (Category c : CATEGORIES)
            for (String f : c.files)
                if (f.equals(top))
                    return c;
        return null;
    }

    // ------------------------------------------------------------------ helpers

    private static void collect(Category category, File file, String entry, List<Item> out) {
        if (file.isDirectory()) {
            final File[] children = file.listFiles();
            if (children == null)
                return;
            for (File child : children)
                collect(category, child, entry + "/" + child.getName(), out);
        } else if (file.isFile()) {
            out.add(new Item(category, file, entry));
        }
    }

    private static List<Item> items(Context context, Category category) {
        final List<Item> out = new ArrayList<>();
        final File filesDir = context.getFilesDir();
        for (String name : category.files)
            collect(category, new File(filesDir, name), FILES_PREFIX + name, out);
        if (category.prefs) {
            final File[] prefs = DataTransferPending.sharedPrefsDir(context).listFiles();
            if (prefs != null) {
                for (File pref : prefs) {
                    final String name = pref.getName();
                    if (!pref.isFile() || !name.endsWith(".xml"))
                        continue;
                    boolean excluded = false;
                    for (String start : EXCLUDED_PREFS)
                        if (name.startsWith(start))
                            excluded = true;
                    if (!excluded)
                        out.add(new Item(category, pref, PREFS_PREFIX + name));
                }
            }
        }
        return out;
    }

    private static long bytes(List<Item> list) {
        long total = 0;
        for (Item item : list)
            total += item.file.length();
        return total;
    }

    private static String deviceName(Context context) {
        String name = null;
        try {
            name = android.provider.Settings.Global.getString(context.getContentResolver(), "device_name");
        } catch (Throwable th) {
            Log.stack(LOG_ID, "device_name", th);
        }
        if (name == null || name.trim().isEmpty())
            name = Build.MODEL;
        if (name == null)
            name = "device";
        name = name.trim().replaceAll("[^A-Za-z0-9._-]+", "_");
        return name.isEmpty() ? "device" : name;
    }

    private static String versionText(String name, long code) {
        return name + " (" + code + ")";
    }

    private static AlertDialog showBusy(Activity activity) {
        return new AlertDialog.Builder(activity)
                .setMessage(R.string.dt_working)
                .setCancelable(false)
                .show();
    }

    private static void dismiss(AlertDialog dialog) {
        try {
            dialog.dismiss();
        } catch (Throwable th) {
            Log.stack(LOG_ID, "dismiss", th);
        }
    }

    /**
     * Shows a dialog with one checkbox per category.
     */
    private static void showSelection(Activity activity, int title, String message, List<Category> cats, long[] sizes,
                                      int okLabel, SelectionListener listener) {
        final int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        final LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad / 2, pad, 0);
        final TextView text = new TextView(activity);
        text.setText(message);
        layout.addView(text);
        final List<CheckBox> boxes = new ArrayList<>();
        for (int i = 0; i < cats.size(); i++) {
            final CheckBox box = new CheckBox(activity);
            box.setText(activity.getString(cats.get(i).label) + " (" + Formatter.formatShortFileSize(activity, sizes[i]) + ")");
            box.setChecked(true);
            layout.addView(box);
            boxes.add(box);
        }
        final android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        scroll.addView(layout);
        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(scroll)
                .setPositiveButton(okLabel, null)
                .setNegativeButton(R.string.cancel, (d, w) -> listener.selected(null))
                .setOnCancelListener(d -> listener.selected(null))
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            final List<Category> chosen = new ArrayList<>();
            for (int i = 0; i < boxes.size(); i++)
                if (boxes.get(i).isChecked())
                    chosen.add(cats.get(i));
            if (chosen.isEmpty()) {
                Applic.Toaster(R.string.dt_import_nothing);
                return;
            }
            dialog.dismiss();
            listener.selected(chosen);
        });
    }

    private interface SelectionListener {
        /** @param chosen null when cancelled */
        void selected(List<Category> chosen);
    }

    // ------------------------------------------------------------------ export

    public static void startExport(MainActivity activity) {
        if (busy.get()) {
            return;
        }
        final List<Category> cats = new ArrayList<>();
        final List<Long> sizeList = new ArrayList<>();
        for (Category c : CATEGORIES) {
            final List<Item> list = items(activity, c);
            if (!list.isEmpty()) {
                cats.add(c);
                sizeList.add(bytes(list));
            }
        }
        if (cats.isEmpty()) {
            Applic.Toaster(R.string.dt_import_nothing);
            return;
        }
        final long[] sizes = new long[cats.size()];
        for (int i = 0; i < sizes.length; i++)
            sizes[i] = sizeList.get(i);
        showSelection(activity, R.string.dt_export_title, activity.getString(R.string.dt_export_message), cats, sizes,
                R.string.dt_export_button, chosen -> {
                    if (chosen == null)
                        return;
                    chooseLocation(activity, R.string.dt_location_export, location -> {
                        exportSelection = chosen;
                        final String name = deviceName(activity) + "_" + new SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US).format(new Date()) + ".zip";
                        final Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("application/zip");
                        intent.putExtra(Intent.EXTRA_TITLE, name);
                        if (location.hint != null)
                            intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, location.hint);
                        if (location.toast != 0)
                            Applic.Toaster(location.toast);
                        try {
                            activity.startActivityForResult(intent, REQUEST_BACKUP_SAVE);
                        } catch (Throwable th) {
                            Log.stack(LOG_ID, "CREATE_DOCUMENT", th);
                            exportSelection = null;
                            Applic.Toaster(R.string.dt_export_failed);
                        }
                    });
                });
    }

    // ------------------------------------------------------------------ location

    private static final String AUTH_STORAGE = "com.android.externalstorage.documents";

    /** A place where the ZIP is saved or read. {@code hint} is where the system file picker starts. */
    private static final class Location {
        final int label;
        final Uri hint;
        final int toast;

        Location(int label, Uri hint, int toast) {
            this.label = label;
            this.hint = hint;
            this.toast = toast;
        }
    }

    private interface LocationListener {
        void chosen(Location location);
    }

    /**
     * Asks where the ZIP is stored: phone storage, SD card (only when one is mounted),
     * Google Drive or elsewhere. The system file picker is then opened at that place;
     * the user can still switch to another one through its menu.
     */
    private static void chooseLocation(Activity activity, int title, LocationListener listener) {
        final List<Location> locations = new ArrayList<>();
        final List<String> labels = new ArrayList<>();
        locations.add(new Location(R.string.dt_location_phone, DocumentsContract.buildDocumentUri(AUTH_STORAGE, "primary:Download"), 0));
        try {
            final android.os.storage.StorageManager manager = activity.getSystemService(android.os.storage.StorageManager.class);
            if (manager != null) {
                for (android.os.storage.StorageVolume volume : manager.getStorageVolumes()) {
                    if (!volume.isPrimary() && volume.isRemovable() && volume.getUuid() != null
                            && android.os.Environment.MEDIA_MOUNTED.equals(volume.getState())) {
                        locations.add(new Location(R.string.dt_location_sd, DocumentsContract.buildDocumentUri(AUTH_STORAGE, volume.getUuid() + ":"), 0));
                        break;
                    }
                }
            }
        } catch (Throwable th) {
            Log.stack(LOG_ID, "storage volumes", th);
        }
        locations.add(new Location(R.string.dt_location_drive, null, R.string.dt_location_drive_hint));
        locations.add(new Location(R.string.dt_location_other, null, 0));
        for (Location location : locations)
            labels.add(activity.getString(location.label));
        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setItems(labels.toArray(new String[0]), (d, which) -> listener.chosen(locations.get(which)))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private static void runExport(MainActivity activity, Uri uri, List<Category> chosen) {
        if (!busy.compareAndSet(false, true)) {
            return;
        }
        final AlertDialog progress = showBusy(activity);
        new Thread(() -> {
            boolean ok = false;
            try {
                final List<Item> all = new ArrayList<>();
                final JSONArray catJson = new JSONArray();
                for (Category c : chosen) {
                    final List<Item> list = items(activity, c);
                    all.addAll(list);
                    final JSONObject o = new JSONObject();
                    o.put("id", c.id);
                    o.put("bytes", bytes(list));
                    o.put("files", list.size());
                    catJson.put(o);
                }
                final JSONObject manifest = new JSONObject();
                manifest.put("format", FORMAT);
                manifest.put("app", activity.getPackageName());
                manifest.put("versionName", BuildConfig.VERSION_NAME);
                manifest.put("versionCode", BuildConfig.VERSION_CODE);
                manifest.put("wear", Applic.isWearable);
                manifest.put("device", deviceName(activity));
                manifest.put("created", System.currentTimeMillis());
                manifest.put("sdk", Build.VERSION.SDK_INT);
                manifest.put("categories", catJson);

                try (OutputStream raw = activity.getContentResolver().openOutputStream(uri, "w")) {
                    if (raw == null)
                        throw new IOException("no output stream");
                    final ZipOutputStream zip = new ZipOutputStream(new BufferedOutputStream(raw));
                    zip.putNextEntry(new ZipEntry(MANIFEST));
                    zip.write(manifest.toString(1).getBytes(StandardCharsets.UTF_8));
                    zip.closeEntry();
                    final byte[] buf = new byte[64 * 1024];
                    for (Item item : all) {
                        final ZipEntry entry = new ZipEntry(item.entry);
                        entry.setTime(item.file.lastModified());
                        zip.putNextEntry(entry);
                        try (InputStream in = new FileInputStream(item.file)) {
                            int len;
                            while ((len = in.read(buf)) > 0)
                                zip.write(buf, 0, len);
                        }
                        zip.closeEntry();
                    }
                    zip.finish();
                    zip.flush();
                }
                ok = true;
            } catch (Throwable th) {
                Log.stack(LOG_ID, "export", th);
                try {
                    DocumentsContract.deleteDocument(activity.getContentResolver(), uri);
                } catch (Throwable ignored) {
                }
            } finally {
                busy.set(false);
            }
            final boolean success = ok;
            activity.runOnUiThread(() -> {
                dismiss(progress);
                Applic.Toaster(success ? R.string.dt_export_done : R.string.dt_export_failed);
            });
        }, "DataTransferExport").start();
    }

    // ------------------------------------------------------------------ import

    public static void startImport(MainActivity activity) {
        if (busy.get()) {
            return;
        }
        chooseLocation(activity, R.string.dt_location_import, location -> {
            final Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/zip", "application/x-zip-compressed", "application/octet-stream"});
            if (location.hint != null)
                intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, location.hint);
            if (location.toast != 0)
                Applic.Toaster(location.toast);
            try {
                activity.startActivityForResult(intent, REQUEST_BACKUP_OPEN);
            } catch (Throwable th) {
                Log.stack(LOG_ID, "OPEN_DOCUMENT", th);
                Applic.Toaster(R.string.dt_import_failed);
            }
        });
    }

    public static boolean onActivityResult(MainActivity activity, int requestCode, int resultCode, Intent data) {
        final Uri uri = (resultCode == Activity.RESULT_OK && data != null) ? data.getData() : null;
        if (requestCode == REQUEST_BACKUP_SAVE) {
            final List<Category> chosen = exportSelection;
            exportSelection = null;
            if (uri != null && chosen != null)
                runExport(activity, uri, chosen);
            return true;
        }
        if (requestCode == REQUEST_BACKUP_OPEN) {
            if (uri != null)
                runScan(activity, uri);
            return true;
        }
        return false;
    }

    /** Reads manifest.json (first entry). Returns null when this is not a usable backup. */
    private static JSONObject readManifest(Context context, Uri uri) throws Exception {
        try (InputStream raw = context.getContentResolver().openInputStream(uri)) {
            if (raw == null)
                return null;
            final ZipInputStream zip = new ZipInputStream(new BufferedInputStream(raw));
            final ZipEntry entry = zip.getNextEntry();
            if (entry == null || !MANIFEST.equals(entry.getName()))
                return null;
            final ByteArrayOutputStream bos = new ByteArrayOutputStream();
            final byte[] buf = new byte[4096];
            int len;
            while ((len = zip.read(buf)) > 0) {
                bos.write(buf, 0, len);
                if (bos.size() > MAX_MANIFEST)
                    return null;
            }
            final JSONObject manifest = new JSONObject(new String(bos.toByteArray(), StandardCharsets.UTF_8));
            if (!manifest.has("format") || !manifest.has("categories"))
                return null;
            return manifest;
        }
    }

    private static void runScan(MainActivity activity, Uri uri) {
        if (!busy.compareAndSet(false, true)) {
            return;
        }
        final AlertDialog progress = showBusy(activity);
        new Thread(() -> {
            JSONObject manifest = null;
            int error = 0;
            try {
                manifest = readManifest(activity, uri);
                if (manifest == null) {
                    error = R.string.dt_import_not_juggluco;
                } else if (manifest.getInt("format") > FORMAT || manifest.optInt("versionCode", 0) > BuildConfig.VERSION_CODE) {
                    error = R.string.dt_import_newer;
                } else if (manifest.optBoolean("wear", false) != Applic.isWearable) {
                    error = R.string.dt_import_wrong_device;
                }
            } catch (Throwable th) {
                Log.stack(LOG_ID, "scan", th);
                error = R.string.dt_import_not_juggluco;
            } finally {
                busy.set(false);
            }
            final JSONObject man = manifest;
            final int err = error;
            activity.runOnUiThread(() -> {
                dismiss(progress);
                if (err != 0) {
                    Applic.Toaster(err);
                    return;
                }
                try {
                    askImport(activity, uri, man);
                } catch (Throwable th) {
                    Log.stack(LOG_ID, "askImport", th);
                    Applic.Toaster(R.string.dt_import_not_juggluco);
                }
            });
        }, "DataTransferScan").start();
    }

    private static void askImport(MainActivity activity, Uri uri, JSONObject manifest) throws Exception {
        final JSONArray array = manifest.getJSONArray("categories");
        final List<Category> cats = new ArrayList<>();
        final List<Long> sizeList = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            final JSONObject o = array.getJSONObject(i);
            final Category c = categoryById(o.optString("id"));
            if (c != null) {
                cats.add(c);
                sizeList.add(o.optLong("bytes", 0));
            }
        }
        if (cats.isEmpty()) {
            Applic.Toaster(R.string.dt_import_nothing);
            return;
        }
        final long[] sizes = new long[cats.size()];
        for (int i = 0; i < sizes.length; i++)
            sizes[i] = sizeList.get(i);
        final String when = DateFormat.getDateTimeInstance().format(new Date(manifest.optLong("created", 0)));
        final String message = activity.getString(R.string.dt_import_message, manifest.optString("device", "?"), when,
                versionText(manifest.optString("versionName", "?"), manifest.optLong("versionCode", 0)));
        showSelection(activity, R.string.dt_import_title, message, cats, sizes, R.string.dt_import_button, chosen -> {
            if (chosen != null)
                runStage(activity, uri, chosen, sizes, cats);
        });
    }

    /** Checks an entry name coming from the ZIP. Returns the path below the staging directory or null. */
    private static String safeName(String name) {
        if (name.isEmpty() || name.startsWith("/") || name.contains("\\") || name.contains("\0"))
            return null;
        for (String part : name.split("/", -1))
            if (part.isEmpty() || part.equals(".") || part.equals(".."))
                return null;
        return name;
    }

    private static void runStage(MainActivity activity, Uri uri, List<Category> chosen, long[] sizes, List<Category> cats) {
        if (!busy.compareAndSet(false, true)) {
            return;
        }
        final AlertDialog progress = showBusy(activity);
        new Thread(() -> {
            int error = 0;
            final File pending = DataTransferPending.pendingDir(activity);
            try {
                long needed = 0;
                for (int i = 0; i < cats.size(); i++)
                    if (chosen.contains(cats.get(i)))
                        needed += sizes[i];
                DataTransferPending.deleteRecursive(pending);
                if (!pending.mkdirs() && !pending.isDirectory())
                    throw new IOException("cannot create " + pending);
                if (pending.getUsableSpace() < needed + 8L * 1024 * 1024) {
                    error = R.string.dt_import_nospace;
                } else {
                    final int count = stage(activity, uri, chosen, pending);
                    if (count == 0) {
                        error = R.string.dt_import_nothing;
                    } else {
                        try (FileOutputStream ready = new FileOutputStream(new File(pending, DataTransferPending.READY))) {
                            ready.write('1');
                            ready.getFD().sync();
                        }
                    }
                }
            } catch (Throwable th) {
                Log.stack(LOG_ID, "stage", th);
                error = R.string.dt_import_failed;
            } finally {
                busy.set(false);
            }
            final int err = error;
            if (err != 0)
                DataTransferPending.deleteRecursive(pending);
            activity.runOnUiThread(() -> {
                dismiss(progress);
                if (err != 0) {
                    Applic.Toaster(err);
                    return;
                }
                new AlertDialog.Builder(activity)
                        .setMessage(R.string.dt_import_ready)
                        .setCancelable(false)
                        .setPositiveButton(R.string.ok, (d, w) -> closeApp(activity))
                        .show();
            });
        }, "DataTransferStage").start();
    }

    /** Extracts the selected entries below {@code pending}. Returns the number of files written. */
    private static int stage(Context context, Uri uri, List<Category> chosen, File pending) throws Exception {
        final String root = pending.getCanonicalPath() + File.separator;
        int count = 0;
        try (InputStream raw = context.getContentResolver().openInputStream(uri)) {
            if (raw == null)
                throw new IOException("no input stream");
            final ZipInputStream zip = new ZipInputStream(new BufferedInputStream(raw));
            final byte[] buf = new byte[64 * 1024];
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                final String name = entry.getName();
                if (entry.isDirectory() || MANIFEST.equals(name))
                    continue;
                if (safeName(name) == null) {
                    Log.i(LOG_ID, "skipped unsafe entry name");
                    continue;
                }
                final String target;
                if (name.startsWith(FILES_PREFIX)) {
                    final String rel = name.substring(FILES_PREFIX.length());
                    final int slash = rel.indexOf('/');
                    final Category c = categoryOfFile(slash < 0 ? rel : rel.substring(0, slash));
                    if (c == null || !chosen.contains(c))
                        continue;
                    target = DataTransferPending.FILES + "/" + rel;
                } else if (name.startsWith(PREFS_PREFIX)) {
                    final String rel = name.substring(PREFS_PREFIX.length());
                    if (rel.contains("/") || !rel.endsWith(".xml") || !chosen.contains(categoryById("settings")))
                        continue;
                    target = DataTransferPending.PREFS + "/" + rel;
                } else {
                    continue;
                }
                final File out = new File(pending, target);
                if (!out.getCanonicalPath().startsWith(root))
                    continue;
                out.getParentFile().mkdirs();
                try (OutputStream os = new FileOutputStream(out)) {
                    int len;
                    while ((len = zip.read(buf)) > 0)
                        os.write(buf, 0, len);
                }
                if (entry.getTime() > 0)
                    out.setLastModified(entry.getTime());
                count++;
            }
        }
        return count;
    }

    private static void closeApp(Activity activity) {
        activity.finishAffinity();
        keeprunning.stop();
        Applic.postDelayed(() -> System.exit(0), 500);
    }
}
