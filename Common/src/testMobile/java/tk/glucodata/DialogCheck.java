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
        qualifiers = "de-rDE-w390dp-h840dp-port-xhdpi", shadows = {FormTest.Demo.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DialogCheck {
    int width, height;
    String key;
    Context host;
    void size(View v, String tag, boolean save) throws Exception {
        v.setLayoutDirection(host.getResources().getConfiguration().getLayoutDirection());
        if (save)
            render(v, width, height, "dialog-" + tag);
        else {
            v.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            v.layout(0, 0, width, height);
        }
    }
    void test(Context origin, String loc, int w, int h, float scale, boolean demo) throws Exception {
        host = style(origin, loc, w, h, scale, R.style.AppTheme_Base);
        width = 2 * w;
        height = 2 * h;
        key = loc + "-" + w + "x" + h + "-" + scale;
        var inflater = LayoutInflater.from(host);
        FrameLayout root = new FrameLayout(host);
        root.setBackgroundColor(
                DynamicThemeUtils.resolveAttributeColor(host, android.R.attr.windowBackground, Color.BLACK));
        View form = inflater.inflate(R.layout.librenumoptions, null, false);
        form.setBackgroundResource(R.drawable.dialogbackground);
        form.setPadding(8, 0, 8, 8);
        var label = (TextView) form.findViewById(R.id.label);
        label.setText(R.string.carbo);
        var group = (RadioGroup) form.findViewById(R.id.group);
        group.check(R.id.food);
        assertEquals(5, group.getChildCount());
        assertTrue(form.findViewById(R.id.librenum) instanceof GridLayout);
        assertTrue(form.findViewById(R.id.weight) instanceof EditText);
        selectable(form);
        root.addView(
                form, new FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));
        size(root, "libre", demo);
        int heightLimit = form instanceof ScrollView s ? s.getChildAt(0).getHeight() : form.getHeight();
        assertEquals(8, check(root, 0, 0, width, heightLimit, key + "/libre"));
        assertTrue(form.findViewById(R.id.save).getHeight() > 0);
        root.removeAllViews();
        View overlay = inflater.inflate(R.layout.view_unpair_progress_overlay, null, false);
        assertEquals(View.GONE, overlay.getVisibility());
        assertEquals(View.GONE, overlay.findViewById(R.id.unpairCloseButton).getVisibility());
        overlay.setVisibility(View.VISIBLE);
        overlay.findViewById(R.id.unpairCloseButton).setVisibility(View.VISIBLE);
        root.addView(overlay, new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));
        size(root, "unpair", demo);
        var close = overlay.findViewById(R.id.unpairCloseButton);
        View container = (View) close.getParent();
        int unpairHeight = container.getHeight();
        check(container, 0, 0, container.getWidth(), unpairHeight, key + "/unpair");
        int maxh = close.getHeight();
        for (View p = close; p.getParent() instanceof View v; p = v) maxh += p.getTop();
        if (maxh > height
                && !(overlay.findViewById(R.id.unpairTitle).getParent().getParent() instanceof ScrollView))
            fail("HIDDEN " + key + " unpair bottom " + maxh + " > " + height);
        root.removeAllViews();
        var tab = (GridLayout) inflater.inflate(R.layout.bluesensor, null, false);
        assertEquals(16, tab.getChildCount());
        for (int i = 4; i < 16; i++) {
            TextView t = (TextView) tab.getChildAt(i);
            if (i % 4 != 0)
                t.setText(i % 4 == 1 ? "12:34" : "—");
        }
        HorizontalScrollView hs = new HorizontalScrollView(host);
        hs.addView(tab, new ViewGroup.MarginLayoutParams(WRAP_CONTENT, WRAP_CONTENT));
        root.addView(hs, new FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT, Gravity.CENTER));
        size(root, "sensor", demo);
        check(tab, 0, 0, tab.getWidth(), tab.getHeight(), key + "/sensor");
    }
    @Test
    public void demos() throws Exception {
        var ctx = Robolectric.buildActivity(FormTest.Host.class).get();
        test(ctx, "de", 390, 840, 1, true);
        test(ctx, "fr", 320, 568, 1.3f, false);
        test(ctx, "de", 840, 400, 1, false);
        test(ctx, "de", 600, 320, 2, false);
        test(ctx, "ar", 360, 640, 1.3f, false);
    }
    @Test
    public void matrix() throws Exception {
        var ctx = Robolectric.buildActivity(FormTest.Host.class).get();
        int n = 0;
        for (var loc : new String[] {"ar", "az", "be", "de", "en", "es", "fa", "fr", "hi", "it", "ja", "ko",
                     "nl", "pl", "pt", "ru", "sv", "tr", "uk", "uz", "zh"})
            for (var wh :
                    new int[][] {{320, 568}, {360, 640}, {390, 840}, {568, 320}, {640, 335}, {840, 400}})
                for (float scale : new float[] {1, 1.3f, 2}) {
                    test(ctx, loc, wh[0], wh[1], scale, false);
                    n++;
                }
        System.out.println("DIALOGMATRIX " + n);
    }
}
