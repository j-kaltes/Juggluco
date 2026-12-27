// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;
import static org.junit.Assert.*;

import android.view.*;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import tk.glucodata.FormTest.Host;
import tk.glucodata.settings.AppTheme;
import tk.glucodata.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(application = FormTest.TestApplication.class, sdk = 35,
        qualifiers = "en-rUS-w390dp-h840dp-port-xhdpi",
        shadows = {FormTest.Demo.class, OverlayTest.DummyCurve.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class UiGuide {
    @Test
    public void menu() throws Exception {
        var t = new OrientationTest();
        Host a = t.host();
        MainActivity.hasnfc = true;
        a.setPortraitMode(true);
        Menus.newTask();
        Menus.show(a);
        var m = Menus.class.getDeclaredMethod("showNow", MainActivity.class);
        m.setAccessible(true);
        m.invoke(null, a);
        FormTest.screen(a, "guide-menu", 780, 1680);
        FormTest.go(a, "guide-", 780, 1680);
        OrientationTest.display(a);
        assertTrue(OrientationTest.find(a.captured, R.string.lockportrait).isChecked());
        FormTest.screen(a, "guide-portrait", 780, 1680);
        var o = new OverlayTest();
        o.init();
        Watch.show(o.a);
        DisplayPreview.render(o.a.screen, 780, 1680, "guide-watch");
        new OverlayMatrix().restore();
        a.setPortraitMode(false);
        Menus.newTask();
    }
    @Test
    @Config(qualifiers = "en-rUS-w840dp-h400dp-land-xhdpi")
    public void landscape() throws Exception {
        var t = new OrientationTest();
        Host a = t.host();
        MainActivity.hasnfc = true;
        Menus.newTask();
        Menus.show(a);
        var m = Menus.class.getDeclaredMethod("showNow", MainActivity.class);
        m.setAccessible(true);
        m.invoke(null, a);
        FormTest.screen(a, "guide-menu-wide", 1680, 800);
        FormTest.go(a, "guide-wide-", 1680, 800);
        Menus.newTask();
    }
    @Test
    @Config(qualifiers = "de-rDE-w840dp-h400dp-land-xhdpi")
    public void watch() throws Exception {
        var o = new OverlayTest();
        o.init();
        Watch.show(o.a);
        DisplayPreview.render(o.a.screen, 1680, 800, "watch-de-wide");
        DisplayPreview.render(o.a.screen, 1680, 800, "watch-de-wide");
        new OverlayMatrix().restore();
    }
}
