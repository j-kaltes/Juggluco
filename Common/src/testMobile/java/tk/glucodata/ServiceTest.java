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
public class ServiceTest {
    int count = 0;
    @After
    public void restore() {
        new FormMatrix().restore();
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
        String[] links = {a.getString(R.string.uploader), a.getString(R.string.webserver), "Dexcom Clarity",
                "LibreView"};
        String[] names = {"uploader", "server", "clarity", "libreview"};
        for (int i = 0; i < links.length; i++) {
            var item = find(scene.root, Button.class, links[i]);
            assertNotNull(links[i], item);
            assertTrue(item.isEnabled());
            item.performClick();
            var view = a.captured;
            assertNotSame(view, scene.root);
            if (i < 3) {
                var matrix = new ConnectionMatrix();
                if (i < 2)
                    matrix.layout(f, scene, id, names[i], w, h, demo);
                else {
                    String tag = "clarity/" + id;
                    view.setLayoutDirection(a.getResources().getConfiguration().getLayoutDirection());
                    f.force(view);
                    view.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
                    view.layout(0, 0, w, h);
                    var scroll = find(view, ScrollView.class, null);
                    var content = scroll.getChildAt(0);
                    assertTrue(tag + " invalid viewport", scroll.getHeight() > 50 && scroll.getWidth() > 96);
                    assertTrue(tag + " top", scroll.getTop() >= MainActivity.systembarTop);
                    assertTrue(tag + " left", scroll.getLeft() >= MainActivity.systembarLeft);
                    assertTrue(tag + " bottom", scroll.getBottom() <= h - MainActivity.systembarBottom);
                    assertTrue(tag + " right", scroll.getRight() <= w - MainActivity.systembarRight);
                    DisplayMatrix.check(content, 0, 0, scroll.getWidth(), content.getHeight(), tag);
                    f.verify(content, tag, new HashSet<>());
                    if (content.getHeight() > scroll.getHeight()) {
                        assertTrue(tag + " scrolling", scroll.canScrollVertically(1));
                        scroll.scrollTo(0, content.getHeight());
                        var save = find(content, Button.class, a.getString(R.string.save));
                        assertTrue(tag + " save button visible",
                                save.getBottom() - scroll.getScrollY() <= scroll.getHeight());
                        assertTrue(tag + " save button top", save.getTop() - scroll.getScrollY() >= 0);
                        scroll.scrollTo(0, 0);
                    }
                    if (demo)
                        DisplayPreview.render(a.screen, w, h, "connect-clarity-" + id);
                }
                count++;
            }
            CheckBox amounts = find(
                    view, CheckBox.class, a.getString(i == 1 ? R.string.treatments : R.string.sendamounts));
            assertNotNull(amounts);
            if (i == 2) {
                assertFalse(amounts.getClass().getSimpleName().equals("ConnectionButton"));
                assertTrue(find(view, Button.class, a.getString(R.string.clarity_categories))
                                .hasOnClickListeners());
            } else {
                scene.state(amounts, false);
                if (demo) {
                    amounts.performClick();
                    assertNotSame(view, a.captured);
                    assertEquals(View.INVISIBLE, view.getVisibility());
                    var option = find(a.captured, CheckBox.class, amounts.getText().toString());
                    assertNotNull(option);
                    assertFalse(option.isChecked());
                    option.performClick();
                    scene.click(R.string.closename);
                    assertEquals(View.VISIBLE, view.getVisibility());
                    scene.state(amounts, true);
                    System.out.println(
                            "MAPPING " + names[i] + " nested amount selection returns saved state");
                }
            }
            a.doonback();
            assertTrue(item.isEnabled());
            assertEquals(View.VISIBLE, scene.root.getVisibility());
            assertEquals(1, a.screen.getChildCount());
        }
        MainActivity.clearonback();
        a.screen.removeAllViews();
    }
    @Test
    public void demo() throws Exception {
        for (String loc : new String[] {"de", "en"})
            for (int[] wh : new int[][] {{390, 840}, {840, 400}}) test(loc, wh[0], wh[1], 1f, true);
    }
    @Test
    public void services() throws Exception {
        for (String loc : "de en ar az be es fa fr hi it ja ko nl pl pt ru sv tr uk uz zh".split(" ")) {
            for (int[] wh : new int[][] {{320, 568}, {390, 840}, {568, 320}, {840, 400}})
                for (float scale : new float[] {1, 1.3f, 2}) test(loc, wh[0], wh[1], scale, false);
        }
        System.out.println("SERVICES " + count + " real dialogs (server, uploader, Clarity)");
    }
}
