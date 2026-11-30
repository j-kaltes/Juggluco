/*      This file is part of Juggluco, an Android app to receive and display         */
/*      glucose values from Freestyle Libre 2 and 3 sensors.                         */
/*                                                                                   */
/*      Juggluco is free software: you can redistribute it and/or modify             */
/*      it under the terms of the GNU General Public License as published            */
/*      by the Free Software Foundation, either version 3 of the License, or         */
/*      (at your option) any later version.                                          */

package tk.glucodata;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Applies a staged "import data" request.
 *
 * The native library keeps the settings, sensor and amount files memory mapped
 * for the whole life of the process, so they can not be replaced while the app
 * is running. {@code DataTransfer} (phone version) therefore extracts the
 * chosen part of an exported ZIP into {@code no_backup/pending_import} and
 * quits. This class runs from {@link Applic#onCreate()}, before any native or
 * SharedPreferences access, and moves the staged files into place.
 *
 * Layout of the staging directory:
 * <pre>
 *   pending_import/files/&lt;name&gt;  replaces getFilesDir()/&lt;name&gt; (file or directory)
 *   pending_import/prefs/&lt;x&gt;.xml replaces shared_prefs/&lt;x&gt;.xml
 *   pending_import/ready          written last; without it nothing is applied
 * </pre>
 * The data that is replaced is kept in {@code no_backup/previous_data} (one
 * generation) so a wrong import can be undone by hand.
 */
public final class DataTransferPending {
    private static final String LOG_ID = "DataTransferPending";
    public static final String PENDING_DIR = "pending_import";
    public static final String PREVIOUS_DIR = "previous_data";
    public static final String READY = "ready";
    public static final String FILES = "files";
    public static final String PREFS = "prefs";

    private DataTransferPending() {
    }

    public static File pendingDir(Context context) {
        return new File(context.getNoBackupFilesDir(), PENDING_DIR);
    }

    public static File sharedPrefsDir(Context context) {
        return new File(context.getFilesDir().getParentFile(), "shared_prefs");
    }

    /** Called very early from Applic.onCreate(). Never throws. */
    static void apply(Context context) {
        try {
            final File pending = pendingDir(context);
            if (!pending.exists())
                return;
            if (!new File(pending, READY).isFile()) {
                android.util.Log.w(LOG_ID, "incomplete staged import, discarding");
                deleteRecursive(pending);
                return;
            }
            final File previous = new File(context.getNoBackupFilesDir(), PREVIOUS_DIR);
            deleteRecursive(previous);
            int replaced = 0;

            final File stagedFiles = new File(pending, FILES);
            final String[] names = stagedFiles.list();
            if (names != null) {
                final File filesDir = context.getFilesDir();
                final File previousFiles = new File(previous, FILES);
                for (String name : names) {
                    replaced += replace(new File(stagedFiles, name), new File(filesDir, name), new File(previousFiles, name));
                }
            }
            final File stagedPrefs = new File(pending, PREFS);
            final String[] prefs = stagedPrefs.list();
            if (prefs != null) {
                final File prefsDir = sharedPrefsDir(context);
                final File previousPrefs = new File(previous, PREFS);
                prefsDir.mkdirs();
                for (String name : prefs) {
                    // A leftover .bak makes Android prefer the old content over the new file.
                    new File(prefsDir, name + ".bak").delete();
                    replaced += replace(new File(stagedPrefs, name), new File(prefsDir, name), new File(previousPrefs, name));
                }
            }
            deleteRecursive(pending);
            android.util.Log.i(LOG_ID, "import applied, replaced " + replaced + " items");
            if (replaced > 0)
                Applic.importWasApplied = true;
        } catch (Throwable th) {
            android.util.Log.e(LOG_ID, "apply failed", th);
            try {
                deleteRecursive(pendingDir(context));
            } catch (Throwable ignored) {
            }
        }
    }

    /** Moves the current target to {@code undo} and the staged item into its place. */
    private static int replace(File staged, File target, File undo) throws IOException {
        if (target.exists()) {
            undo.getParentFile().mkdirs();
            if (!target.renameTo(undo)) {
                copyRecursive(target, undo);
                deleteRecursive(target);
            }
        }
        target.getParentFile().mkdirs();
        if (!staged.renameTo(target)) {
            copyRecursive(staged, target);
            deleteRecursive(staged);
        }
        return 1;
    }

    public static void deleteRecursive(File file) {
        if (file == null || !file.exists())
            return;
        if (file.isDirectory()) {
            final File[] children = file.listFiles();
            if (children != null) {
                for (File child : children)
                    deleteRecursive(child);
            }
        }
        file.delete();
    }

    private static void copyRecursive(File from, File to) throws IOException {
        if (from.isDirectory()) {
            to.mkdirs();
            final File[] children = from.listFiles();
            if (children != null) {
                for (File child : children)
                    copyRecursive(child, new File(to, child.getName()));
            }
            return;
        }
        final File parent = to.getParentFile();
        if (parent != null)
            parent.mkdirs();
        try (InputStream in = new FileInputStream(from); OutputStream out = new FileOutputStream(to)) {
            final byte[] buf = new byte[64 * 1024];
            int len;
            while ((len = in.read(buf)) > 0)
                out.write(buf, 0, len);
        }
    }
}
