// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;
import static org.junit.Assert.*;
import static tk.glucodata.ConnectionTest.find;

import android.view.*;
import android.widget.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import tk.glucodata.FormTest.Demo;

@RunWith(RobolectricTestRunner.class)
@Config(application = FormTest.TestApplication.class, sdk = 35,
        qualifiers = "de-rDE-w390dp-h840dp-port-xhdpi", shadows = {Demo.class, OverlayTest.DummyCurve.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ConnectionMatrix {
    int count = 0;
    @After
    public void restore() {
        new FormMatrix().restore();
    }
    void layout(FormMatrix f, ConnectionTest scene, String id, String name, int w, int h, boolean render)
            throws Exception {
        var a = scene.a;
        String suffix = name + "/" + id;
        f.force(a.screen);
        for (int pass = 0; pass < 2; pass++) {
            a.screen.forceLayout();
            a.screen.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
            a.screen.layout(0, 0, w, h);
        }
        var v = a.captured;
        if (render || id.equals("ar-320x568-2.0") || id.equals("de-320x568-1.3")
                || id.equals("de-568x320-2.0"))
            DisplayPreview.render(a.screen, w, h, "connect-" + name + "-" + id);
        var s = find(v, ScrollView.class, null);
        assertNotNull(s);
        View child = s.getChildAt(0);
        assertTrue(s.getHeight() > 50 && s.getWidth() > 96);
        assertTrue(child.getHeight() <= s.getHeight() || s.canScrollVertically(1));
        DisplayMatrix.check(child, 0, 0, s.getWidth(), child.getHeight(), suffix);
        f.verify(child, suffix, new HashSet<>());
        for (CheckBox c : scene.links) {
            if (c.getWidth() - c.getCompoundPaddingLeft() - c.getCompoundPaddingRight() < 68)
                fail("BADGE " + id + " " + c.getText() + " text width="
                        + (c.getWidth() - c.getCompoundPaddingLeft() - c.getCompoundPaddingRight()));
        }
        float l = v.getX(), t = v.getY(), r = l + v.getWidth(), b = t + v.getHeight();
        if (l < MainActivity.systembarLeft || r > w - MainActivity.systembarRight
                || t < MainActivity.systembarTop || b > h - MainActivity.systembarBottom)
            fail(String.format(
                    Locale.ROOT, "BARS %s box [%.1f,%.1f,%.1f,%.1f]", suffix, l / 2, t / 2, r / 2, b / 2));
        count++;
    }
    void test(String loc, int dpw, int dph, float scale, boolean demo) throws Exception {
        var scene = new ConnectionTest();
        scene.init();
        var a = scene.a;
        var f = new FormMatrix();
        f.a = a;
        f.size(loc, dpw, dph, scale, !demo);
        a.screen.setLayoutDirection(a.getResources().getConfiguration().getLayoutDirection());
        scene.exchanges();
        String id = loc + "-" + dpw + "x" + dph + "-" + scale + (demo ? "-plain" : "");
        int w = dpw * 2, h = dph * 2;
        if (demo) {
            DisplayPreview.render(a.screen, w, h, "connect-main-" + id);
            DisplayPreview.render(a.screen, w, h, "connect-main-" + id);
        }
        var libre = find(scene.root, CheckBox.class, "LibreView");
        scene.dialog(libre);
        layout(f, scene, id, "libre", w, h, demo);
        scene.click(R.string.cancel);
        assertTrue(libre.isChecked());
        var drip = find(scene.root, CheckBox.class, a.getString(R.string.xdripbroadcast));
        scene.dialog(drip);
        layout(f, scene, id, "receivers", w, h, demo);
        scene.click(R.string.cancel);
        assertTrue(drip.isChecked());
        MainActivity.clearonback();
        a.screen.removeAllViews();
    }
    @Test
    public void connections() throws Exception {
        var r = new ConnectionTest();
        r.init();
        r.receiver(2, Demo.receiver);
        r.receiver(2, "org.example.watch");
        for (String loc : "de en ar az be es fa fr hi it ja ko nl pl pt ru sv tr uk uz zh".split(" ")) {
            for (int[] wh : new int[][] {{320, 568}, {390, 840}, {568, 320}, {840, 400}})
                for (float scale : new float[] {1, 1.3f, 2}) test(loc, wh[0], wh[1], scale, false);
        }
        System.out.println(
                "CONNECTIONS " + count + " real dialogs, cancel and confirm saved status, 21 languages");
        for (String loc : new String[] {"de", "en", "ar"})
            for (int[] wh : new int[][] {{390, 840}, {840, 400}}) test(loc, wh[0], wh[1], 1f, true);
    }
}
