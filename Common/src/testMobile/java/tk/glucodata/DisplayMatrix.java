// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;

import static org.junit.Assert.*;
import static tk.glucodata.DisplayPreview.*;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import tk.glucodata.settings.AppTheme;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35, qualifiers = "de-rDE-w840dp-h400dp-land-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DisplayMatrix {
    static Context style(Context a, String loc, int w, int h, float scale, int style) {
        Configuration c = new Configuration(a.getResources().getConfiguration());
        c.fontScale = scale;
        c.screenWidthDp = w;
        c.screenHeightDp = h;
        c.smallestScreenWidthDp = Math.min(w, h);
        c.orientation = w > h ? 2 : 1;
        c.setLocale(Locale.forLanguageTag(loc));
        c.setLayoutDirection(Locale.forLanguageTag(loc));
        return new ContextThemeWrapper(a.createConfigurationContext(c), style);
    }
    static void selectable(View v) {
        if (v instanceof TextView text && !(v instanceof EditText))
            text.setTextIsSelectable(true);
        if (v instanceof ViewGroup g)
            for (int i = 0; i < g.getChildCount(); i++) selectable(g.getChildAt(i));
    }
    static int check(View v, int x, int y, int w, int h, String tag) {
        if (v.getVisibility() != View.VISIBLE)
            return 0;
        int n = 0;
        if (v instanceof TextView t) {
            var l = t.getLayout();
            int tw = v.getWidth() - t.getCompoundPaddingLeft() - t.getCompoundPaddingRight();
            int th = v.getHeight() - t.getCompoundPaddingTop() - t.getCompoundPaddingBottom();
            if (t instanceof Button) {
                n++;
                if (v.getWidth() < 96 || v.getHeight() < 96)
                    fail("SHORT " + tag + " " + t.getText() + " " + v.getWidth() + "x" + v.getHeight());
            }
            if (x < 0 || x + v.getWidth() > w || y < 0 || y + v.getHeight() > h)
                fail("OUT " + tag + " " + t.getText());
            if (t.length() > 0) {
                if (l == null || l.getLineCount() == 0 || l.getHeight() > th + 1
                        || l.getLineEnd(l.getLineCount() - 1) < t.length()
                        || l.getEllipsisCount(l.getLineCount() - 1) > 0) {
                    fail("CLIP " + tag + " " + t.getText() + " " + tw + "x" + th + " layout "
                            + (l == null ? "null" : l.getWidth() + "x" + l.getHeight()));
                }
                if (l != null)
                    for (int j = 0; j < l.getLineCount(); j++)
                        if (l.getLineMax(j) > tw + 1)
                            fail("WRAP " + tag + " " + t.getText() + " " + l.getLineMax(j) + " " + tw);
            }
        }
        if (v instanceof ViewGroup g)
            for (int i = 0; i < g.getChildCount(); i++) {
                View child = g.getChildAt(i);
                n += check(child, x + child.getLeft(), y + child.getTop(), w, h, tag);
            }
        return n;
    }
    void page(Context ctx, String loc, int w, int h, float scale, AppTheme theme, String id, int radius,
            boolean oval) throws Exception {
        Context a =
                style(ctx, loc, w, h, scale, theme == null ? R.style.AppTheme_Base : theme.getStyleResId());
        View v = LayoutInflater.from(a).inflate(R.layout.menus, null, false);
        v.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        v.setBackgroundColor(
                DynamicThemeUtils.resolveAttributeColor(a, android.R.attr.windowBackground, Color.BLACK));
        ((Button) v.findViewById(R.id.about)).setText(R.string.photo);
        ((Button) v.findViewById(R.id.about))
                .setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.menu_photo, 0, 0, 0);
        for (int i :
                new int[] {R.id.stream, R.id.history, R.id.amounts, R.id.systemui, R.id.calibratedstream})
            ((CheckBox) v.findViewById(i)).setChecked(true);
        if (theme != null && theme != AppTheme.DEFAULT)
            DynamicThemeUtils.applyTheme(v, radius, oval);
        selectable(v);
        if (id != null)
            render(v, 2 * w, 2 * h, id);
        else {
            v.measure(View.MeasureSpec.makeMeasureSpec(w * 2, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(h * 2, View.MeasureSpec.EXACTLY));
            v.layout(0, 0, w * 2, h * 2);
        }
        int content = v instanceof ScrollView s ? s.getChildAt(0).getHeight() : v.getHeight();
        String key =
                loc + "/" + w + "x" + h + "/" + scale + "/" + (theme == null ? "default" : theme.toString());
        if (id != null)
            System.out.println("SIZE " + key + " height " + content / 2 + "dp");
        int count = check(v, 0, 0, 2 * w, content, key);
        assertEquals(31, count);
    }
    @Test
    public void menu() throws Exception {
        try (var ctrl = Robolectric.buildActivity(Preview.class).setup()) {
            var ctx = ctrl.get();
            page(ctx, "de", 840, 400, 1, null, "de", 11, false);
            page(ctx, "de", 640, 340, 1, null, "compact", 11, false);
            page(ctx, "en", 800, 410, 1, AppTheme.LIGHT, "light", 12, false);
            page(ctx, "de", 390, 840, 1, null, "portrait", 11, false);
            page(ctx, "ar", 820, 405, 1, AppTheme.OCEANIC, "rtl", 14, false);
            page(ctx, "fr", 720, 360, 1.3f, AppTheme.LearningLime, "large", 22, true);
        }
    }
    @Test
    public void matrix() throws Exception {
        int count = 0;
        try (var ctrl = Robolectric.buildActivity(Preview.class).setup()) {
            var ctx = ctrl.get();
            for (String loc : "en ar az be de es fa fr hi it ja ko nl pl pt ru sv tr uk uz zh".split(" ")) {
                for (int[] size : new int[][] {{320, 560}, {360, 756}, {570, 312}, {600, 320}, {640, 335},
                             {768, 360}, {840, 400}, {1280, 720}}) {
                    for (float scale : new float[] {1f, 1.3f, 2f}) {
                        page(ctx, loc, size[0], size[1], scale, null, null, 11, false);
                        count++;
                    }
                }
            }
            for (AppTheme theme : AppTheme.values()) {
                page(ctx, "de", 840, 400, 1, theme, null, 12, false);
                page(ctx, "en", 800, 390, 1, theme, null, 22, true);
                count += 2;
            }
        }
        System.out.println("MATRIX " + count);
    }
}
