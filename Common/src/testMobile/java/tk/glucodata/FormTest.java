// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;
import static org.junit.Assert.*;
import static tk.glucodata.DisplayPreview.*;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import tk.glucodata.settings.AppTheme;
import tk.glucodata.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(application = FormTest.TestApplication.class, sdk = 35,
        qualifiers = "de-rDE-w840dp-h400dp-land-xhdpi", shadows = {FormTest.Demo.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class FormTest {
    public static class TestApplication extends Applic {
        @Override
        public void onCreate() {}
    }
    @Implements(value = Natives.class, isInAndroidSdk = false)
    public static class Demo {
        static int side, writes;
        // Observe what the real curve sends across JNI without starting OpenGL or loading sensors.
        static boolean firstLandscape, useSurface;
        static int displayRotation = -1;
        @Implementation
        public static void setDisplayRotation(
                int rotation, boolean reverse, boolean locked, boolean current) {
            displayRotation = rotation;
            firstLandscape = locked;
            useSurface = current;
        }
        static boolean auto, turn;
        @Implementation
        public static int getScreenOrientation() {
            return side;
        }
        @Implementation
        public static boolean getRotate() {
            return auto;
        }
        @Implementation
        public static boolean getRotateText() {
            return turn;
        }
        @Implementation
        public static void setScreenOrientation(int val) {
            side = val;
            writes++;
        }
        @Implementation
        public static void setRotate(boolean val) {
            auto = val;
            writes++;
        }
        @Implementation
        public static void setRotateText(boolean val) {
            turn = val;
            writes++;
        }
        @Implementation
        public static boolean getshowhistories() {
            return true;
        }
        @Implementation
        public static boolean getshowstream() {
            return true;
        }
        @Implementation
        public static boolean getshownumbers() {
            return true;
        }
        @Implementation
        public static String getApiSecret() {
            return "";
        }
        @Implementation
        public static String getnightuploadurl() {
            return "";
        }
        @Implementation
        public static String getnightuploadsecret() {
            return "";
        }
        @Implementation
        public static String nightError() {
            return "";
        }
        @Implementation
        public static int getinterval() {
            return 5;
        }
        @Implementation
        public static int getsslport() {
            return 17581;
        }
        @Implementation
        public static int gethttpport() {
            return 17580;
        }
        @Implementation
        public static boolean getXdripServerLocal() {
            return true;
        }
        @Implementation
        public static boolean canSendNumbers(int night) {
            return true;
        }
        @Implementation
        public static ClarityStatus clarityStatus() {
            var state = new ClarityStatus();
            state.available = true;
            state.since = 1735690200L;
            state.account = "example.invalid";
            return state;
        }
        static int theme = 0;
        static boolean oval = false;
        @Implementation
        public static int getTheme() {
            return theme;
        }
        @Implementation
        public static int getradius() {
            return 10;
        }
        @Implementation
        public static boolean getisOval() {
            return oval;
        }
        static final String receiver = "org.example.receiver";
        static String[][] receivers = {new String[0], new String[0], new String[] {receiver}, new String[0]};
        static int receiverWrites;
        static boolean useLibre = true;
        static final int[] calwrites = new int[3];
        static boolean[] calibrated = {false, true, false};
        @Implementation
        public static String[] everSenseRecepters() {
            return receivers[0];
        }
        @Implementation
        public static String[] librelinkRecepters() {
            return receivers[1];
        }
        @Implementation
        public static String[] xdripRecepters() {
            return receivers[2];
        }
        @Implementation
        public static String[] glucodataRecepters() {
            return receivers[3];
        }
        @Implementation
        public static boolean geteverSensebroadcast() {
            return receivers[0].length > 0;
        }
        @Implementation
        public static boolean getlibrelinkused() {
            return receivers[1].length > 0;
        }
        @Implementation
        public static boolean getxbroadcast() {
            return receivers[2].length > 0;
        }
        @Implementation
        public static boolean getJugglucobroadcast() {
            return receivers[3].length > 0;
        }
        @Implementation
        public static void seteverSenseRecepters(String[] names) {
            receivers[0] = names;
            receiverWrites++;
        }
        @Implementation
        public static void setlibrelinkRecepters(String[] names) {
            receivers[1] = names;
            receiverWrites++;
        }
        @Implementation
        public static void setxdripRecepters(String[] names) {
            receivers[2] = names;
            receiverWrites++;
        }
        @Implementation
        public static void setglucodataRecepters(String[] names) {
            receivers[3] = names;
            receiverWrites++;
        }
        @Implementation
        public static boolean getuselibreview() {
            return useLibre;
        }
        @Implementation
        public static void setuselibreview(boolean value) {
            useLibre = value;
        }
        @Implementation
        public static boolean getshowcalibratedscans() {
            return calibrated[0];
        }
        @Implementation
        public static boolean getshowcalibratedstream() {
            return calibrated[1];
        }
        @Implementation
        public static boolean getshowcalibratedhistories() {
            return calibrated[2];
        }
        @Implementation
        public static void setshowcalibratedscans(boolean v) {
            calibrated[0] = v;
            calwrites[0]++;
        }
        @Implementation
        public static void setshowcalibratedstream(boolean v) {
            calibrated[1] = v;
            calwrites[1]++;
        }
        @Implementation
        public static void setshowcalibratedhistories(boolean v) {
            calibrated[2] = v;
            calwrites[2]++;
        }
        @Implementation
        public static ArrayList<String> getLabels() {
            return new ArrayList<>(Arrays.asList("Kohlenhydrate", "Glukose", "Beispiel"));
        }
        @Implementation
        public static byte getmealvar() {
            return 0;
        }
        @Implementation
        public static byte getbloodvar() {
            return 1;
        }
        @Implementation
        public static long oldestdatatime() {
            return 1700000000000L;
        }
        @Implementation
        public static long getendtime() {
            return 1700604800000L;
        }
        @Implementation
        public static void __staticInitializer__() {}
        @Implementation
        public static int getunit() {
            return 2;
        }
        @Implementation
        public static int getAnalysedays() {
            return 14;
        }
        @Implementation
        public static String advanced() {
            return "Example";
        }
        @Implementation
        public static boolean nfcsound() {
            return true;
        }
        @Implementation
        public static boolean getshowalways() {
            return true;
        }
        @Implementation
        public static boolean getsystemUI() {
            return true;
        }
        @Implementation
        public static int camerakey() {
            return 1;
        }
        @Implementation
        public static boolean hasalarmlow() {
            return true;
        }
        @Implementation
        public static boolean hasalarmhigh() {
            return true;
        }
        @Implementation
        public static boolean hasalarmloss() {
            return true;
        }
        @Implementation
        public static boolean hasvaluealarm() {
            return true;
        }
        @Implementation
        public static short readalarmsuspension(int i) {
            return (short) 15;
        }
        @Implementation
        public static float alarmlow() {
            return 70;
        }
        @Implementation
        public static float alarmhigh() {
            return 180;
        }
        @Implementation
        public static float graphlow() {
            return 40;
        }
        @Implementation
        public static float graphhigh() {
            return 240;
        }
        @Implementation
        public static float targetlow() {
            return 70;
        }
        @Implementation
        public static float targethigh() {
            return 180;
        }
        @Implementation
        public static boolean gethour24() {
            return true;
        }
    }
    public static class Host extends MainActivity {
        View captured;
        @Override
        public void addMyContentView(View v, ViewGroup.LayoutParams lp) {
            captured = v;
            DynamicThemeUtils.applyTheme(v);
            DisplayMatrix.selectable(v);
        }
        @Override
        public void themeLightBars() {}
        @Override
        public void lightBars(boolean light) {}
        @Override
        void selectionSystemUI() {}
    }
    static void screen(Host host, String name, int w, int h) throws Exception {
        var v = host.captured;
        assertNotNull(v);
        v.setLayoutDirection(host.getResources().getConfiguration().getLayoutDirection());
        render(v, w, h, name);
        ScrollView s = v instanceof ScrollView outer ? outer : (ScrollView) ((ViewGroup) v).getChildAt(0);
        int height = Math.max(v.getHeight(), s.getChildAt(0).getHeight() + s.getChildAt(0).getTop());
        int n = DisplayMatrix.check(v, 0, 0, w, height, name);
        System.out.println("FORM " + name + " " + n + " controls height=" + height / 2);
    }
    static void go(Host a, String prefix, int w, int h) throws Exception {
        a.setTheme(R.style.AppTheme_Base);
        GlucoseCurve.metrics = a.getResources().getDisplayMetrics();
        Applic.app.setbackgroundcolor(a);
        MainActivity.hasnfc = true;
        Settings.set(a);
        var settings = a.captured;
        screen(a, prefix + "settings", w, h);
        for (String name : new String[] {"alarmsettings", "displaysettings", "exchanges", "advancedalarm"}) {
            boolean display = name.equals("displaysettings");
            var method = Settings.class.getDeclaredMethod(
                    name, MainActivity.class, display ? Settings.class : View.class);
            method.setAccessible(true);
            method.invoke(null, a, display ? new Settings() : settings);
            screen(a, prefix + name, w, h);
        }
    }
    @Test
    public void demo() throws Exception {
        go(Robolectric.buildActivity(Host.class).get(), "new-", 1680, 800);
    }
    @Test
    @Config(qualifiers = "de-rDE-w390dp-h840dp-port-xhdpi")
    public void portrait() throws Exception {
        go(Robolectric.buildActivity(Host.class).get(), "port-", 780, 1680);
    }
    @Test
    @Config(qualifiers = "fr-rFR-w600dp-h335dp-land-xhdpi")
    public void small() throws Exception {
        go(Robolectric.buildActivity(Host.class).get(), "small-", 1200, 670);
    }
}
