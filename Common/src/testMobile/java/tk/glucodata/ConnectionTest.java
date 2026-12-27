// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;
import static org.junit.Assert.*;
import static tk.glucodata.DisplayPreview.render;

import android.content.Intent;
import android.content.pm.*;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import tk.glucodata.FormTest.Demo;
import tk.glucodata.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(application = FormTest.TestApplication.class, sdk = 35,
        qualifiers = "de-rDE-w390dp-h840dp-port-xhdpi", shadows = {Demo.class, OverlayTest.DummyCurve.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ConnectionTest {
    OverlayTest.OverlayHost a;
    int w, h;
    View root;
    final List<CheckBox> links = new ArrayList<>();
    final String[] actions = {
            EverSense.glucoseaction, XInfuus.glucoseaction, SendLikexDrip.ACTION, JugglucoSend.ACTION};
    @Before
    public void init() throws Exception {
        var o = new OverlayTest();
        o.init();
        a = o.a;
        w = o.w;
        h = o.h;
        Demo.receivers =
                new String[][] {new String[0], new String[0], new String[] {Demo.receiver}, new String[0]};
        Demo.receiverWrites = 0;
        Demo.useLibre = true;
    }
    void exchanges() throws Exception {
        var m = Settings.class.getDeclaredMethod("exchanges", MainActivity.class, View.class);
        m.setAccessible(true);
        m.invoke(null, a, new View(a));
        root = a.captured;
        fill(root);
        assertEquals(5, links.size());
    }
    void fill(View v) {
        if (v instanceof CheckBox c && v.getClass().getSimpleName().equals("ConnectionButton"))
            links.add(c);
        if (v instanceof ViewGroup g)
            for (int i = 0; i < g.getChildCount(); i++) fill(g.getChildAt(i));
    }
    static <T extends View> T find(View v, Class<T> cls, String text) {
        if (cls.isInstance(v)
                && (text == null || v instanceof TextView tv && tv.getText().toString().equals(text)))
            return cls.cast(v);
        if (v instanceof ViewGroup g)
            for (int i = 0; i < g.getChildCount(); i++) {
                T x = find(g.getChildAt(i), cls, text);
                if (x != null)
                    return x;
            }
        return null;
    }
    void receiver(int i, String name) {
        ResolveInfo ri = new ResolveInfo();
        ActivityInfo info = ri.activityInfo = new ActivityInfo();
        info.name = name + ".Receiver";
        info.packageName = name;
        info.applicationInfo = new ApplicationInfo();
        info.applicationInfo.packageName = name;
        info.applicationInfo.enabled = info.exported = info.enabled = true;
        info.applicationInfo.flags |= ApplicationInfo.FLAG_INSTALLED;
        Shadows.shadowOf(Applic.app.getPackageManager()).addResolveInfoForIntent(new Intent(actions[i]), ri);
    }
    void state(CheckBox link, boolean enabled) {
        assertEquals(link.getText().toString(), enabled, link.isChecked());
        var info = AccessibilityNodeInfo.obtain();
        link.onInitializeAccessibilityNodeInfo(info);
        assertEquals("android.widget.Button", info.getClassName().toString());
        assertFalse(info.isCheckable());
        assertEquals(a.getString(enabled ? R.string.link_active : R.string.link_inactive),
                info.getStateDescription());
        assertNull(link.getButtonDrawable());
        assertNotNull(link.getCompoundDrawablesRelative()[2]);
    }
    void click(int label) {
        var b = find(a.captured, Button.class, a.getString(label));
        assertNotNull("button " + a.getString(label), b);
        assertTrue(b.isEnabled());
        b.performClick();
    }
    void dialog(CheckBox c) {
        assertTrue(c.isEnabled());
        c.performClick();
        assertNotSame(root, a.captured);
        assertNotNull(a.captured.getParent());
        assertFalse(c.isEnabled());
    }
    @Test
    public void choices() throws Exception {
        exchanges();
        for (int i = 0; i < 4; i++) {
            receiver(i, Demo.receiver);
            receiver(i, "org.example.watch");
            var c = links.get(i);
            boolean initial = i == 2;
            int writes = Demo.receiverWrites;
            state(c, initial);
            dialog(c);
            var app = find(a.captured, CheckBox.class, Demo.receiver);
            assertNotNull(app);
            assertEquals(initial, app.isChecked());
            assertEquals(initial, c.isChecked());
            if (i == 2) {
                render(a.screen, w, h, "xdrip-choices");
                render(a.screen, w, h, "xdrip-choices");
            }
            app.performClick();
            click(R.string.cancel);
            assertEquals(writes, Demo.receiverWrites);
            state(c, initial);
            dialog(c);
            var watch = find(a.captured, CheckBox.class, "org.example.watch");
            assertNotNull(watch);
            watch.performClick();
            click(R.string.save);
            assertEquals(++writes, Demo.receiverWrites);
            assertTrue(Arrays.asList(Demo.receivers[i]).contains("org.example.watch"));
            assertEquals(initial ? 2 : 1, Demo.receivers[i].length);
            state(c, true);
            dialog(c);
            find(a.captured, CheckBox.class, "org.example.watch").performClick();
            if (initial)
                find(a.captured, CheckBox.class, Demo.receiver).performClick();
            click(R.string.save);
            assertEquals(++writes, Demo.receiverWrites);
            assertEquals(0, Demo.receivers[i].length);
            state(c, false);
            assertTrue(c.isEnabled());
            System.out.println("CHOICE " + c.getText() + " cancel, enable, clear and accessible state OK");
        }
        state(links.get(4), true);
        var health = find(root, CheckBox.class, "Health Connect");
        assertNotNull(health);
        assertFalse(links.contains(health));
        assertTrue(health.createAccessibilityNodeInfo().isCheckable());
    }
    @Test
    public void noMatchingApp() throws Exception {
        exchanges();
        var c = links.get(2);
        state(c, true);
        c.performClick();
        assertSame(root, a.captured);
        assertEquals(1, Demo.receiverWrites);
        state(c, false);
        assertEquals(0, Demo.receivers[2].length);
        System.out.println("NO_RECEIVER existing automatic clearing of absent receiver preserved");
    }
    @Test
    public void libre() throws Exception {
        exchanges();
        var c = links.get(4);
        for (int i = 0; i < 2; i++) {
            state(c, true);
            dialog(c);
            var change = find(a.captured, CheckBox.class, a.getString(R.string.uselibreview));
            assertNotNull(change);
            if (i == 0) {
                render(a.screen, w, h, "config-libre");
                render(a.screen, w, h, "config-libre");
            }
            change.performClick();
            click(R.string.cancel);
            state(c, true);
            assertTrue(Demo.useLibre);
            assertTrue(c.isEnabled());
        }
        System.out.println("LIBRE real configuration opened, switched draft and cancelled twice, no "
                           + "credentials or transfer");
    }
    @Test
    public void manyReceivers() throws Exception {
        exchanges();
        for (int i = 0; i < 30; i++)
            receiver(0, "org.example.dummyapplication.with_a_long_identifier.receiver" + i);
        var c = links.get(0);
        dialog(c);
        render(a.screen, w, h, "many-receivers");
        var s = find(a.captured, ScrollView.class, null);
        assertNotNull(s);
        assertTrue(s.canScrollVertically(1));
        s.scrollTo(0, s.getChildAt(0).getHeight());
        assertFalse(s.canScrollVertically(1));
        var b = find(a.captured, Button.class, a.getString(R.string.save));
        assertNotNull(b);
        assertTrue(b.getBottom() - s.getScrollY() <= s.getHeight());
        assertTrue(b.getTop() - s.getScrollY() >= 0);
        a.doonback();
        assertEquals(0, Demo.receiverWrites);
        assertTrue(c.isEnabled());
        System.out.println("RECEIVERS 30 long package names, scroll to save, cancel with Back OK");
    }
    @Test
    public void series() throws Exception {
        var host = new OrientationTest().host();
        host.setPortraitMode(true);
        Menus.newTask();
        Menus.show(host);
        var method = Menus.class.getDeclaredMethod("showNow", MainActivity.class);
        method.setAccessible(true);
        method.invoke(null, host);
        int[] original = {R.id.scans, R.id.stream, R.id.history};
        int[] cal = {R.id.calibratedscans, R.id.calibratedstream, R.id.calibratedhistory};
        for (int i = 0; i < 3; i++) {
            CheckBox one = host.captured.findViewById(original[i]);
            CheckBox two = host.captured.findViewById(cal[i]);
            assertTrue(one.getText().toString().contains("Original"));
            assertTrue(two.getText().toString().contains("Kalibriert"));
            assertNotNull(one.getContentDescription());
            assertNotNull(two.getContentDescription());
            assertNotEquals(one.getContentDescription(), two.getContentDescription());
            boolean old = one.isChecked(), old2 = two.isChecked();
            boolean[] before = Demo.calibrated.clone();
            int[] log = Demo.calwrites.clone();
            log[i]++;
            two.performClick();
            assertEquals(old, one.isChecked());
            assertEquals(!old2, two.isChecked());
            assertArrayEquals(log, Demo.calwrites);
            assertEquals(!old2, Demo.calibrated[i]);
            one.performClick();
            assertEquals(!old, one.isChecked());
            assertEquals(!old2, two.isChecked());
            one.performClick();
            two.performClick();
            assertArrayEquals(before, Demo.calibrated);
            System.out.println("SERIES " + one.getContentDescription() + " / " + two.getContentDescription()
                    + " independently toggled");
        }
        host.setPortraitMode(false);
        Menus.newTask();
    }
}
