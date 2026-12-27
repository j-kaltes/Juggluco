// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;
import static org.junit.Assert.*;
import static tk.glucodata.util.getColorFromTheme;

import android.graphics.Color;
import android.view.*;
import android.widget.*;
import androidx.core.graphics.ColorUtils;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import tk.glucodata.FormTest.Demo;
import tk.glucodata.settings.AppTheme;

@RunWith(RobolectricTestRunner.class)
@Config(application = FormTest.TestApplication.class, sdk = 35,
        qualifiers = "de-rDE-w390dp-h840dp-port-xhdpi", shadows = {Demo.class, OverlayTest.DummyCurve.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ConnectionThemes {
    @After
    public void restore() {
        new FormMatrix().restore();
        Demo.oval = false;
        Demo.theme = 0;
    }
    @Test
    public void themes() throws Exception {
        int cases = 0;
        for (var theme : AppTheme.values())
            for (boolean oval : new boolean[] {false, true}) {
                var t = new ConnectionTest();
                Demo.oval = oval;
                Demo.theme = theme.ordinal();
                t.init();
                var a = t.a;
                DynamicThemeUtils.setTheme(a);
                Applic.app.setbackgroundcolor(a);
                t.exchanges();
                var m = new FormMatrix();
                m.a = a;
                m.page(t.root, 390, 840, theme.name() + "-" + oval);
                CheckBox chosen = t.links.get(2);
                CheckBox off = t.links.get(0);
                t.state(chosen, true);
                t.state(off, false);
                int color = getColorFromTheme(a, R.attr.colorButtonBackground);
                int text = off.getCurrentTextColor();
                int badge = org.robolectric.util.ReflectionHelpers.getField(chosen, "highlight");
                int label = org.robolectric.util.ReflectionHelpers.getField(chosen, "foreground");
                int inactive = org.robolectric.util.ReflectionHelpers.getField(off, "muted");
                double offContrast = ColorUtils.calculateContrast(text, inactive | 0xff000000);
                double onContrast = ColorUtils.calculateContrast(label, badge | 0xff000000);
                if (!oval)
                    System.out.printf(Locale.US, "COLOR %-24s %08x %08x %08x %08x %5.2f %5.2f%n",
                            theme.name(), color, text, badge, label, onContrast, offContrast);
                if ((theme == AppTheme.CyberpunkNeon || theme == AppTheme.LIGHT
                            || theme == AppTheme.NORDICFROST || theme == AppTheme.OBSIDIAN
                            || theme == AppTheme.DEFAULT || theme == AppTheme.HighVisibility)
                        && (!oval || theme == AppTheme.OBSIDIAN))
                    DisplayPreview.render(t.root, 780, 1680, "choice-" + theme.name() + "-" + oval);
                assertTrue(theme.name() + " status contrast " + onContrast + " / " + offContrast,
                        onContrast >= 4.5 && offContrast >= 4.5);
                assertNotEquals(theme.name(), badge, color);
                ++cases;
                a.screen.removeAllViews();
                MainActivity.clearonback();
            }
        System.out.println("CONNECTIONTHEMES " + cases);
    }
}
