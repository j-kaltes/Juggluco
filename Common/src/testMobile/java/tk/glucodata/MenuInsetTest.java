// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;
import static org.junit.Assert.*;
import static tk.glucodata.DisplayPreview.*;

import android.app.Application;
import android.view.*;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35, qualifiers = "de-rDE-w390dp-h840dp-port-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class MenuInsetTest {
    int check(View v, int min) {
        int count = 0;
        if (v instanceof Button b) {
            assertTrue(b.getText() + " height " + b.getHeight(), b.getHeight() >= min);
            assertTrue(b.getText() + " width " + b.getWidth(), b.getWidth() >= min);
            count++;
        }
        if (v instanceof ViewGroup g)
            for (int i = 0; i < g.getChildCount(); i++) count += check(g.getChildAt(i), min);
        return count;
    }
    @Test
    public void menuBars() throws Exception {
        int failures = 0, count = 0;
        try (var ctrl = Robolectric.buildActivity(Preview.class).setup()) {
            var ctx = ctrl.get();
            for (String loc : new String[] {"en", "de"}) {
                var a = DisplayMatrix.style(ctx, loc, 390, 840, 1, R.style.AppTheme_Base);
                var v = (ScrollView) LayoutInflater.from(a).inflate(R.layout.menus, null, false);
                var g = (ViewGroup) v.getChildAt(0);
                v.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                ((Button) v.findViewById(R.id.about)).setText(R.string.photo);
                ((Button) v.findViewById(R.id.about))
                        .setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.menu_photo, 0, 0, 0);
                for (int i : new int[] {
                             R.id.stream, R.id.history, R.id.amounts, R.id.systemui, R.id.calibratedstream})
                    ((CheckBox) v.findViewById(i)).setChecked(true);
                for (int[] wh : new int[][] {{390, 840, 0, 18, 0, 48}, {840, 390, 48, 18, 0, 0},
                             {390, 840, 0, 0, 0, 0}, {840, 400, 0, 0, 0, 0}, {390, 840, 0, 24, 0, 48},
                             {840, 390, 0, 18, 48, 0}, {390, 840, 0, 18, 0, 48}}) {
                    int w = 2 * wh[0], h = 2 * wh[1], limit = h - 2 * (wh[3] + wh[5]);
                    v.setPadding(wh[2] * 2, wh[3] * 2, wh[4] * 2, wh[5] * 2);
                    v.setBackgroundColor(0xff0b1522);
                    DisplayMatrix.selectable(v);
                    render(v, w, h, "bars-" + loc + "-" + wh[0] + "-" + wh[3] + "-" + wh[2]);
                    int overflow = g.getHeight() - limit;
                    int title = ((ViewGroup) g.getChildAt(0)).getChildAt(0).getHeight();
                    String id = loc + "/" + wh[0] + "x" + wh[1] + "/" + wh[3] + "/" + wh[5];
                    System.out.printf("BARMENU %s viewport=%d content=%d title=%d overflow=%d scroll=%b%n",
                            id, limit, g.getHeight(), title, overflow, v.canScrollVertically(1));
                    if (overflow > 1 || v.canScrollVertically(1))
                        failures++;
                    if (wh[3] == 0)
                        assertTrue(title >= 80);
                    assertEquals(31, check(g, 96));
                    assertEquals(31, DisplayMatrix.check(g, 0, 0, g.getWidth(), g.getHeight(), id));
                    count++;
                }
            }
        }
        System.out.println("INSETRESULT " + count + " cases, overflow " + failures);
        assertEquals(0, failures);
    }
}
