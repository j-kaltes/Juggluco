// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;

import static org.junit.Assert.*;
import static tk.glucodata.MainActivity.*;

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
        shadows = {GraphViewTest.Calls.class, OverlayTest.DummyCurve.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class GraphViewTest {
    @Implements(value = Natives.class, isInAndroidSdk = false)
    public static class Calls extends FormTest.Demo {
        static List<String> trace = new ArrayList<>();
        @Implementation public static boolean gethour24() { return true; }
        @Implementation public static boolean staticnum() { return false; }
        @Implementation public static void graphmenu(int id) { trace.add("menu " + id); }
        @Implementation public static void graphhours(int h) { trace.add(h + " h"); }
        @Implementation public static void settonow() { trace.add("now"); }
        @Implementation public static void makenumbers() { trace.add("numbers"); }
        @Implementation public static boolean makepercentages() {
            trace.add("statistics");
            return false;
        }
    }

    static class Plot extends OrientationTest.TestCurve {
        Plot(MainActivity a) {
            super(a);
            numberview = new NumberView() {
                @Override public View addnumberview(MainActivity context) {
                    Calls.trace.add("entry");
                    return null;
                }
            };
        }
        @Override void showkeyboard(MainActivity a) { Calls.trace.add("keyboard"); }
        @Override void getnumcontrol(MainActivity a) { Calls.trace.add("list"); }
    }

    FormTest.Host a;
    GraphView view;
    View surface;
    long[] frame;
    @Before public void init() throws Exception {
        a = new OrientationTest().host();
        clearonback();
        Calls.trace.clear();
        a.getPreferences(0).edit().clear().commit();
        assertFalse(a.graphControls());
        a.getPreferences(0).edit().putBoolean("portrait", true).commit();
        assertTrue(a.graphControls());
        a.curve = new Plot(a);
        NumberView.smallScreen = false;
        // A stand-in for the GL surface lets layouts run without sensor libraries.
        surface = new View(a);
        surface.setBackgroundColor(0xff183c45);
        view = new GraphView(a, surface);
        view.setLayoutDirection(a.getResources().getConfiguration().getLayoutDirection());
        a.curve.controls = view;
        systembarLeft = systembarRight = systembarTop = systembarBottom = 0;
        long sample = System.currentTimeMillis() - 15000;
        frame = new long[]{21600, 1, 0, sample, sample + 240000, -40, 2, 1, 0, 1};
        view.update(frame, "126");
    }

    @After public void restore() {
        systembarLeft = systembarRight = systembarTop = systembarBottom = 0;
        clearonback();
    }

    static TextView find(View v, String label) {
        if (v.getVisibility() != View.VISIBLE) return null;
        if (v instanceof TextView text && (label.contentEquals(text.getText())
                || label.equals(text.getContentDescription()))) return text;
        if (v instanceof ViewGroup g)
            for (int i = 0; i < g.getChildCount(); ++i) {
                var result = find(g.getChildAt(i), label);
                if (result != null) return result;
            }
        return null;
    }
    void tap(int id) {
        String label = a.getString(id);
        var button = find(view, label);
        assertNotNull(label, button);
        assertTrue(label, button.performClick());
    }
    void layout(int w, int h, String name) throws Exception {
        for (int i = 0; i < 2; i++) {
            view.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
            view.layout(0, 0, w, h);
        }
        assertTrue(view.framed);
        assertEquals(13, DisplayMatrix.check(view, 0, 0, w, h, name));
        assertTrue(surface.getWidth() > 0 && surface.getHeight() > 0);
        for (int i = 1; i < view.getChildCount(); i++) {
            var v = view.getChildAt(i);
            assertTrue(name, v.getTop() >= systembarTop && v.getBottom() <= h - systembarBottom);
            assertTrue(name, v.getLeft() >= systembarLeft && v.getRight() <= w - systembarRight);
            assertTrue(name, v.getBottom() <= surface.getTop() || v.getTop() >= surface.getBottom()
                    || v.getRight() <= surface.getLeft() || v.getLeft() >= surface.getRight());
        }
        if (!name.startsWith("matrix"))
            DisplayPreview.render(view, w, h, name);
    }

    @Test public void phoneSizesAndLanguages() throws Exception {
        FormMatrix form = new FormMatrix();
        form.a = a;
        try {
            for (String lang : "en ar az be de es fa fr hi it ja ko nl pl pt ru sv tr uk uz zh".split(" "))
                for (int[] size : new int[][] {{320,568}, {390,840}, {640,320}, {840,400}})
                    for (float scale : new float[]{1f, 1.3f, 2f}) {
                        int w = size[0], h = size[1];
                        form.size(lang, w, h, scale, false);
                        surface = new View(a);
                        view = new GraphView(a, surface);
                        view.setLayoutDirection(a.getResources().getConfiguration().getLayoutDirection());
                        frame[7] = w == 390 ? 0 : 1;
                        view.update(frame, "126");
                        layout(w*2, h*2, "matrix-" + lang + "-" + w + "-" + scale);
                    }
        } finally {
            form.restore();
        }
    }

    @Test public void historyHeaderForGuide() throws Exception {
        FormMatrix form = new FormMatrix();
        form.a = a;
        try {
            for (String lang : new String[]{"de", "en"}) {
                form.size(lang, 390, 840, 1, false);
                surface = new View(a);
                view = new GraphView(a, surface);
                view.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                frame[1] = 0;
                view.update(frame, "126");
                layout(780, 1680, "matrix-header-" + lang);
                // Render just the Android header. The GL plot needs a device.
                View header = new View(a) {
                    @Override protected void onDraw(android.graphics.Canvas c) {
                        view.draw(c);
                    }
                };
                DisplayPreview.render(header, 780, surface.getTop(), "history-header-" + lang);
            }
        } finally {
            form.restore();
        }
    }

    @Test public void toolbarUsesGraphActions() throws Exception {
        layout(780, 1680, "graph-actions");
        assertTrue(Calls.trace.isEmpty());
        tap(R.string.menus);
        tap(R.string.time);
        tap(R.string.graphcurves);
        for (int hours : new int[]{3, 6, 12, 24})
            assertTrue(find(view, a.getString(R.string.graphhours, hours)).performClick());
        tap(R.string.now);
        tap(R.string.graphjournal);
        tap(R.string.graphstats);
        tap(R.string.graphentry);
        assertEquals(Arrays.asList("menu 0", "menu 3", "menu 2", "3 h", "6 h", "12 h",
                "24 h", "now", "numbers", "list", "statistics", "entry", "keyboard"), Calls.trace);
        Calls.trace.clear();
        setonback(() -> {});
        tap(R.string.graphentry);
        assertTrue("An open dialog must keep focus", Calls.trace.isEmpty());
    }

    @Test public void liveAndHistory() throws Exception {
        systembarTop = 52;
        systembarBottom = 88;
        layout(780, 1680, "graph-live");
        assertNotNull(find(view, "126"));
        assertNotNull(find(view, "mg/dL"));
        int originalPlotHeight = surface.getHeight();
        frame[1] = 0;
        frame[2] = 1;
        view.update(frame, "126");
        layout(780, 1680, "graph-history");
        assertNotNull(find(view, "126"));
        var six = find(view, a.getString(R.string.graphhours, 6));
        assertTrue(six.isSelected());
        assertFalse(six.isEnabled());
        frame[6] = 1;
        frame[7] = 0;
        frame[5] = 360;
        view.update(frame, "7.0");
        layout(780, 1680, "graph-mmol");
        assertNotNull(find(view, "mmol/L"));
        assertNull(find(view, "126"));
        frame[4] = System.currentTimeMillis() - 1;
        view.update(frame, "7.0");
        assertNull(find(view, "7.0"));
        assertNull(find(view, "mmol/L"));
        assertNotNull(find(view, a.getString(R.string.graphdetails)));
        frame[9] = 0;
        view.update(frame, null);
        assertNotNull(find(view, a.getString(R.string.nonewdata)));
        layout(780, 1680, "graph-unavailable");
        assertTrue("Use the space for the plot", surface.getHeight() > originalPlotHeight);
        assertTrue(Calls.trace.isEmpty());
    }

    @Test public void preservePlotAndRestoreFullWindow() throws Exception {
        layout(640, 1136, "graph-small");
        systembarLeft = 64;
        systembarRight = 30;
        systembarTop = 28;
        systembarBottom = 48;
        layout(1680, 780, "graph-wide");
        assertNotNull("Keep the value after rotation", find(view, "126"));
        assertTrue(surface.getWidth() > surface.getHeight());
        layout(1280, 640, "graph-compact");
        view.update(new long[10], null);
        DisplayPreview.render(view, 1280, 640, "graph-full");
        assertFalse(view.framed);
        assertEquals(1280, surface.getWidth());
        assertEquals(640, surface.getHeight());
        view.update(frame, "126");
        layout(1280, 640, "graph-restored");
        frame[8] = 1;
        view.update(frame, "126");
        DisplayPreview.render(view, 1280, 640, "graph-native-menu");
        assertFalse("The native menu needs taller rows", view.framed);
        frame[8] = 0;
        view.update(frame, "126");
        layout(1280, 640, "graph-return");
        a.setGraphControls(false);
        assertFalse(a.graphControls());
        assertTrue(a.portraitMode());
        DisplayPreview.render(view, 1280, 640, "graph-disabled");
        assertEquals(1280, surface.getWidth());
        assertEquals(640, surface.getHeight());
        assertFalse(view.framed);
        assertTrue(Calls.trace.isEmpty());
    }
}
