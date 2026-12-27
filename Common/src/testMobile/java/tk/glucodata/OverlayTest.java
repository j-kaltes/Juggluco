// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;
import static android.view.ViewGroup.LayoutParams.*;
import static org.junit.Assert.*;
import static tk.glucodata.DisplayMatrix.*;
import static tk.glucodata.DisplayPreview.*;

import android.content.Context;
import android.graphics.Color;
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
public class OverlayTest {
    @Implements(value = GlucoseCurve.class, isInAndroidSdk = false)
    public static class DummyCurve extends org.robolectric.shadows.ShadowGLSurfaceView {
        @Implementation
        public void __constructor__(MainActivity host) {}
    }
    public static class OverlayHost extends FormTest.Host {
        FrameLayout screen;
        @Override
        public android.graphics.Point getWindowSize() {
            return new android.graphics.Point(GlucoseCurve.getwidth(), GlucoseCurve.getheight());
        }
        @Override
        public void addMyContentView(View v, ViewGroup.LayoutParams lp) {
            super.addMyContentView(v, lp);
            screen.addView(v, lp);
        }
    }
    OverlayHost a;
    int w, h;
    @Before
    public void init() {
        a = Robolectric.buildActivity(OverlayHost.class).get();
        a.setTheme(R.style.AppTheme_Base);
        GlucoseCurve.metrics = a.getResources().getDisplayMetrics();
        var c = a.getResources().getConfiguration();
        w = 2 * c.screenWidthDp;
        h = 2 * c.screenHeightDp;
        GlucoseCurve.setgeo(w, h);
        MainActivity.screenwidth = w;
        MainActivity.screenheight = h;
        Applic.app.setbackgroundcolor(a);
        a.screen = new FrameLayout(a);
        a.screen.setLayoutDirection(c.getLayoutDirection());
        a.screen.setBackgroundColor(Applic.backgroundcolor);
        NumberView.smallScreen = false;
        a.curve = new GlucoseCurve(a);
        org.robolectric.util.ReflectionHelpers.setField(a.curve, "mContext", a);
        org.robolectric.util.ReflectionHelpers.setField(a.curve, "minutes", new int[] {-1, -1});
        a.curve.numberview = new NumberView();
        a.curve.statspresent = true;
    }
    void capture(String name) throws Exception {
        String tag = "panel-" + name + "-" + w / 2;
        render(a.screen, w, h, tag);
        render(a.screen, w, h, tag);
        for (int i = 0; i < a.screen.getChildCount(); i++) {
            View v = a.screen.getChildAt(i);
            System.out.printf("PANEL %s %d left %.1f top %.1f size %dx%d%n", tag, i, v.getX() / 2,
                    v.getY() / 2, v.getWidth() / 2, v.getHeight() / 2);
            check(v, Math.round(v.getX()), Math.round(v.getY()), w, h, tag);
        }
    }
    void amount(int type, String name) throws Exception {
        var nv = a.curve.numberview;
        nv.addnumberview(a, 1, 1771327800000L, Float.MAX_VALUE, type, -1);
        nv.setmealbutton(type, 1, 0, false);
        nv.showkeyboard(a);
        capture(name);
    }
    @Test
    public void number() throws Exception {
        amount(0, "amount");
    }
    @Test
    public void numberWithCheck() throws Exception {
        amount(1, "check");
    }
    @Test
    @Config(qualifiers = "de-rDE-w840dp-h400dp-land-xhdpi")
    public void numberLandscape() throws Exception {
        amount(0, "amount");
    }
    @Test
    @Config(qualifiers = "fr-rFR-w320dp-h568dp-port-xhdpi")
    public void numberSmall() throws Exception {
        amount(0, "amount");
    }
    @Test
    public void watches() throws Exception {
        Watch.show(a);
        capture("watch");
    }
    @Test
    public void stats() throws Exception {
        Stats.mkstats(a);
        capture("stats");
    }
    @Test
    public void export() throws Exception {
        new Dialogs(2f).showexport(a, w, h, null);
        capture("export");
    }
    @Test
    @Config(qualifiers = "de-rDE-w840dp-h400dp-land-xhdpi")
    public void exportLandscape() throws Exception {
        export();
    }
}
