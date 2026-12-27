// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;

import static org.junit.Assert.*;

import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import tk.glucodata.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(application = VariantSettingsTest.StubApp.class, sdk = 35,
        qualifiers = "de-rDE-w390dp-h840dp-port-xhdpi", shadows = {VariantSettingsTest.StubNative.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class VariantSettingsTest {
    static int selected, changes;
    public static class StubApp extends Applic {
        @Override
        public void onCreate() {}
        @Override
        public void setunit(int value) {
            selected = value;
            changes++;
        }
    }
    @Implements(value = Natives.class, isInAndroidSdk = false)
    public static class StubNative {
        @Implementation
        public static void __staticInitializer__() {}
        @Implementation
        public static int getunit() {
            return selected;
        }
        @Implementation
        public static boolean getsystemUI() {
            return true;
        }
        @Implementation
        public static String advanced() {
            return "Example";
        }
        @Implementation
        public static boolean nfcsound() {
            return true;
        }
        @Implementation
        public static boolean getshowalways() {
            return true;
        }
        @Implementation
        public static int camerakey() {
            return 1;
        }
        @Implementation
        public static boolean gethour24() {
            return true;
        }
        @Implementation
        public static int getScreenOrientation() {
            return 0;
        }
        @Implementation
        public static int getradius() {
            return 10;
        }
        @Implementation
        public static float graphlow() {
            return 40;
        }
        @Implementation
        public static float graphhigh() {
            return 240;
        }
        @Implementation
        public static float targetlow() {
            return 70;
        }
        @Implementation
        public static float targethigh() {
            return 180;
        }
    }
    public static class Host extends MainActivity {
        View captured;
        @Override
        public void addMyContentView(View v, ViewGroup.LayoutParams lp) {
            captured = v;
        }
        @Override
        public void themeLightBars() {}
        @Override
        public void lightBars(boolean light) {}
        @Override
        void selectionSystemUI() {}
    }
    static <T extends TextView> T find(View v, Class<T> kind, String title) {
        if (v.getVisibility() != View.VISIBLE)
            return null;
        if (kind.isInstance(v) && kind.cast(v).getText().toString().equals(title))
            return kind.cast(v);
        if (v instanceof ViewGroup g)
            for (int i = 0; i < g.getChildCount(); i++) {
                T got = find(g.getChildAt(i), kind, title);
                if (got != null)
                    return got;
            }
        return null;
    }
    static void layout(View v, int w, int h) {
        assertNotNull(v);
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, w, h);
        assertTrue(v instanceof ScrollView);
        assertTrue(((ScrollView) v).getChildAt(0).getHeight() > 0);
    }
    // Robolectric 4.18 implements the int overload of getActivityInfo.
    @SuppressWarnings("deprecation")
    @Test
    public void scannerRegistrationMatchesTheVariant() {
        var app = RuntimeEnvironment.getApplication();
        var scanner = new ComponentName(app, "tk.glucodata.MyCaptureActivity");
        boolean expected = BuildConfig.isWear == 0 && BuildConfig.SiBionics == 1;
        try {
            var info = app.getPackageManager().getActivityInfo(scanner, 0);
            assertTrue("Unexpected scanner in " + BuildConfig.FLAVOR, expected);
            assertFalse("The scanner must stay private", info.exported);
            assertTrue("The scanner needs its capture theme", info.theme != 0);
        } catch (PackageManager.NameNotFoundException missing) {
            assertFalse("Missing scanner in " + BuildConfig.FLAVOR, expected);
        }
    }

    @Test
    public void settingsUnitAndDisplay() throws Exception {
        boolean watch = BuildConfig.isWear == 1;
        if (watch)
            RuntimeEnvironment.setQualifiers("de-rDE-w192dp-h192dp-round-watch-xhdpi");
        int w = watch ? 384 : 780, h = watch ? 384 : 1680;
        selected = 2;
        changes = 0;
        Host a = Robolectric.buildActivity(Host.class).get();
        int theme = R.style.class.getField(watch ? "Theme_WatchFace" : "AppTheme_Base").getInt(null);
        a.setTheme(theme);
        GlucoseCurve.metrics = a.getResources().getDisplayMetrics();
        Applic.app.setbackgroundcolor(a);
        MainActivity.hasnfc = false;
        Settings.set(a);
        View settings = a.captured;
        assertNotNull("settings", settings);
        layout(settings, w, h);
        RadioButton mmol = find(settings, RadioButton.class, a.getString(R.string.mmolL));
        RadioButton mg = find(settings, RadioButton.class, a.getString(R.string.mgdL));
        assertNotNull("mmol/L", mmol);
        assertNotNull("mg/dL", mg);
        assertTrue("mg/dL selected on open", mg.isChecked());
        assertFalse(mmol.isChecked());
        assertTrue("unit options enabled", mmol.isEnabled() && mg.isEnabled());
        assertTrue("unit options have space", mmol.getWidth() > 0 && mg.getWidth() > 0);
        assertTrue(mmol.performClick());
        assertTrue("mmol/L selected", mmol.isChecked());
        assertFalse(mg.isChecked());
        assertEquals(1, selected);
        assertEquals(1, changes);
        assertTrue(mg.performClick());
        assertTrue("mg/dL restored", mg.isChecked());
        assertFalse(mmol.isChecked());
        assertEquals(2, selected);
        assertEquals(2, changes);
        Button display = find(settings, Button.class, a.getString(R.string.display));
        assertNotNull("Display button", display);
        assertTrue(display.isEnabled() && display.getWidth() > 0 && display.performClick());
        View screen = a.captured;
        assertNotSame(settings, screen);
        layout(screen, w, h);
        CheckBox lock = find(screen, CheckBox.class, a.getString(R.string.lockportrait));
        assertEquals("portrait option should be phone-only", !watch, lock != null);
        assertNotNull("color button", find(screen, Button.class, a.getString(R.string.colors)));
        System.out.println("VARIANT_CHECK " + BuildConfig.FLAVOR + " wear=" + watch
                + " mgdl-mmol-mgdl passed, display panel opens, portrait option=" + (lock != null));
        MainActivity.clearonback();
    }
}
