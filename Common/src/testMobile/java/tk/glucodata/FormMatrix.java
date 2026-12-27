// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;

import static org.junit.Assert.*;

import android.content.res.Configuration;
import android.view.*;
import android.widget.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import tk.glucodata.FormTest.Host;
import tk.glucodata.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(application = FormTest.TestApplication.class, sdk = 35,
        qualifiers = "de-rDE-w390dp-h840dp-port-xhdpi", shadows = {FormTest.Demo.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class FormMatrix {
    static int gets;
    Host a;
    @After
    public void restore() {
        MainActivity.systembarLeft = MainActivity.systembarRight = MainActivity.systembarTop =
                MainActivity.systembarBottom = 0;
        MainActivity.rtl = false;
        MainActivity.clearonback();
    }
    void size(String lang, int w, int h, float scale, boolean bars) {
        var res = a.getResources();
        Configuration c = new Configuration(res.getConfiguration());
        c.fontScale = scale;
        c.screenWidthDp = w;
        c.screenHeightDp = h;
        c.smallestScreenWidthDp = Math.min(w, h);
        c.orientation = w > h ? 2 : 1;
        var locale = Locale.forLanguageTag(lang);
        c.setLocale(locale);
        c.setLayoutDirection(locale);
        res.updateConfiguration(c, res.getDisplayMetrics());
        MainActivity.rtl = c.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        MainActivity.screenwidth = w * 2;
        MainActivity.screenheight = h * 2;
        MainActivity.systembarTop = bars ? 48 : 0;
        MainActivity.systembarBottom = bars && w < h ? 64 : 0;
        MainActivity.systembarLeft = bars && w > h ? 32 : 0;
        MainActivity.systembarRight = bars && w > h ? 80 : 0;
        GlucoseCurve.metrics = res.getDisplayMetrics();
        GlucoseCurve.setgeo(w * 2, h * 2);
        Applic.app.setbackgroundcolor(a);
    }
    void force(View view) {
        view.forceLayout();
        if (view instanceof Layout l)
            try {
                var m = Layout.class.getDeclaredMethod(
                        "applySystemBars", int.class, int.class, int.class, int.class);
                m.setAccessible(true);
                m.invoke(l, MainActivity.systembarLeft, MainActivity.systembarTop,
                        MainActivity.systembarRight, MainActivity.systembarBottom);
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        if (view instanceof ViewGroup g)
            for (int i = 0; i < g.getChildCount(); i++) force(g.getChildAt(i));
    }
    void verify(View v, String tag, Set<View> controls) {
        if (v instanceof Button || v instanceof Spinner || v instanceof EditText) {
            assertTrue("duplicate " + tag, controls.add(v));
            if (v.getVisibility() == View.VISIBLE) {
                if (v.getWidth() < 96 || v.getHeight() < 96)
                    fail(String.format(Locale.ROOT, "SMALL %s %s %dx%d", tag,
                            v instanceof TextView t ? t.getText() : v.getClass().getName(), v.getWidth(),
                            v.getHeight()));
                assertTrue(tag + " zero-sized " + v, v.getWidth() > 0 && v.getHeight() > 0);
            }
        }
        if (v instanceof ViewGroup g)
            for (int i = 0; i < g.getChildCount(); i++) {
                var c = g.getChildAt(i);
                if (g instanceof Layout && c.getVisibility() == View.VISIBLE) {
                    if (c.getLeft() < 0 || c.getRight() > g.getWidth() || c.getBottom() > g.getHeight())
                        fail("EDGE " + tag + " " + c + " " + g.getWidth() + "x" + g.getHeight());
                    for (int j = 0; j < i; j++) {
                        var e = g.getChildAt(j);
                        if (e.getVisibility() == View.VISIBLE && e.getTop() < c.getBottom()
                                && e.getBottom() > c.getTop() && e.getLeft() < c.getRight()
                                && e.getRight() > c.getLeft())
                            fail("OVERLAP " + tag + " " + e + " " + c);
                    }
                }
                verify(c, tag, controls);
            }
    }
    Set<View> page(View view, int w, int h, String tag) throws Exception {
        view.setLayoutDirection(a.getResources().getConfiguration().getLayoutDirection());
        force(view);
        view.measure(View.MeasureSpec.makeMeasureSpec(w * 2, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h * 2, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, w * 2, h * 2);
        var scroll = view instanceof ScrollView s ? s : (ScrollView) ((ViewGroup) view).getChildAt(0);
        int height = scroll.getChildAt(0).getHeight() + scroll.getChildAt(0).getTop();
        if (scroll.getHeight() > 2 * h + 2)
            fail("NOSCROLL " + tag + " " + scroll.getHeight() + " " + 2 * h);
        DisplayMatrix.check(view, 0, 0, w * 2, Math.max(h * 2, height), tag);
        var controls = new HashSet<View>();
        verify(view, tag, controls);
        gets++;
        return controls;
    }
    void go(String lang, int w, int h, float scale, boolean nfc) throws Exception {
        a = Robolectric.buildActivity(Host.class).get();
        a.setTheme(R.style.AppTheme_Base);
        size(lang, w, h, scale, true);
        MainActivity.hasnfc = nfc;
        Settings.set(a);
        var settings = a.captured;
        String suffix = lang + "-" + w + "x" + h + "-" + scale + "-" + nfc;
        for (String name :
                new String[] {"settings", "alarmsettings", "displaysettings", "exchanges", "advancedalarm"}) {
            if (!name.equals("settings")) {
                settings.setVisibility(View.VISIBLE);
                boolean display = name.equals("displaysettings");
                var method = Settings.class.getDeclaredMethod(
                        name, MainActivity.class, display ? Settings.class : View.class);
                method.setAccessible(true);
                method.invoke(null, a, display ? new Settings() : settings);
            }
            var view = a.captured;
            String tag = name + "/" + suffix;
            var old = page(view, w, h, tag);
            if (lang.equals("de") && scale == 1.3f && w == 320)
                DisplayPreview.render(view, 2 * w, 2 * h, "narrow-" + name);
            size(lang, h, w, scale, true);
            var rotated = page(view, h, w, tag + "-turn");
            assertEquals(tag, old, rotated);
            if (lang.equals("de") && scale == 1 && w == 840)
                DisplayPreview.render(view, 2 * h, 2 * w, "rotate-" + name);
            size(lang, w, h, scale, true);
            var restored = page(view, w, h, tag + "-again");
            assertEquals(tag, old, restored);
        }
        MainActivity.clearonback();
    }
    @Test
    public void matrix() throws Exception {
        gets = 0;
        for (String loc : "en ar az be de es fa fr hi it ja ko nl pl pt ru sv tr uk uz zh".split(" ")) {
            for (int[] wh : new int[][] {{320, 568}, {390, 840}, {568, 320}, {840, 400}})
                for (float scale : new float[] {1, 1.3f, 2}) go(loc, wh[0], wh[1], scale, scale != 1.3f);
        }
        System.out.println("FORMS " + gets);
    }
}
