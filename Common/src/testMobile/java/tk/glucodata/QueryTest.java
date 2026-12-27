// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;
import static org.junit.Assert.*;
import static tk.glucodata.DisplayMatrix.*;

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
public class QueryTest {
    @After
    public void restore() {
        new FormMatrix().restore();
    }
    int pages;
    void go(String loc, int w, int h, float scale, boolean days, boolean meal) throws Exception {
        var overlay = new OverlayTest();
        overlay.init();
        var a = overlay.a;
        String id = loc + "-" + w + "x" + h + "-" + scale;
        var form = new FormMatrix();
        form.a = a;
        form.size(loc, w, h, scale, true);
        a.screen.setLayoutDirection(a.getResources().getConfiguration().getLayoutDirection());
        if (days) {
            var method = Stats.class.getDeclaredMethod("askdays", MainActivity.class, boolean.class);
            method.setAccessible(true);
            method.invoke(null, a, false);
        } else {
            Applic.hour24 = scale == 1.0f;
            a.curve.startsearch();
            assertNotNull(a.curve.scansearch);
            assertTrue(a.curve.streamsearch.isChecked());
            assertFalse(a.curve.historysearch.isChecked());
            assertNotNull(a.curve.fromtime);
            assertNotNull(a.curve.totime);
            if (meal) {
                var c = a.curve;
                var spinner = c.searchspinner;
                spinner.setSelection(0);
                spinner.getOnItemSelectedListener().onItemSelected(spinner, null, 0, 0);
                assertNotNull(c.meallayout);
                assertFalse(c.streamsearch.isChecked());
                c.mealingredient.setText("Hafer");
                c.mealquantity.setText("30");
                c.under.setText("12");
                c.above.setText("80");
                var remove = GlucoseCurve.class.getDeclaredMethod("removeSearchEditor");
                remove.setAccessible(true);
                remove.invoke(c);
                assertEquals(0, a.screen.getChildCount());
                MainActivity.clearonback();
                c.startsearch();
                assertEquals(0, c.searchspinner.getSelectedItemPosition());
                assertEquals("12", c.under.getText().toString());
                assertEquals("80", c.above.getText().toString());
                assertEquals("30", c.mealquantity.getText().toString());
                assertEquals("Hafer", c.mealingredient.getText().toString());
            }
        }
        var q = new OverlayMatrix();
        q.w = 2 * w;
        q.h = 2 * h;
        q.a = a;
        String type = days ? "days" : meal ? "ingredients" : "search";
        if (loc.equals("de") && scale == 1) {
            for (int i = 0; i < 2; i++) {
                form.force(a.screen);
                DisplayPreview.render(a.screen, q.w, q.h, "check-" + type + "-" + id);
            }
        }
        q.panel(type, id, false);
        pages++;
    }
    @Test
    public void search() throws Exception {
        for (String loc : "de en ar az be es fa fr hi it ja ko nl pl pt ru sv tr uk uz zh".split(" ")) {
            for (int[] wh : new int[][] {{320, 568}, {390, 840}, {568, 320}, {840, 400}})
                for (float scale : new float[] {1, 1.3f, 2})
                    for (int i = 0; i < 3; i++) go(loc, wh[0], wh[1], scale, i == 1, i == 2);
        }
        System.out.println("QUERIES " + pages);
    }
}
