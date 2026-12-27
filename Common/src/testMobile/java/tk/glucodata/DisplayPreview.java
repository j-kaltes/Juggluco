// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;
import static org.junit.Assert.*;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.io.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35, qualifiers = "de-rDE-w840dp-h400dp-land-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DisplayPreview {
    public static class Preview extends AppCompatActivity {
        protected void onCreate(Bundle b) {
            setTheme(R.style.AppTheme_Base);
            super.onCreate(b);
        }
    }
    static void render(View v, int w, int h, String id) throws Exception {
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, w, h);
        v.jumpDrawablesToCurrentState();
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(b));
        File file = new File(
                System.getProperty("juggluco.ui.previews", "build/reports/juggluco-ui"), id + ".png");
        java.nio.file.Files.createDirectories(file.getParentFile().toPath());
        try (FileOutputStream s = new FileOutputStream(file)) {
            assertTrue(id, b.compress(Bitmap.CompressFormat.PNG, 100, s));
        } finally {
            b.recycle();
        }
    }
    @Test
    public void menu() throws Exception {
        try (var ctrl = Robolectric.buildActivity(Preview.class).setup()) {
            var a = ctrl.get();
            View v = a.getLayoutInflater().inflate(R.layout.menus, null, false);
            v.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            v.setBackgroundColor(
                    DynamicThemeUtils.resolveAttributeColor(a, android.R.attr.windowBackground, Color.BLACK));
            ((Button) v.findViewById(R.id.about)).setText(R.string.photo);
            ((Button) v.findViewById(R.id.about))
                    .setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.menu_photo, 0, 0, 0);
            for (int id :
                    new int[] {R.id.stream, R.id.history, R.id.amounts, R.id.systemui, R.id.calibratedstream})
                ((CheckBox) v.findViewById(id)).setChecked(true);
            render(v, 1680, 800, "menu1");
        }
    }
}
