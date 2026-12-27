// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;
import static android.content.pm.ActivityInfo.*;
import static org.junit.Assert.*;

import android.content.res.Configuration;
import android.view.*;
import android.widget.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import tk.glucodata.FormTest.Demo;
import tk.glucodata.FormTest.Host;
import tk.glucodata.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(application = FormTest.TestApplication.class, sdk = 35,
        qualifiers = "de-rDE-w390dp-h840dp-port-xhdpi", shadows = {Demo.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class OrientationTest {
    Host host() throws Exception {
        var a = Robolectric.buildActivity(Host.class).get();
        a.setTheme(R.style.AppTheme_Base);
        GlucoseCurve.metrics = a.getResources().getDisplayMetrics();
        Applic.app.setbackgroundcolor(a);
        return a;
    }
    static void display(Host a) throws Exception {
        var m = Settings.class.getDeclaredMethod("displaysettings", MainActivity.class, Settings.class);
        m.setAccessible(true);
        m.invoke(null, a, new Settings());
    }
    static CheckBox find(View v, int text) {
        if (v instanceof CheckBox c && c.getText().toString().equals(c.getContext().getString(text)))
            return c;
        if (v instanceof ViewGroup g)
            for (int i = 0; i < g.getChildCount(); i++) {
                var hit = find(g.getChildAt(i), text);
                if (hit != null)
                    return hit;
            }
        return null;
    }
    @Test
    public void lockAndRestore() throws Exception {
        for (int side : new int[] {SCREEN_ORIENTATION_LANDSCAPE, SCREEN_ORIENTATION_REVERSE_LANDSCAPE})
            for (boolean system : new boolean[] {true, false})
                for (boolean auto : new boolean[] {true, false})
                    for (boolean turn : new boolean[] {true, false}) {
                        Host a = host();
                        Demo.auto = auto;
                        Demo.side = side;
                        Demo.turn = turn;
                        Demo.writes = 0;
                        android.provider.Settings.System.putInt(a.getContentResolver(),
                                android.provider.Settings.System.ACCELEROMETER_ROTATION, system ? 1 : 0);
                        assertFalse(a.portraitMode());
                        a.applyScreenOrientation(a.getResources().getConfiguration());
                        assertEquals(system && auto ? SCREEN_ORIENTATION_FULL_USER : side,
                                a.getRequestedOrientation());
                        display(a);
                        var lock = find(a.captured, R.string.lockportrait);
                        assertNotNull(lock);
                        assertFalse(lock.isChecked());
                        lock.performClick();
                        assertTrue(a.portraitMode());
                        assertFalse(a.canForceMenuLandscape(a.getResources().getConfiguration()));
                        assertTrue(MainActivity.graphUsesCurrentOrientationAsLandscape);
                        assertFalse(MainActivity.graphLockedToFirstLandscape);
                        assertEquals(SCREEN_ORIENTATION_PORTRAIT, a.getRequestedOrientation());
                        assertFalse(find(a.captured, R.string.autorotate).isEnabled());
                        // Re-create with the same application and preferences.
                        Host b = host();
                        b.applyScreenOrientation(b.getResources().getConfiguration());
                        assertTrue(b.portraitMode());
                        assertEquals(SCREEN_ORIENTATION_PORTRAIT, b.getRequestedOrientation());
                        display(b);
                        var lock2 = find(b.captured, R.string.lockportrait);
                        assertTrue(lock2.isChecked());
                        if (!auto && !turn && !system && side == 0)
                            FormTest.screen(b, "locked", 780, 1680);
                        lock2.performClick();
                        assertFalse(b.portraitMode());
                        assertTrue(find(b.captured, R.string.autorotate).isEnabled());
                        assertEquals(system && auto ? SCREEN_ORIENTATION_FULL_USER : side,
                                b.getRequestedOrientation());
                        assertFalse(MainActivity.graphUsesCurrentOrientationAsLandscape);
                        assertEquals(0, Demo.writes);
                    }
        System.out.println("ROUNDTRIPS 16 passed, 0 writes to rotation or side");
    }
    // A real GlucoseCurve forwards the orientation flags to the JNI boundary.
    // Replace its GL thread and the constructor that would create a renderer.
    static class TestCurve extends GlucoseCurve {
        int rotation;
        int geometryUpdates;
        TestCurve(MainActivity activity) {
            super(activity);
        }
        @Override
        int currentDisplayRotation() {
            return rotation;
        }
        @Override
        void refreshNativeGeometry() {
            geometryUpdates++;
        }
        @Override
        public void requestRender() {}
    }

    @Test
    @Config(shadows = {Demo.class, OverlayTest.DummyCurve.class})
    public void portraitUpdatesAnExistingGraphAndRestoresLandscape() throws Exception {
        Host a = host();
        Demo.side = SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
        Demo.auto = false;
        Demo.turn = true;
        a.applyScreenOrientation(a.getResources().getConfiguration());
        TestCurve curve = new TestCurve(a);
        a.curve = curve;
        boolean loaded = Applic.Nativesloaded;
        try {
            Applic.Nativesloaded = true;
            curve.rotation = Surface.ROTATION_0;
            a.setPortraitMode(true);
            assertEquals(SCREEN_ORIENTATION_PORTRAIT, a.getRequestedOrientation());
            assertEquals(1, curve.geometryUpdates);
            assertEquals(Surface.ROTATION_0, Demo.displayRotation);
            assertTrue("Use the upright surface for horizontal time", Demo.useSurface);
            assertFalse(Demo.firstLandscape);

            // Reapplying a configuration must not reset or resize the graph again.
            a.applyScreenOrientation(a.getResources().getConfiguration());
            assertEquals(1, curve.geometryUpdates);
            curve.rotation = Surface.ROTATION_270;
            a.setPortraitMode(false);
            assertEquals(SCREEN_ORIENTATION_REVERSE_LANDSCAPE, a.getRequestedOrientation());
            assertEquals(2, curve.geometryUpdates);
            assertEquals(Surface.ROTATION_270, Demo.displayRotation);
            assertFalse(Demo.useSurface);
            assertFalse(Demo.firstLandscape);
            assertEquals(0, Demo.writes);
        } finally {
            a.curve = null;
            Applic.Nativesloaded = loaded;
            a.setPortraitMode(false);
        }
    }

    @Test
    public void fullmenu() throws Exception {
        Host a = host();
        a.setPortraitMode(true);
        Menus.newTask();
        Menus.show(a);
        assertEquals(SCREEN_ORIENTATION_PORTRAIT, a.getRequestedOrientation());
        assertFalse(a.canForceMenuLandscape(a.getResources().getConfiguration()));
        var method = Menus.class.getDeclaredMethod("showNow", MainActivity.class);
        method.setAccessible(true);
        method.invoke(null, a);
        FormTest.screen(a, "menu-live", 780, 1680);
        ArrayList<View> buttons = new ArrayList<>();
        visit(a.captured, buttons);
        assertEquals(31, buttons.size());
        for (View v : buttons) {
            Button b = (Button) v;
            assertTrue(b.length() > 0 || b.getContentDescription() != null);
            assertTrue(b.isClickable());
            if (!(b instanceof CheckBox))
                assertTrue(b.getText().toString(), b.hasOnClickListeners());
            assertTrue(b.getWidth() >= 96 && b.getHeight() >= 96);
        }
        assertTrue(a.captured.findViewById(R.id.settings).performClick());
        assertEquals(SCREEN_ORIENTATION_PORTRAIT, a.getRequestedOrientation());
        assertNotNull(a.captured);
        a.setPortraitMode(false);
        Menus.newTask();
    }
    void visit(View v, List<View> out) {
        if (v instanceof Button)
            out.add(v);
        if (v instanceof ViewGroup g)
            for (int i = 0; i < g.getChildCount(); i++) visit(g.getChildAt(i), out);
    }
}
