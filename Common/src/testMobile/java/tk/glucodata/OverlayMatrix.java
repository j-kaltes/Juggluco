// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;

import static org.junit.Assert.*;
import static tk.glucodata.DisplayMatrix.*;

import android.content.res.Configuration;
import android.view.*;
import android.widget.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(application = FormTest.TestApplication.class, sdk = 35,
        qualifiers = "de-rDE-w390dp-h840dp-port-xhdpi",
        shadows = {FormTest.Demo.class, OverlayTest.DummyCurve.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class OverlayMatrix {
    OverlayTest.OverlayHost a;
    int w, h;
    int forms, entries;
    @After
    public void restore() {
        MainActivity.systembarLeft = MainActivity.systembarRight = MainActivity.systembarTop =
                MainActivity.systembarBottom = 0;
        MainActivity.rtl = false;
        MainActivity.clearonback();
    }
    void panel(String type, String id, boolean key) throws Exception {
        String tag = type + "/" + id;
        forms++;
        new FormMatrix().force(a.screen);
        for (int pass = 0; pass < 2; pass++) {
            a.screen.forceLayout();
            a.screen.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
            a.screen.layout(0, 0, w, h);
        }
        if (id.equals("de-320x568-1.3") || id.equals("de-568x320-1.0") || id.equals("de-320x568-2.0"))
            DisplayPreview.render(a.screen, w, h, "stress-" + type + "-" + id);
        int n = a.screen.getChildCount();
        for (int i = 0; i < n; i++) {
            View v = a.screen.getChildAt(i);
            if (v instanceof ViewGroup g && g.getChildAt(0) instanceof ScrollView s) {
                var child = s.getChildAt(0);
                assertTrue(s.getHeight() > 50 && s.getWidth() > 96);
                check(child, 0, 0, s.getWidth(), child.getHeight(), tag);
                var controls = new HashSet<View>();
                new FormMatrix().verify(child, tag, controls);
            } else
                check(v, Math.round(v.getX()), Math.round(v.getY()), w, h, tag);
            float l = v.getX(), t = v.getY(), r = l + v.getWidth(), b = t + v.getHeight();
            if (l < MainActivity.systembarLeft || r > w - MainActivity.systembarRight
                    || t < MainActivity.systembarTop || b > h - MainActivity.systembarBottom)
                fail(String.format(Locale.ROOT, "BARS %s %d box [%.1f,%.1f,%.1f,%.1f]", tag, i, l / 2, t / 2,
                        r / 2, b / 2));
            for (int j = 0; j < i; j++) {
                View u = a.screen.getChildAt(j);
                if (l < u.getX() + u.getWidth() && r > u.getX() && t < u.getY() + u.getHeight()
                        && b > u.getY())
                    fail(String.format(Locale.ROOT, "INTERSECT %s %d and %d (%.1f,%.1f) (%.1f,%.1f)", tag, i,
                            j, l / 2, t / 2, (u.getX() + u.getWidth()) / 2, (u.getY() + u.getHeight()) / 2));
            }
        }
        if (key) {
            NumberView nv = a.curve.numberview;
            assertNotNull(nv.valueedit);
            assertEquals(12, nv.keyboard.getChildCount());
            var keys = new HashMap<String, Button>();
            for (int i = 0; i < 12; i++) {
                var k = (Button) nv.keyboard.getChildAt(i);
                assertTrue(k.hasOnClickListeners());
                keys.put(k.getText().toString(), k);
            }
            nv.valueedit.setText("");
            nv.valueedit.setSelection(0);
            for (String s : new String[] {"7", "2", ".", "6", "⌫", "5"})
                assertTrue(keys.get(s).performClick());
            assertEquals(tag, "72.5", nv.valueedit.getText().toString());
            entries++;
        }
        MainActivity.clearonback();
        a.screen.removeAllViews();
    }
    void go(String loc, int dpw, int dph, float scale) throws Exception {
        var overlay = new OverlayTest();
        overlay.init();
        a = overlay.a;
        w = dpw * 2;
        h = dph * 2;
        String id = loc + "-" + dpw + "x" + dph + "-" + scale;
        var form = new FormMatrix();
        form.a = a;
        form.size(loc, dpw, dph, scale, true);
        a.screen.setLayoutDirection(a.getResources().getConfiguration().getLayoutDirection());
        NumberView nv = a.curve.numberview;
        nv.addnumberview(a, 1, 1771327800000L, Float.MAX_VALUE, 0, -1);
        nv.setmealbutton(0, 1, 0, false);
        nv.showkeyboard(a);
        panel("amount", id, true);
        Watch.show(a);
        panel("watch", id, false);
        Stats.mkstats(a);
        panel("stats", id, false);
        new Dialogs(2f).showexport(a, w, h, null);
        panel("export", id, false);
    }
    @Test
    public void demos() throws Exception {
        for (String loc : "en ar az be de es fa fr hi it ja ko nl pl pt ru sv tr uk uz zh".split(" ")) {
            for (int[] wh : new int[][] {{320, 568}, {390, 840}, {568, 320}, {840, 400}})
                for (float scale : new float[] {1, 1.3f, 2}) go(loc, wh[0], wh[1], scale);
        }
        System.out.println("PANELS " + forms + " typed " + entries);
    }
}
