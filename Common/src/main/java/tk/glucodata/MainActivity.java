/*      This file is part of Juggluco, an Android app to receive and display         */
/*      glucose values from Freestyle Libre 2 and 3 sensors.                         */
/*                                                                                   */
/*      Copyright (C) 2021 Jaap Korthals Altes <jaapkorthalsaltes@gmail.com>         */
/*                                                                                   */
/*      Juggluco is free software: you can redistribute it and/or modify             */
/*      it under the terms of the GNU General Public License as published            */
/*      by the Free Software Foundation, either version 3 of the License, or         */
/*      (at your option) any later version.                                          */
/*                                                                                   */
/*      Juggluco is distributed in the hope that it will be useful, but              */
/*      WITHOUT ANY WARRANTY; without even the implied warranty of                   */
/*      MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.                         */
/*      See the GNU General Public License for more details.                         */
/*                                                                                   */
/*      You should have received a copy of the GNU General Public License            */
/*      along with Juggluco. If not, see <https://www.gnu.org/licenses/>.            */
/*                                                                                   */
/*      Fri Jan 27 15:31:05 CET 2023                                                 */


package tk.glucodata;

import static android.content.Intent.EXTRA_PERMISSION_GROUP_NAME;
import static android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS;
import static android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM;
import static android.view.View.GONE;
import static androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener;
import static tk.glucodata.Applic.DontTalk;
import static tk.glucodata.Applic.RunOnUiThread;
import static tk.glucodata.Applic.TargetSDK;
import static tk.glucodata.Applic.app;
import static tk.glucodata.Applic.explicit;
import static tk.glucodata.Applic.isRelease;
import static tk.glucodata.Applic.isWearable;
import static tk.glucodata.Applic.talkbackoff;
import static tk.glucodata.Applic.talkbackon;
import static tk.glucodata.Applic.useZXing;
import static tk.glucodata.BuildConfig.SiBionics;
import static tk.glucodata.Floating.setfloatglucose;
import static tk.glucodata.Floating.shoulduseadb;
import static tk.glucodata.GlucoseCurve.STEPBACK;
import static tk.glucodata.Log.doLog;
import static tk.glucodata.Log.showbytes;
import static tk.glucodata.Natives.getInvertColors;
import static tk.glucodata.Natives.hasNeedScan;
import static tk.glucodata.Natives.setShownintro;
import static tk.glucodata.Natives.wakelibreview;
import static tk.glucodata.help.hidekeyboard;
import static tk.glucodata.settings.Settings.removeContentView;
import android.widget.TextView;
import android.widget.EditText;


import android.graphics.Rect;
import android.os.Build;
import android.graphics.Point;
import android.app.Activity;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import androidx.activity.OnBackPressedCallback;

import java.util.Arrays;

import android.database.ContentObserver;
import android.Manifest;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.ActivityManager;
import android.app.AlarmManager;
//import androidx.appcompat.app.AlertDialog;
import android.app.NotificationManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ConfigurationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.media.RingtoneManager;
import android.net.Uri;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityManager;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.UiThread;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.text.TextUtilsCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

//import androidx.activity.OnBackPressedCallback;
//import androidx.activity.OnBackPressedDispatcher;
//import com.google.android.apps.auto.sdk.CarActivity;
import tk.glucodata.DynamicThemeUtils;

//import static tk.glucodata.Natives.hidescanresults;


//public class MainActivity extends ComponentActivity implements NfcAdapter.ReaderCallback  
public class MainActivity extends AppCompatActivity implements NfcAdapter.ReaderCallback  {
public MainActivity() {
    clearonback() ;
    }
// Extending from AppCompatActivity requires to use an AppCompat theme for the Activity.
// In the manifest, for the activity, use android:theme="@style/Theme.AppCompat"

//public class MainActivity extends CarActivity implements NfcAdapter.ReaderCallback  
//    boolean    hideSystem=true;
    LaunchShit  permHealth=isWearable?null:new LaunchShit(this);
    public GlucoseCurve curve=null;
//    Button okbutton=null;
    private static final String LOG_ID = "MainActivity";
    private NfcAdapter mNfcAdapter=null;
private boolean started=false;

void bothUnitsSettings() {
       final int unit=Natives.getunit();
       if(!(unit==1||unit==2)) {
              Applic.postDelayed(()->tk.glucodata.settings.Settings.set(this),1000L);
              }
        }

private void startall() {
     if(doLog) {Log.d(LOG_ID, "startall");};
     if(!started) {
        startdisplay();
        netinitstep();
        if(isWearable) {
            if(Natives.hasData())  {
                bothUnitsSettings();
                }
            else {
                Specific.initScreen(this);
                }
            }
        else {
             //  lightBars(!getInvertColors( ));
                }
       }
   }


 void               onceshowintro() {
                 if(getlibrary.showintro) {
                   getlibrary.showintro=false;
                   MainActivity act=this;
                   act.themeLightBars();
                   help.help(R.string.introhelp,act,
                       l->{ setShownintro(true);
                           act.lightBars(!Natives.getInvertColors()); 
                           bothUnitsSettings();
                          }); 
                   }
                }
private final Deque<Runnable> permissionQueue=new ArrayDeque<>();
private final Set<Integer> pendingPermissionCodes=new HashSet<>();
private int activePermissionCode=-1;

void queuePermissionRequest(int requestCode,Runnable request) {
    RunOnUiThread(() -> {
        if(pendingPermissionCodes.add(requestCode)) {
            permissionQueue.addLast(() -> {
                activePermissionCode=requestCode;
                request.run();
                });
            nextPermissionRequest();
            }
        });
    }

private void nextPermissionRequest() {
    if(activePermissionCode==-1 && !permissionQueue.isEmpty())
        permissionQueue.removeFirst().run();
    }

private void permissionFinished(int requestCode) {
    if(activePermissionCode==requestCode) {
        activePermissionCode=-1;
        pendingPermissionCodes.remove(requestCode);
        nextPermissionRequest();
        }
    }

static private  int askedNotify=5;
boolean askNotify() {
     if(Build.VERSION.SDK_INT >=33)  {
        var perm= Manifest.permission.POST_NOTIFICATIONS;
        if(ContextCompat.checkSelfPermission(this, perm)!= PackageManager.PERMISSION_GRANTED)  {
            queuePermissionRequest(NOTIFICATION_PERMISSION_REQUEST_CODE, () -> {
                if(ContextCompat.checkSelfPermission(this, perm)==PackageManager.PERMISSION_GRANTED) {
                    askedNotify=-1;
                    Log.i(LOG_ID,"askNotify explicit");
                    explicit(this);
                    permissionFinished(NOTIFICATION_PERMISSION_REQUEST_CODE);
                    return;
                    }
                askedNotify=-1;
                {if(doLog) {Log.i(LOG_ID,"askNotify");};};
                var permar=new String[]{perm};
                if(shouldShowRequestPermissionRationale(perm) ) {
                     help.help(R.string.notificationpermission,this,l-> {
                        requestPermissions(permar, NOTIFICATION_PERMISSION_REQUEST_CODE);
                        });
                    }
                else   {
                    requestPermissions(permar, NOTIFICATION_PERMISSION_REQUEST_CODE);
                    }
                });
            return false;
            }
        }
    askedNotify=-1;
    Log.i(LOG_ID,"askNotify explicit");
    explicit(this);
    return true;
    }
public static int systembarTop=0;
public static int systembarBottom=0;
public static int systembarLeft=0;
public static int systembarRight=0;
public static int systembarStart=0;
public static int systembarEnd=0;
//public static int navigationbarLeft=0;
private void startdisplay() {
   if(doLog) {Log.i(LOG_ID,"startdisplay");};
   Applic app=    (Applic)getApplication();
    app.setbackgroundcolor(this) ;
    if(Applic.Nativesloaded)
        app.needsnatives() ;

    curve = new GlucoseCurve(this);
   {if(doLog) {Log.i(LOG_ID,"After curve = new GlucoseCurve(this);");};};
   if(!isWearable) {
      if(Build.VERSION.SDK_INT >= 30) {
             setOnApplyWindowInsetsListener(curve,(v, windowInsets) -> {
             int oldScreenWidth=screenwidth;
             int oldScreenHeight=screenheight;
             setsizes(this);
             Insets  insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
             boolean geometryChanged=oldScreenWidth!=screenwidth||oldScreenHeight!=screenheight||
                     systembarLeft!=insets.left||systembarTop!=insets.top||
                     systembarRight!=insets.right||systembarBottom!=insets.bottom;
             {if(doLog) {Log.i(LOG_ID, "systemBars: left="+insets.left+ " right="+insets.right+ " bottom="+insets.bottom+ " top="+insets.top);};};
             if(curve.controls==null||!curve.controls.framed)
                 Natives.systembar(insets.left,insets.top,insets.right,insets.bottom);

            systembarLeft=insets.left;
            systembarTop=insets.top;
            systembarRight=insets.right;
            systembarBottom=insets.bottom;
            if(rtl) {
                systembarStart=systembarRight;
                systembarEnd=systembarLeft;
                }
            else {
                systembarStart=systembarLeft;
                systembarEnd=systembarRight;
                }
             requestRender();
             if(geometryChanged) {
                if(curve.controls!=null)
                    curve.controls.requestLayout();
                curve.requestOverlayLayout();
                }
             return windowInsets;
          });
          }
    else {
        }

      lightBars(!getInvertColors( ));
      }
    if(isWearable)
        setContentView(curve);
    else {
        curve.controls=new GraphView(this,curve);
        setContentView(curve.controls);
        }

if(!isWearable) {
    applyScreenOrientation(getResources().getConfiguration());
    }
    getlibrary.getlibrary(this);//after setfilesdir for settings

    handleIntent(getIntent());
    var langstring=getString(R.string.language);
    var lang=util.getlocale().getLanguage();
    if(doLog) {Log.i(LOG_ID,"curlang="+Applic.curlang+" newlang="+langstring+" locale="+lang);};
    if(!lang.equals(Applic.curlang)) {
        Natives.setlocale(lang,Build.VERSION.SDK_INT);
        Applic.curlang=lang;
        if(!DontTalk) {
            if(Talker.istalking())    
                SuperGattCallback.newtalker(this);
              }
        }
   }
static int openglversion=0;
boolean glversion() {
    if(openglversion==0) {
        ActivityManager activityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        ConfigurationInfo configurationInfo = activityManager.getDeviceConfigurationInfo();
        openglversion=Natives.openglversion();
        try {
        {if(doLog) {Log.i(LOG_ID,"OpenGl "+Double.parseDouble(configurationInfo.getGlEsVersion()));};};
        if(( configurationInfo.reqGlEsVersion>>16)<openglversion) {
            help.help("This program requires OpenGL ES "+openglversion+".0 or higher. This device has OpenGL ES "+ Double.parseDouble(configurationInfo.getGlEsVersion())+" so can't be used.\n\n\n\n\n",this,l->finish());
            return false;
            }
           } catch(Throwable e){
               Log.stack(LOG_ID,"glversion",e);
               
               }
    //    if(configurationInfo.reqGlEsVersion >=0x30000) openglversion=3;
        }
    return true;
    }
//static int initscreenwidth;
//FragmentManager fragmentManager = getSupportFragmentManager();
//public static boolean wearable=false;
static MainActivity thisone=null;
static void alarmsExact(Context context) {
    if(TargetSDK>30) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager manager= (AlarmManager) context.getSystemService(ALARM_SERVICE);
                if(manager.canScheduleExactAlarms()){
                   {if(doLog) {Log.d(LOG_ID, "canScheduleExactAlarms");};};
                   }
                else {
                   {if(doLog) {Log.d(LOG_ID, "not canScheduleExactAlarms");};};
                   try {
                       Intent intent=new Intent();
                       intent.setAction(ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                       context.startActivity(intent);
                       } catch(Throwable th) {
                           Log.stack(LOG_ID,"ACTION_REQUEST_SCHEDULE_EXACT_ALARM",th);

                           }
                   }
        }
    }
    }
/*
void setDirection(Locale locale) {
    Resources resources =getResources();
    Configuration config = resources.getConfiguration();
       config.setLayoutDirection(locale);
    resources.updateConfiguration(config, resources.getDisplayMetrics());
}
private void supportLTR() {
    setDirection(Locale.US);
    }
private void supportRTL() {
    setDirection(new Locale("iw"));
    } */
    // Returns true if the currently applied theme is a light theme
private void reallightBars(boolean light) {
   Log.i(LOG_ID,"lightBars "+ light);
   if(Build.VERSION.SDK_INT >= 30) {
     var win=getWindow();
     var view= win.getDecorView();
     WindowInsetsControllerCompat windowInsetsController =WindowCompat.getInsetsController(win, view);
     windowInsetsController.setAppearanceLightStatusBars(light);
     windowInsetsController.setAppearanceLightNavigationBars(light);
     }
   }


private boolean waslight=true;
public void lightBars(boolean light) {
   waslight=light;
    reallightBars(light);
   }

public void themeLightBars() {
    lightBars(isLightTheme);
    }
private void waslightBars() {
    reallightBars(waslight);
    }

//s/android.view.WindowInsetsController.\([A-Z_]*\),/if((status\&android.view.WindowInsetsController.\1)!=0)  {message+=" "+"\1";};/g
//s/\([A-Z_]*\),/if((status\&android.view.WindowInsetsController.\1)!=0)  {message+=" "+"\1";};/g
    /*
void showSystemBarsAppearance() {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
        var win = getWindow();
        WindowInsetsController windowInsetsController = null;
        windowInsetsController = win.getInsetsController();
        final int status = windowInsetsController.getSystemBarsAppearance();
        String message = "getSystemBarsAppearance()="+String.format("%x",status);
//if((status&android.view.WindowInsetsController.APPEARANCE_OPAQUE_STATUS_BARS)!=0)  {message+=" "+"APPEARANCE_OPAQUE_STATUS_BARS";}; if((status&android.view.WindowInsetsController.APPEARANCE_OPAQUE_NAVIGATION_BARS)!=0)  {message+=" "+"APPEARANCE_OPAQUE_NAVIGATION_BARS";}; if((status&android.view.WindowInsetsController.APPEARANCE_LOW_PROFILE_BARS)!=0)  {message+=" "+"APPEARANCE_LOW_PROFILE_BARS";};
        if((status&android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS)!=0)  {message+=" "+"APPEARANCE_LIGHT_STATUS_BARS";};
        if((status&android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS)!=0)  {message+=" "+"APPEARANCE_LIGHT_NAVIGATION_BARS";};
        if ((status & android.view.WindowInsetsController.APPEARANCE_TRANSPARENT_CAPTION_BAR_BACKGROUND) != 0) {
            message += " " + "APPEARANCE_TRANSPARENT_CAPTION_BAR_BACKGROUND";
        }
        ;
        if ((status & android.view.WindowInsetsController.APPEARANCE_LIGHT_CAPTION_BARS) != 0) {
            message += " " + "APPEARANCE_LIGHT_CAPTION_BARS";
        }
        ;
        ;
        {if(doLog) {Log.i(LOG_ID, message);};};
    }
   } */
static public boolean  rtl;

private  boolean getIsLightTheme() {
        TypedValue typedValue = new TypedValue();
        boolean resolved = getTheme().resolveAttribute(R.attr.isAppLightTheme, typedValue, true);
        
        if (resolved) {
            // typedValue.data will be non-zero (true) or 0 (false)
            return typedValue.data != 0;
        }
        
        return false; 
      }
private boolean isLightTheme=false;
  private void updateRtl(Configuration config) {
        rtl = config.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;

       // Locale locale = getResources().getConfiguration().getLocales().get(0);
       // rtl = TextUtilsCompat.getLayoutDirectionFromLocale(locale) == View.LAYOUT_DIRECTION_RTL;
        Log.i(LOG_ID,"rtl="+rtl);
       }



private void setBackPress() {
    getOnBackPressedDispatcher().addCallback(
            this,
            new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    if (doLog) {
                        Log.d(LOG_ID, "handleOnBackPressed");
                    }

                    if (backinapp()) {
                        return;
                    }

                    if (isWearable) {
                        if (doLog) {
                            Log.d(LOG_ID, "moveTaskToBack");
                        }
                        moveTaskToBack(true);
                        return;
                    }

                    // Invoke the next callback or normal system Back behavior.
                    setEnabled(false);
                    try {
                        MainActivity.this
                                .getOnBackPressedDispatcher()
                                .onBackPressed();
                    } finally {
                        setEnabled(true);
                    }
                }
            });
        }

static public boolean canRotate=true;

private int lastOrientationRequest = Integer.MIN_VALUE;
private void requestOrientationOnce(int orientation) {
   if (lastOrientationRequest != orientation) {
        lastOrientationRequest = orientation;
        setRequestedOrientation(orientation);
    }
}
private boolean hasAndroid16LargeScreenRestriction() {
    return Build.VERSION.SDK_INT >= 36 && getApplicationInfo().targetSdkVersion >= 36;
    }

private static boolean getIsElongated(Configuration config) {
    int width  = config.screenWidthDp;
    int height = config.screenHeightDp;

    int shortSide = Math.min(width, height);
    int longSide  = Math.max(width, height);

    if (shortSide <= 0)
        return false;

    float aspectRatio = (float) longSide / shortSide;
    return aspectRatio >= 1.45f;
  }
private boolean isSystemAutoRotateEnabled() {
    /*
     * ACCELEROMETER_ROTATION is stored per Android user.  In a managed/work
     * profile that row can differ from the parent user's display setting,
     * while orientation of the physical display is still governed by the
     * parent/current display policy.  In that case do not veto Juggluco's
     * Auto-rotate option here: SCREEN_ORIENTATION_FULL_USER lets WindowManager
     * apply the real user rotation policy.
     */
    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        android.os.UserManager userManager=(android.os.UserManager)getSystemService(Context.USER_SERVICE);
        if(userManager!=null&&userManager.isManagedProfile())
            return true;
        }
    return Settings.System.getInt(getContentResolver(),Settings.System.ACCELEROMETER_ROTATION,1) != 0;
    }
private boolean observingAutoRotate = false;

private final ContentObserver autoRotateObserver =isWearable?null:new ContentObserver(Applic.getHandler()) {
    @Override
    public void onChange(boolean selfChange) {
        if (doLog) {
            Log.i(LOG_ID, "Auto-rotate changed: "
                    + isSystemAutoRotateEnabled());
        }

        applyScreenOrientation(getResources().getConfiguration());
    }
};

private static final boolean testPortrait=false;
/*
 * Large-screen graph orientation modes.
 *
 * graphLockedToFirstLandscape:
 *   Android 16+ elongated screen with rotation disabled. Android is allowed to
 *   find either landscape side and that first landscape side is then locked.
 *
 * graphUsesCurrentOrientationAsLandscape:
 *   Nearly-square large screen. The graph treats the current surface as an
 *   ordinary landscape-style canvas (menus left-to-right over the current
 *   width). Android remains free to rotate while auto-rotate is enabled and is
 *   locked in its current orientation while auto-rotate is disabled.
 */
public static volatile boolean graphLockedToFirstLandscape=false;
public static volatile boolean graphUsesCurrentOrientationAsLandscape=false;

private void setGraphOrientationModes(boolean locked,boolean currentAsLandscape) {
    final boolean geometryChanged=graphUsesCurrentOrientationAsLandscape!=currentAsLandscape;
    if(graphLockedToFirstLandscape==locked && !geometryChanged)
        return;
    graphLockedToFirstLandscape=locked;
    graphUsesCurrentOrientationAsLandscape=currentAsLandscape;
    if(curve!=null) {
        curve.syncNativeDisplayRotation();
        if(geometryChanged)
            curve.refreshNativeGeometry();
        else
            curve.requestRender();
        }
    }

private boolean menuForcesLandscape=false;

/*
 * Do not use requestOrientationOnce() while Menus owns the orientation.
 * A preceding FULL_USER request can still have a portrait configuration
 * queued even though lastOrientationRequest already says landscape.  In
 * that case the landscape request has to be reasserted.
 */
/*
private void forceMenuLandscape() {
    final int wanted=Natives.getScreenOrientation();
    lastOrientationRequest=wanted;
    setRequestedOrientation(wanted);
    } */

public void setMenuForcesLandscape(boolean force) {
    if(isWearable)
        return;
/*
    if(force) {
        menuForcesLandscape=true;
        forceMenuLandscape();
        return;
        }
    if(!menuForcesLandscape)
        return; */
    menuForcesLandscape=force;
    applyScreenOrientation(getResources().getConfiguration());
    }

/*
 * With RotateText enabled the portrait graph is the landscape graph rotated
 * so that its top is at the left and its bottom at the right.  Menus should
 * use that same landscape side.  In an existing landscape orientation keep
 * the side that is already on screen.
 */
@SuppressWarnings("deprecation")
private int getMenuLandscapeOrientation(Configuration config) {
    if(!menuForcesLandscape || !Natives.getRotateText())
        return Natives.getScreenOrientation();

    final int rotation=getWindowManager().getDefaultDisplay().getRotation();

    if(config.orientation==Configuration.ORIENTATION_PORTRAIT) {
        /*
         * Choose the landscape whose top is at the current portrait left and
         * bottom at the current portrait right.  ROTATION_90/270 also cover
         * devices whose natural orientation is landscape.
         */
        switch(rotation) {
            case Surface.ROTATION_0:
            case Surface.ROTATION_270:
                return ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
            case Surface.ROTATION_90:
            case Surface.ROTATION_180:
                return ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
            }
        }
    else if(config.orientation==Configuration.ORIENTATION_LANDSCAPE) {
        /* RotateText uses whichever landscape side is already on screen. */
        return ActivityInfo.SCREEN_ORIENTATION_LOCKED;
        }

    return Natives.getScreenOrientation();
    }

private boolean handlingConfigurationChange=false;

public boolean isHandlingConfigurationChange() {
    return handlingConfigurationChange;
    }
/* Portrait is a local display preference. Keep both the user's landscape
 * side and the automatic rotation options intact when the lock is removed. */
public boolean portraitMode() {
    return !isWearable&&getPreferences(MODE_PRIVATE).getBoolean("portrait",false);
    }

public boolean graphControls() {
    return !isWearable&&getPreferences(MODE_PRIVATE).getBoolean("graphControls",portraitMode());
    }

public void setGraphControls(boolean on) {
    getPreferences(MODE_PRIVATE).edit().putBoolean("graphControls",on).apply();
    if(curve!=null&&curve.controls!=null)
        curve.controls.refresh();
    }

public void setPortraitMode(boolean on) {
    getPreferences(MODE_PRIVATE).edit().putBoolean("portrait",on).apply();
    if(curve!=null&&curve.controls!=null)
        curve.controls.refresh();
    applyScreenOrientation(getResources().getConfiguration());
    }

public void applyScreenOrientation(Configuration config) {
if(!isWearable) {
    try {
    if(portraitMode()) {
        // Use the physical canvas, with horizontal time and upright text.
        setGraphOrientationModes(false,true);
        requestOrientationOnce(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        return;
        }

    /*
    if(menuForcesLandscape) {
        forceMenuLandscape();
        return;
        } */

    int wanted;
    final boolean dorotate=!menuForcesLandscape&&Natives.getRotate()&&isSystemAutoRotateEnabled();
    final boolean largeScreen=testPortrait||config.smallestScreenWidthDp >=600;
    final boolean isElongated=testPortrait||getIsElongated(config);
    final boolean android16LargeScreen=testPortrait||hasAndroid16LargeScreenRestriction();

    /*
     * Elongated Android-16 large screen with rotation disabled:
     * use SENSOR until either landscape side is reached, then lock exactly
     * that first landscape side.
     *
     * Nearly-square large screen:
     * the graph always treats the current Android surface as an ordinary
     * landscape-style canvas.  With auto-rotate enabled Android stays
     * FULL_USER.  With auto-rotate disabled the Activity is LOCKED in the
     * exact orientation it currently has (also at first startup), so both the
     * Android GUI and the graph remain in that orientation.
     */
    final boolean lockFirstLandscape=largeScreen && isElongated &&
            android16LargeScreen && !dorotate;
    final boolean lockNow=lockFirstLandscape &&
            config.orientation==Configuration.ORIENTATION_LANDSCAPE;
    final boolean nearlySquare=largeScreen && !isElongated;
    final boolean currentAsLandscape=nearlySquare;

    setGraphOrientationModes(lockNow,currentAsLandscape);

    if(lockFirstLandscape) {
        if(lockNow)
            wanted=ActivityInfo.SCREEN_ORIENTATION_LOCKED;
        else
            wanted=ActivityInfo.SCREEN_ORIENTATION_SENSOR;
        }
    else if(nearlySquare) {
        wanted=dorotate ? ActivityInfo.SCREEN_ORIENTATION_FULL_USER
                        : ActivityInfo.SCREEN_ORIENTATION_LOCKED;
        }
    else if(dorotate) {
        wanted=ActivityInfo.SCREEN_ORIENTATION_FULL_USER;
        }
    else {
        canRotate=Build.VERSION.SDK_INT < 36||!largeScreen;
        if(!largeScreen) {
            wanted=getMenuLandscapeOrientation(config);
            }
        else if(android16LargeScreen) {
            /* Normally covered by lockFirstLandscape above. */
            wanted=ActivityInfo.SCREEN_ORIENTATION_SENSOR;
            }
        else {
            wanted=getMenuLandscapeOrientation(config);
            }
        }

    requestOrientationOnce(wanted);
      }
     catch(       Throwable  error) {
          String mess=error!=null?error.getMessage():null;
          if(mess==null) {
             mess="error";
             }
              Log.stack(LOG_ID ,mess,error);
          }
    }
   }







    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if(android.os.Build.VERSION.SDK_INT >= 21) {
             Log.i(LOG_ID,"sdk 21 or larger") ;
            }
        else
            Log.i(LOG_ID,"smaller than sdk 21") ;

        if(isWearable) {
           Specific.splash(this);
         }
        super.onCreate(savedInstanceState);
        setBackPress();

        /*
         * Menus is a transient overlay. Its static state is useful while the
         * same task handles configuration changes, but it must not leak into
         * a newly created task after the old task was removed from Recents.
         */
        if(!isWearable && savedInstanceState==null)
            Menus.newTask();

       if(Applic.DynamicTheme)  {
             DynamicThemeUtils.setTheme(this);
             isLightTheme=getIsLightTheme();
             }

        updateRtl(getResources().getConfiguration());
        if(!isWearable) {
            if(Build.VERSION.SDK_INT >= 30)  {
        //        WindowCompat.enableEdgeToEdge(getWindow());
               EdgeToEdge.enable(this);
               }
           }
      thisone=this;
      if(Applic.stopprogram >0){
         Log.e(LOG_ID,"Stop program");
         if(Applic.stopprogram ==1)
            outofStorageSpace();
         else {
            makefilesfailed();
            }
         return;
         }
      DisplayMetrics metrics= this.getResources().getDisplayMetrics();
      screenheight= metrics.heightPixels;
      screenwidth= metrics.widthPixels;

      {if(doLog) {Log.i(LOG_ID,"onCreate start target="+ TargetSDK);};};
      if(TargetSDK>30) {
         if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmsExact(this);
            }
         }
      showSystemUI();
      if(!glversion())
         return;
      startall();
      Natives.onCreate();
     if(!isWearable&&Menus.on)
           Menus.show(this);

//        var gestureListener= new Layout.ScrollListener(); mGestureDetector = new GestureDetector(this, gestureListener);
       if(doLog) {Log.i(LOG_ID,"onCreate end");};
    }

//GestureDetector mGestureDetector;
void handleIntent(Intent intent) {
    if(intent==null)
        return;
    final Bundle extras = intent.getExtras();
    Log.i(LOG_ID,"handleIntent "+intent.toString()+" extras="+extras);
    if(extras!=null)  {
        if(extras.getBoolean(Notify.fromnotification, false)) {
            {if(doLog) {Log.i(LOG_ID,"fromnotification");};};
            Notify.stopalarm();
            return;
            }
        else   {
            {if(doLog) {Log.i(LOG_ID,"not fromnotification");};};
            if(extras.containsKey(setbluetoothon)) {
                Applic.setbluetooth(this,extras.getBoolean(setbluetoothon,false) );
                return;
              }
            var message=extras.getString("alarmMessage");
                if(message!=null) {
                var cancel=extras.getBoolean("Cancel",false);
                {if(doLog) {Log.i(LOG_ID,"alarmMessage "+message+" cancel="+cancel);};};
                showindialog(message,cancel);
                return;
                }
            }
        }
    var action= intent.getAction();
       if ((intent.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) == 0&&"android.nfc.action.TECH_DISCOVERED".intern()==action) {
           curve.waitnfc=true;
           {if(doLog) {Log.d(LOG_ID,"TECH_DISCOVERED");};};
           try {
               Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
               startnfc(tag);
               }
           catch(Throwable th) {
                Log.stack(LOG_ID,"handleIntent",th);
                }
       return;
       }
      if("androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE".intern() ==action)  {
        help.help(R.string.healthpermission,this);
        return;
        }
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
      if("android.intent.action.VIEW_PERMISSION_USAGE".intern()==action) {
          if (extras != null) {
              final String groupname;
              groupname = extras.getString(EXTRA_PERMISSION_GROUP_NAME);
              switch (groupname) {
                  case "android.permission-group.HEALTH" ->
                          help.help(R.string.healthpermission, this);
                  case "android.permission-group.NOTIFICATIONS" ->
                          help.help(R.string.notificationpermission, this);
                  case "android.permission-group.NEARBY_DEVICES" ->
                          help.help(R.string.nearbypermission, this);
                  case "android.permission-group.CAMERA" ->
                          help.help(R.string.camerapermission, this);
                  default -> {if(doLog) {Log.i(LOG_ID, "EXTRA_PERMISSION_GROUP_NAME=" + groupname);};}
              }
              ;
              }
           else {
               if(intent.hasCategory("android.intent.category.HEALTH_PERMISSIONS")) {
                          help.help(R.string.healthpermission, this);
                        }
                }
              }
            return;
          }

//       else hideSystem=true;
   }
static final String setbluetoothon="setbluetoothon";

    @Override
    protected void onNewIntent(Intent intent) {
        {if(doLog) {Log.d(LOG_ID,"onNewIntent");};};
        super.onNewIntent(intent);
    handleIntent(intent);
    }

public static boolean hasnfc=false;

private static boolean askNFC=true;

private static    final int nfcflags=NfcAdapter.FLAG_READER_NFC_V | NfcAdapter.FLAG_READER_NFC_A|NfcAdapter.FLAG_READER_NFC_B|NfcAdapter.FLAG_READER_NFC_F|NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK| NfcAdapter.FLAG_READER_NFC_BARCODE; //=415. Activation of sensor was only possible if app not at the foreground, so I add some flags
//private static    final int nfcflags=NfcAdapter.FLAG_READER_NFC_V | NfcAdapter.FLAG_READER_NFC_A|NfcAdapter.FLAG_READER_NFC_B|NfcAdapter.FLAG_READER_NFC_F| NfcAdapter.FLAG_READER_NFC_BARCODE; // Activation of sensor was only possible if app not at the foreground, so I add some flags
//private static    final int nfcflags=NfcAdapter.FLAG_READER_NFC_V |NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK; 
public void setnfc() {
try {
    if (mNfcAdapter == null) {
        mNfcAdapter = NfcAdapter.getDefaultAdapter(this);
    }

    if(mNfcAdapter == null) {
        if(!isWearable) {
         if(askNFC) {
            {if(doLog) {Log.i(LOG_ID, "No NFC adapter found!");};};
            Applic.argToaster(this, getResources().getString(R.string.error_nfc_device_not_supported), Toast.LENGTH_SHORT);
            askNFC=false;
            return;
            }
        }
    } else {
        if(!mNfcAdapter.isEnabled()) {
            if(!isWearable) {
            if(askNFC) {
                Applic.argToaster(this, getResources().getString(R.string.error_nfc_disabled), Toast.LENGTH_LONG);
                if(Natives.backuphostNr( )==0) {
                    try {
                       startActivity(new Intent(Settings.ACTION_NFC_SETTINGS));
                       }
                       catch(Throwable th) {
                           Log.stack(LOG_ID,"Settings.ACTION_NFC_SETTINGS",th);
                           }
                       }
                askNFC=false;
                   }
                  }

            return;
        } else {
    
//            mNfcAdapter.enableReaderMode(this, this,  NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS|NfcAdapter.FLAG_READER_NFC_V , null);

//    int nosound=NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS;
//    final int flags=NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS|NfcAdapter.FLAG_READER_NFC_V | NfcAdapter.FLAG_READER_NFC_A|NfcAdapter.FLAG_READER_NFC_B|NfcAdapter.FLAG_READER_NFC_F|NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK| NfcAdapter.FLAG_READER_NFC_BARCODE; //=415. Activation of sensor was only possible if app not at the foreground, so I add some flags
    final int flags=(Natives.nfcsound()?0:NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS)|nfcflags; //=415. Activation of sensor was only possible if app not at the foreground, so I add some flags
    Log.i(LOG_ID,"mNfcAdapter.enableReaderMode(this, this,"+ flags+", null)"); 
//    final int flags=NfcAdapter.FLAG_READER_NFC_V ;
        Bundle opts = new Bundle();
        opts.putInt(NfcAdapter.EXTRA_READER_PRESENCE_CHECK_DELAY, 250);
        mNfcAdapter.enableReaderMode(this, this, flags, opts); 
        hasnfc=true;
        }

    }
    } catch(Throwable error) {
    String mess=error!=null?error.getMessage():null;
    if(mess==null) {
        mess="error";
        }
    Log.e(LOG_ID,"setnfc "+mess);
        }
}

boolean active=false;
/*
static final class ShowMessage {
    public String mess;
    public boolean cancel;
    };*/
static Deque<String>  shownummessage=new ArrayDeque<>(); 
static  String showmessage=null;


static public int tryHealth=5;
private static int resumenr=isRelease?10:2;
static boolean tocalendarapp=false;
    @Override
    protected void onResume() {
    if(doLog) {Log.i(LOG_ID,"onResume");};;
    super.onResume();
    if(!isWearable && Build.VERSION.SDK_INT>=28) ActivityHealth.onResume(this);
    if(curve!=null) {
        if(!curve.waitnfc) {
            {if(doLog) {Log.d(LOG_ID,"onResume setnfc");};};
            setnfc();
            } 
        else
            {if(doLog) {Log.d(LOG_ID,"onResume no setnfc");};};
        }

     return;
    }

    @Override
    protected void onStart() {
      super.onStart();
      {if(doLog) {Log.i(LOG_ID,"onStart");};};
    if(Applic.stopprogram>0)
        return;
    if(!DiskSpace.check(this)) {
        Log.e(LOG_ID,"Stop program");
        Applic.stopprogram=1;
        outofStorageSpace();
        return;
        }
    if(!Applic.Nativesloaded)
        return;

if(!isWearable) {
    if(!observingAutoRotate) {
        getContentResolver().registerContentObserver(Settings.System.getUriFor(Settings.System.ACCELEROMETER_ROTATION), false, autoRotateObserver);
        observingAutoRotate = true;
        }
    applyScreenOrientation(getResources().getConfiguration());
    }
     selectionSystemUI();
    hidekeyboard(this);
    active=true;
    if(curve!=null) {
        Natives.setpaused(curve);
        curve.onResume();
        }
    if(openfile!=null) {
        openfile.showchoice(this,true);
        }
    if(Natives.gethidefloatinJuggluco())
        Floating.removeFloating();
    boolean showsdialog=false;
    for(var el:shownummessage) {
        showindialog(el,false);
         showsdialog=true;
        }
    shownummessage.clear();
    final var mess=showmessage;
    if(mess!=null) {
        showindialog(mess,true);
         showsdialog=true;
        }
     
     if(!showsdialog) {
         if(askedNotify>=0) {
             if(askedNotify==0)
                askNotify();
            else
                --askedNotify;
            }
        }
    if(!isWearable) {
       waslightBars();
       if(SiBionics==1)  {
            if(tocalendarapp) {
                final String name=Natives.getUsedSensorName();
                if(name!=null) {
                    ScanNfcV.calendar(this, 0, name);
                    tocalendarapp=false;
                    }
                }
            }
        if(!showsdialog) {
            if(tryHealth>0) {
                if(Natives.gethealthConnect()&& Build.VERSION.SDK_INT >= 28) {
                        --tryHealth;
                        HealthConnection.Companion.init(this);
                    } 
                else
                   tryHealth = 0;
                }
            }
        var am = (AccessibilityManager) getSystemService(ACCESSIBILITY_SERVICE);
        List list;
        if(am.isEnabled()&&am.isTouchExplorationEnabled()&&(list=am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_SPOKEN))!=null&&!list.isEmpty()) {
                if(!DontTalk) {
                    talkbackon(this);
                    }
                if(!isWearable&&!Menus.on)
                    Menus.show(this);
            }
        else {
            if(!DontTalk) {
                talkbackoff();
                }
            }
        }
     else {
            if(!showsdialog) {
                        if(tryHealth>0) {
                            Log.i(LOG_ID,"onStart tryHealth="+tryHealth);
                            if(tryHealth--==4) {
                                    if(android.os.Build.VERSION.SDK_INT >= 33)  {
                                            Above33.checkAndRestoreWatchFace(this);
                                            }
                                      tryHealth=0;
                                     }
                           }

                }
         }

 //Notify.testnot(); 
    }

long nexttime= 0L;




private static boolean isDexcomNfc(Tag tag) {
    var b = android.nfc.tech.NfcB.get(tag);
    if (b == null || android.nfc.tech.IsoDep.get(tag) == null)
        return false;

    return java.util.Arrays.equals(tag.getId(),
                new byte[]{0x31, 0x41, 0x59, 0x27})
        && java.util.Arrays.equals(b.getApplicationData(),
                new byte[]{0x50, 0x59, 0x2D, 0x00})
        && java.util.Arrays.equals(b.getProtocolInfo(),
                new byte[]{0x00, 0x21, (byte)0x81});
     }


synchronized void   startnfc(Tag tag) {
    
    long nu=System.currentTimeMillis();
    if(nu<nexttime)
        return;
    nexttime=nu+1000*5;

    runOnUiThread( ()-> {
        if (curve != null) {
            curve.searchaway();
            if(curve.numberview!=null) {
            if(curve.numberview.datepicker!=null) 
                curve.numberview.datepicker.setVisibility(GONE);
            if(curve.numberview.timepicker!=null) 
                curve.numberview.timepicker.setVisibility(GONE);
            }

        } }

        );
    var techs = tag.getTechList();

    if(techs!=null) {
        if(doLog) {
            String all="onTagDiscovered: ";
            for(var  t:techs) {
                all+=t;
                all+=" ";
                }
            Log.i(LOG_ID,all);
            }

        if(!isWearable) {
            if(hasTech(techs,"android.nfc.tech.IsoDep")) {
               if(doLog){
                   showbytes("NFC tag", tag.getId());
                   var b = android.nfc.tech.NfcB.get(tag);
                   if (b != null) {
                        var appData = b.getApplicationData();
                        var protocol = b.getProtocolInfo();

                        if (appData != null)
                            showbytes("NfcB applicationData", appData);
                        if (protocol != null)
                            showbytes("NfcB protocolInfo", protocol);

                        var iso = android.nfc.tech.IsoDep.get(tag);
                        if (iso != null) {
                            var high = iso.getHiLayerResponse();
                            if (high != null)
                                showbytes("NfcB higherLayerResponse", high);
                        }
                       }
                    }
                if(isDexcomNfc(tag)) {
                   ScanNfcV.failure(ScanNfcV.getvibrator(this) );
                   // Applic.argToasterWait(this,"The data matrix on the applicator of Dexcom G7/ONE+ sensors should be scanned with left menu->Photo");
RunOnUiThread(() ->
                   Confirm.message(this,R.string.dexcomG7NFCtitle,R.string.dexcomG7NFCmessage,()->{}));
                    return;
                    }

               tk.glucodata.NovoPen.Scan.onTag(this,tag);
               return;
               }
            }
        if(hasTech(techs, "android.nfc.tech.NfcV")) {
                runNfcV(tag);
                return;
                }
        }
    else  {
        if(doLog) 
            Log.i(LOG_ID,"onTagDiscovered: ");
        }

   if(!isWearable) {
        // Generic NDEF fallback (TagInfo-style readout)
        if (Thread.currentThread().equals(Looper.getMainLooper().getThread())) {
            new Thread(() -> Sib3Scan.readNdef(this,tag)).start();
        } else {
            Sib3Scan.readNdef(this,tag);
        }
      }
    }

static boolean hasTech(String[] techs, String want) {
    for (String t : techs) if (want.equals(t)) return true;
    return false;
     }
private void outofStorageSpace() {
    String message= "Not enough Storage Space!!";
    Applic.argToaster(this,message,Toast.LENGTH_SHORT);
    AlertDialog.Builder builder = new AlertDialog.Builder(this);
    builder.setNegativeButton(R.string.ok, (dialog, id) -> { // User cancelled the dialog
        finish();    
    keeprunning.stop();
    System.exit(7);
    }).setTitle("Juggluco has to exit").setMessage(message).show().setCanceledOnTouchOutside(false);
   
   }
private void makefilesfailed() {
File files=getFilesDir();
String filespath=files.getAbsolutePath();
    String message= "Can't create directory:\n"+filespath+(files.isFile()?"\nA regular file with that name exists":"\nNot enough storage space?");
    Applic.argToaster(this,message,Toast.LENGTH_SHORT);
    AlertDialog.Builder builder = new AlertDialog.Builder(this);
    Runnable end=()-> {
        finish();    
    keeprunning.stop();
    System.exit(8);
    };
    var dialog=builder.setNegativeButton(R.string.ok, (dial, id) -> {
    end.run();
        // User cancelled the dialog
    }).setTitle("Juggluco has to exit").setMessage(message).create();
   dialog.setCanceledOnTouchOutside(false);
   dialog.setOnShowListener(d->{
       Log.e(LOG_ID,"setOnShowListener");
    if(files.isDirectory()||files.mkdirs()) {
       Log.e(LOG_ID,filespath+" accessable");
       System.exit(8);
        }
           });
    dialog.show();
   
   }

void activateresult(boolean res) {
    String message= "Activation "+(res?"successfull":"failed");
    Applic.argToaster(this,message,Toast.LENGTH_SHORT);
    AlertDialog.Builder builder = new AlertDialog.Builder(this);
    builder.setNegativeButton(R.string.ok, (dialog, id) -> { // User cancelled the dialog
    requestRender();
    }).setTitle("  ").setMessage(message).show().setCanceledOnTouchOutside(false);
}

    @Override
    public  void onTagDiscovered(Tag tag) {
    startnfc(tag);
    }
    @Override
    protected void onPause() {
      if(doLog) {Log.i(LOG_ID,"onPause");};
        if(mNfcAdapter != null) {
           try {
               mNfcAdapter.disableReaderMode(this);
            }
           catch(Throwable error) {
                String mess=error!=null?error.getMessage():null;
                if(mess==null) {
                    mess="error";
                    }
                Log.e(LOG_ID,"mNfcAdapter.disableReaderMode "+mess);
                }
            finally  {
                mNfcAdapter=null;
                }
            }
        super.onPause();
    if(!isWearable && Build.VERSION.SDK_INT>=28) ActivityHealth.onPause();
        if(!Applic.Nativesloaded)
            return;
        Natives.wakeuploader();
        if(!isWearable) {
            wakelibreview(20);
            if(Natives.getlibrelinkused()) {
                final var     starttime= Natives.laststarttime();
                if(starttime!=0L) {
                    XInfuus.sendSensorActivateBroadcast(app, Natives.lastsensorname(), starttime);
                    }
                }
            }
        else {
            if(Natives.stopWifi()) {
                {if(doLog) {Log.i(LOG_ID,"stopWifi");};};
                UseWifi.stopusewifi();
                }
            }
    }
@Override
protected void onStop() {
    {if(doLog) {Log.i(LOG_ID,"onStop");};};
    super.onStop();
    active=false;
    if(!Applic.Nativesloaded)
        return;
    if(Natives.getfloatglucose( )&&Natives.gethidefloatinJuggluco())
        Floating.makefloat();
    Natives.setpaused(null);
    if(curve != null)
        curve.onPause();
    }
    @Override
    protected void onDestroy() {
       {if(doLog) {Log.i(LOG_ID,"onDestroy()");};};
       final var alert=shownglucosealert;
       if(alert!=null) {
            alert.dismiss();
            shownglucosealert=null;
            }
       thisone=null;
       super.onDestroy();
    }
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        {if(doLog) {Log.d(LOG_ID,"onWindowFocusChanged(hasFocus="+hasFocus+")");};};
//        if (hasFocus&&hideSystem) 
        if (hasFocus) {
        hideSystemUI();
        requestRender();
            }
    }

@UiThread
@SuppressWarnings("deprecation")
void setSystemUI(boolean val) {
    try {
    View decorView = getWindow().getDecorView();
final    int hideuiflags = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_FULLSCREEN;
    decorView.setSystemUiVisibility(val? 0 : hideuiflags);
    
    } catch(Throwable e) {
        Log.stack(LOG_ID,"setSystemUI",e);
        }

}
/*
void switchSystemUI() {
    View decorView = getWindow().getDecorView();
    setSystemUI(decorView.getSystemUiVisibility()!=0);
}*/

public boolean showui=false;
void selectionSystemUI() {
    setSystemUI(showui||Natives.getsystemUI());
    }
        // Enables regular immersive mode.
        // For "lean back" mode, remove SYSTEM_UI_FLAG_IMMERSIVE.
        // Or for "sticky immersive," replace it with SYSTEM_UI_FLAG_IMMERSIVE_STICKY
public   void  hideSystemUI() {
    {if(doLog) {Log.d(LOG_ID,"hideSystemUI");};};
    if(!(Natives.getsystemUI()||showui))
        setSystemUI(false) ;
    }
//    int: Bitwise-or of flags SYSTEM_UI_FLAG_LOW_PROFILE, SYSTEM_UI_FLAG_HIDE_NAVIGATION, SYSTEM_UI_FLAG_FULLSCREEN, SYSTEM_UI_FLAG_LAYOUT_STABLE, SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION, SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN, SYSTEM_UI_FLAG_IMMERSIVE, and SYSTEM_UI_FLAG_IMMERSIVE_STICKY.
    // Shows the system bars by removing all the flags
// except for the ones that make the content appear under the system bars.
public     void showSystemUI() {
    setSystemUI(true);
    }

/*private void openBluetoothSettings() {
        Intent intent = new Intent();
        intent.setAction("android.settings.BLUETOOTH_SETTINGS");
        startActivity(intent);
    }
    */
public static int screenwidth=0;
public static int screenheight=0;
public static void setsizes(Context context) {
    DisplayMetrics metrics= context.getResources().getDisplayMetrics();
    screenheight= metrics.heightPixels;
    screenwidth= metrics.widthPixels;
    }
public static int getscreenheight(Context context) {
    if(screenwidth==0) {
        setsizes(context);
        }
    return screenheight;
    }
public static int getscreenwidth(Context context) {
    if(screenwidth==0) {
        setsizes(context);

        }
    return screenwidth;
    }
//static public ViewGroup settings=null;
void removeconfig() {
    screenwidth=0;
    if(Applic.Nativesloaded) {
        if(app.needsnatives() ) {
            if(curve!=null) {
                while(doonback() )
                    ;
                curve.removeviews();            
                }
          }
      }
    }


@Override
public void onConfigurationChanged(Configuration newConfig) {
    super.onConfigurationChanged(newConfig);
    if(doLog) {Log.i(LOG_ID,"onConfigurationChanged height=" +newConfig.screenHeightDp+" width=" +newConfig.screenWidthDp + " sw="+newConfig.smallestScreenWidthDp);};
    if(!isWearable)
        handlingConfigurationChange=true;
    try {
        if(!isWearable) {
            applyScreenOrientation(newConfig);
            }
        removeconfig();
        setsizes(this);
        if(GlucoseCurve.height==0)
            GlucoseCurve.setgeo(screenwidth,screenheight);
        updateRtl(newConfig);
        if(!isWearable) {
                if(curve!=null)
                    curve.configurationChanged(this);
                }
        }
    finally {
    if(!isWearable)
                handlingConfigurationChange=false;
        }

    /* Recreate Menus only after all configuration-dependent geometry above
     * has been updated. Menus.show() may have been requested while
     * removeconfig() was unwinding Settings/Display. */
    if(!isWearable)
        Menus.configurationChanged(this,newConfig);
//        curve.requestOverlayLayout();

   }


public void requestRender() {
    if(curve!=null)
        curve.requestRender();
    }

private void netinitstep() {
    if(!started) {
        if (Build.VERSION.SDK_INT < 26||Build.VERSION.SDK_INT>30||hasNeedScan()) {
            useBluetooth(Natives.getusebluetooth()&&finepermission());
            }
        else
            useBluetooth(Natives.getusebluetooth());
        started=true;
        if(!isWearable) {
            if(Natives.gethealthConnect()) {
                 if(Build.VERSION.SDK_INT >= 28) {
                    HealthConnection.Companion.init(this);
                    }
                }
            }
        }
    }
private boolean gaverational=false;


boolean finepermission() {
    MainActivity act=this;
    {if(doLog) {Log.i(LOG_ID,"finepermission");};};
    if(Build.VERSION.SDK_INT >= 23) {
        var noperm=Applic.refreshBluetoothPermissions(act);
        if(noperm.length==0) {
              if((Build.VERSION.SDK_INT==29||Build.VERSION.SDK_INT==30)&&ContextCompat.checkSelfPermission(this, location_background_permission[0])!= PackageManager.PERMISSION_GRANTED) {
                    queuePermissionRequest(BACKGROUND_LOCATION_REQUEST_CODE, ()->
                            help.help(R.string.locationpermission,act,l-> {
                                requestPermissions(location_background_permission, BACKGROUND_LOCATION_REQUEST_CODE);
                                if(help.whelplayout!=null&&help.whelplayout.get()!=null) {
                                    removeContentView(help.whelplayout.get()); //setContentView makes view inaccessable
                                    help.whelplayout=null;
                                    }
                                }));
                    return false;
                    }
               else {
                   return systemlocation() ;
                   }
           }
        queuePermissionRequest(BLUETOOTH_PERMISSION_REQUEST_CODE, () -> {
                boolean giveRational=false;
                if(Build.VERSION.SDK_INT==29||Build.VERSION.SDK_INT==30)
                    giveRational=true;
                else {
                    for(var scanpermission:noperm) {
                        if(shouldShowRequestPermissionRationale(scanpermission)) {
                            giveRational=true;
                            }
                       }
                      }
                if(giveRational) {
                        gaverational=true;
                        help.help(Build.VERSION.SDK_INT>30?R.string.nearbypermission:R.string.locationpermission,act,l-> {
                                Log.i(LOG_ID,"request permission "+noperm);
                                requestPermissions(noperm, BLUETOOTH_PERMISSION_REQUEST_CODE);
                                if(help.whelplayout!=null&&help.whelplayout.get()!=null) {
                                    removeContentView(help.whelplayout.get()); //setContentView makes view inaccessable
                                    help.whelplayout=null;
                                    }
                                });
                        }
                    else   {
                        requestPermissions( noperm, BLUETOOTH_PERMISSION_REQUEST_CODE);
                        }
                    });


            return false;
        }
    else
        return true;
    }

static public final int SENSOR_PERMISSION_REQUEST_CODE=0x23457;
static final int FLASH_PERMISSION_REQUEST_CODE=0x11224;

static final int BLUETOOTH_PERMISSION_REQUEST_CODE=0x942365;
static final int BACKGROUND_LOCATION_REQUEST_CODE=0x942366;
private static final int NOTIFICATION_PERMISSION_REQUEST_CODE=0x8878;

static public final int REQ_SET_PUSHED_WATCH_FACE_ACTIVE = 1001;

private static final String[] location_background_permission=new String[]{Manifest.permission.ACCESS_BACKGROUND_LOCATION};
//private final int STORAGE_PERMISSION_REQUEST_CODE=0x445533;
private void hasLocationContinue() {
      if(Natives.getusebluetooth())  {
         if(Build.VERSION.SDK_INT <26||Build.VERSION.SDK_INT>30 ||hasNeedScan()) 
            useBluetooth(true);
         else
             SensorBluetooth.goscan();
         }
   }
@Override
public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    var granted=grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
    Log.i(LOG_ID,"onRequestPermissionsResult("+requestCode+",["+String.join(",",permissions)+"],"+Arrays.toString(grantResults)+") "+(granted?"":"not ")+"granted");
    try {
    switch (requestCode) {
         case REQ_SET_PUSHED_WATCH_FACE_ACTIVE:
                if(permissions.length==0&&grantResults.length==0) {
                        Log.i(LOG_ID,"set watchface request cancelled");
                        return;
                        }
                
                if(isWearable&&android.os.Build.VERSION.SDK_INT >= 33) {
                        Specific.WatchFaceActivation.onRequestPermissionsResult( this, granted);
                        };
                break;
         case NOTIFICATION_PERMISSION_REQUEST_CODE: {
             if(grantResults.length==0) {
                askedNotify=1;
                break;
                }
            if(granted) {
                if(doLog) {Log.i(LOG_ID,"Notification permission granted");};
                keeprunning.start(this);
                Log.i(LOG_ID,"onRequestPermissionsResult explicit");
                explicit(this);    
                }
            else {
                if(doLog) {Log.i(LOG_ID,"Notification permission NOT granted");};
                }

             };break;
        case BACKGROUND_LOCATION_REQUEST_CODE:
                if(systemlocation()) {
                   hasLocationContinue();
                   return;
                   }
               break;
        case BLUETOOTH_PERMISSION_REQUEST_CODE:
            {if(doLog) {Log.i(LOG_ID,"onRequestPermissionsResult(BLUETOOTH_PERMISSION_REQUEST_CODE) "+granted);};};
            // Permission callbacks are a deliberate refresh boundary. Re-read the
            // permission state once here; BLE operations use only the cached result.
            BleMirror.permissionsChanged();
            if(granted) {
              if((Build.VERSION.SDK_INT==29||Build.VERSION.SDK_INT==30)&&ContextCompat.checkSelfPermission(this, location_background_permission[0])!= PackageManager.PERMISSION_GRANTED) {
                        queuePermissionRequest(BACKGROUND_LOCATION_REQUEST_CODE, ()->requestPermissions(location_background_permission, BACKGROUND_LOCATION_REQUEST_CODE));
                    }
               else {
                    if(systemlocation())
                       hasLocationContinue();
                    }
            } else {
                {if(doLog) {Log.i(LOG_ID,"denied");};};
                //setbluetoothmain(false);
                Applic.argToaster(this,"No permission. Sensor via Bluetooth turned off", Toast.LENGTH_LONG);

                if(!gaverational) {
                    bluediag.returntoblue=false;
                    if(Build.VERSION.SDK_INT>30) {
                        help.basehelp(R.string.nearbypermission,
                            this, l -> {
                                useBluetooth(false);
                            });
                          }
                     else {
                        if(Build.VERSION.SDK_INT <26 ||hasNeedScan() )  {
                            help.basehelp(R.string.locationpermission,
                                    this, l -> {
                                        useBluetooth(false);
                                    });
                            }
                        else {
                                help.help(R.string.locationpermission, this);
                           }
                    }
                    }
                }
            if(bluediag.returntoblue) {
                bluediag.returntoblue=false;
                bluediag.start(this);
                }
            return;
    }
    }
    finally {
        permissionFinished(requestCode);
        }
}


static final String[] keys={"privkey.pem","fullchain.pem"};
public static final int PRIVATE_REQUEST=0x80;
public static final int CHAIN_REQUEST=0x81;
private static  final int REQUEST_NOTIFICATION=0x50;
static  final int REQUEST_BARCODE=0x10;
static  final int REQUEST_BARCODE_SIB2=0x11;
public static final int REQUEST_EXPORT=0x70;
//public static final int REQUEST_EXPORT=0x54e806d0;
public static final int REQUEST_RINGTONE=0x60;
public static final int REQUEST_LIB=0x200;
public static final int REQUEST_MASK=0xFFFFFF00;
public static final int IGNORE_BATTERY_OPTIMIZATION_SETTINGS=0x100;
static final int OVERLAY_PERMISSION_REQUEST_CODE=0x40;
public static final int REQUEST_SAVE_LOG=0x300;
public static final int REQUEST_SAVE_LOGCAT=0x301;
public static final int REQUEST_WEBPAGES=0x302;
public static final int REQUEST_WEBTREE=0x303;
//static final private int REQUEST_CHECK_SETTINGS=0x20;
//public static final int REQUEST_IGNORE_BATTERY_OPTIMIZATIONS=0x300;
Openfile openfile=null;

private void    savekey(FileInputStream input,String outkeystr) {
    File outkey=new File(getFilesDir(),outkeystr);
    byte[] buf=new byte[2*4096];
    int total=0;
    try(FileOutputStream out = new FileOutputStream(outkey)) {
        while(true) {
            int res=input.read(buf);
            if(res<=0) {
                 out.flush(); //TODO: remove
                 out.getFD().sync(); //TODO: remove

                return;
                }
            total+=res;
            out.write(buf,0,res);
            }
          }
    catch(Throwable th) {
        Log.stack(LOG_ID,"savekey "+outkeystr,th);
        }
    finally {
        try {
            input.close();
            {if(doLog) {Log.i(LOG_ID, "wrote " + total + " to " + outkeystr);};};
            if (total < 50) {
                outkey.delete();
            }
        } catch(Throwable th) {
                Log.stack(LOG_ID,"savekey finally "+outkeystr,th);
        }
        }
    }
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    Log.format("Main.onActivityResult requestCode%x resultCode=%d\n",requestCode,resultCode);
    switch(requestCode) {
        case OVERLAY_PERMISSION_REQUEST_CODE: {
            {if(doLog) {Log.i(LOG_ID, "OVERLAY_PERMISSION_REQUEST_CODE ");};};
            if(Floating.cannotoverlay()  ) {
                shoulduseadb(this);
                return ;
                }
            setfloatglucose(this, true);
            };break;
        case REQUEST_NOTIFICATION: {
            Log.i(LOG_ID,"Notification");    
            Natives.setaskedNotify(true);
            };break;
        case IGNORE_BATTERY_OPTIMIZATION_SETTINGS: {
        if(!isWearable) {
            Battery.batteryscreen(this,null);
            }
            } ; return;
        case REQUEST_LIB: {
            if (resultCode == Activity.RESULT_OK&&openfile!=null) 
                openfile.getlib(data,this);
        }; return;
       case PRIVATE_REQUEST:
        case CHAIN_REQUEST:
         if(!isWearable) {
            if (resultCode == Activity.RESULT_OK) {
               Uri uri; 
               if(data==null||(uri= data.getData()) == null) { 
                  //TODO error
                  return;
                  }
               try(var filedescr= getContentResolver().openFileDescriptor(uri, "r")){
                  var input=new FileInputStream(filedescr.getFileDescriptor());
                  savekey(input,keys[requestCode&~PRIVATE_REQUEST]);
                  }
                catch(Throwable th) {
                  Log.stack(LOG_ID,"openFileDescriptor",th);
                  }
               };
            }
         return;
      case REQUEST_BARCODE_SIB2: 
      case REQUEST_BARCODE: 
         if(SiBionics==1 &&!isWearable&&useZXing) {
           ZXing.zXingResult(resultCode, data,this,requestCode);
           return;
           };break;
    case REQUEST_WEBPAGES:
    case REQUEST_WEBTREE: {
            WebPageUpload.onActivityResult(this,requestCode,resultCode,data);
            return;
        }
    case REQUEST_SAVE_LOGCAT: 
    case REQUEST_SAVE_LOG: {
            if(resultCode == Activity.RESULT_OK) {
               Uri uri; 
               if(data==null||(uri= data.getData()) == null) { 
                  Log.i(LOG_ID,"onActivityResult data=null");
                  //TODO error
                  return;
                  }
               int fd=-1;
               try(ParcelFileDescriptor  filedescr= getContentResolver().openFileDescriptor(uri, "w")){
                    if (filedescr != null)
                         fd = filedescr.detachFd();
                    } catch(Throwable e) {
                        Log.stack(LOG_ID, e);
                        return;
                    }
               if(requestCode==REQUEST_SAVE_LOG)
                   Natives.saveLog(fd);
                else
                   Natives.saveLogcat(fd);
               }
           else  {
            Log.i(LOG_ID,"savelog: resultCode="+resultCode);
              }
        };break;

    };
    if(!isWearable) {
        if ((requestCode & (REQUEST_MASK | REQUEST_EXPORT)) == REQUEST_EXPORT) {
            try {
                if (resultCode == Activity.RESULT_OK) {
                    int type = requestCode & 0xF;
                    Uri uri;
                    if (data == null || (uri = data.getData()) == null) {
                        curve.dialogs.exportlabel.setText(R.string.nodata);
                        return;
                    }
                    int fd = -1;
                    try(ParcelFileDescriptor parcelFileDescriptor = getContentResolver().openFileDescriptor(uri, "w")) {
                        if (parcelFileDescriptor != null)
                            fd = parcelFileDescriptor.detachFd();
                        else {
                            curve.dialogs.exportlabel.setText("Can't save: parcelFileDescriptor == null");
                            return;
                        }

                    } catch (IOException e) {

                        Log.stack(LOG_ID, e);
                        curve.dialogs.exportlabel.setText(R.string.failedbyexception);
                        return;
                    }
                    if (Natives.exportdata(type, fd,Dialogs.showdays)) {
                        curve.dialogs.exportlabel.setText(R.string.saved);
                    } else {
                        curve.dialogs.exportlabel.setText(R.string.savefailed);
                    }
                } else {

                    curve.dialogs.exportlabel.setText(R.string.notsaved);
                }

            } catch (Throwable th) {
                Log.stack(LOG_ID, "onActivityResult", th);
            }
            hidekeyboard(this);
            return;
        }
    }
        if ((requestCode & (REQUEST_MASK|REQUEST_RINGTONE)) == REQUEST_RINGTONE) {
            if (resultCode == Activity.RESULT_OK) {
                try {
                    Uri uri = data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
                    if(uri==null) {
                            {if(doLog) {Log.i(LOG_ID,"getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)==null");};};
                        }
                    else {
                        String uristr = uri.toString();
                        if (uristr != null) {
                            int kind = requestCode & 0xF;
                            tk.glucodata.RingTones.setring(kind, uristr);
                        }
                        }
                } catch(Throwable e) {
                        Log.stack(LOG_ID,e);
                }
               }
            }
    }

@Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
    {if(doLog) {Log.v(LOG_ID,"OnKeyDown");};};
  if(isWearable) {
    if(!backinapp()) moveTaskToBack(true);
    return true;
    }    
    else {
        if(keyCode== KeyEvent.KEYCODE_CAMERA) {
            {if(doLog) {Log.i(LOG_ID,"keyCode== KeyEvent.KEYCODE_CAMERA)");};};

            final int camkey=Natives.camerakey();
            switch(camkey) {
                case 0: Natives.setcamerakey(2);break;
                case 1: {
                    curve.render.badscan=8;
                    curve.requestRender();
                       {if(doLog) {Log.v(LOG_ID, "Camara");};};
                     }; return true;
                default:break;
            }
             }
        }
        return super.onKeyDown(keyCode, event);

    }
    
@Override
    public boolean onKeyLongPress(int keyCode, KeyEvent event) {
        {if(doLog) {Log.v(LOG_ID,"OnLongKeyPress");};};
    if(keyCode== KeyEvent.KEYCODE_CAMERA) {
        final int camkey=Natives.camerakey();
        switch(camkey) {
            case 0: Natives.setcamerakey(2);break;
            case 1: {
                curve.render.badscan=8;
                curve.requestRender();
                {if(doLog) {Log.v(LOG_ID, "Camara");};};
            }; return true;
            default:break;
        }
    }
    return super.onKeyLongPress(keyCode,event);
        }

public NumberView getnumberview() {
    return curve.numberview;
    }

final static private Deque<Runnable> backrun = new ArrayDeque<>();
static public int onbacknr() {
        return backrun.size();
        }
static public void setonback(Runnable run) {
    {if(doLog) {Log.i(LOG_ID,"setonback");};};
    backrun.addFirst(run);
    }
static public boolean doonback() {
    {if(doLog) {Log.i(LOG_ID,"doonback");};};
    if(!backrun.isEmpty()) {
        Runnable wasback=backrun.removeFirst();
        wasback.run();
        return true;
        }
    return false;
    }
static public void poponback() {
    if(!backrun.isEmpty()) 
        backrun.removeFirst();
    }
static public void clearonback() {
    backrun.clear();
    }
boolean backinapp()  {
    {if(doLog) {Log.d(LOG_ID,"backinapp");};};
    if(curve!=null&&(curve.render.stepresult & STEPBACK) == STEPBACK) {
         {if(doLog) {Log.d(LOG_ID,"backinapp natives");};};
         Natives.pressedback();
         curve.render.stepresult = 0;
         curve.render.badscan=0;
         hideSystemUI();
         if(!isWearable&&Menus.on)
            Menus.show(this);
         else
            curve.requestRender(); 
         return true;
        } 
     else {
       {if(doLog) {Log.d(LOG_ID,"backinapp doonback");};};
        return doonback();
        }
       }
/*
    @Override
    public    void onBackPressed()   {
        {if(doLog) {Log.d(LOG_ID, "onBackPressed");};};
        if(!backinapp())  {
            {if(doLog) {Log.d(LOG_ID, "moveTaskToBack");};};
    //        moveTaskToBack(true);
            super.onBackPressed();
            }
    }
    */
void tonotaccesssettings() {
    {if(doLog) {Log.i(LOG_ID,"tonotaccesssettings()");};};
    try {
        Intent intent = new Intent(ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
        startActivityForResult(intent, REQUEST_NOTIFICATION);
        }
    catch(Throwable th) {
        Log.stack(LOG_ID,"ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)",th);

        }
}
    public void asknotificationAccess() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        try {
             var context = this;
          NotificationManager n = (NotificationManager) context.getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
          if(n != null && !n.isNotificationPolicyAccessGranted()) {
            if(isWearable)
                tonotaccesssettings();
            else {
                {if(doLog) {Log.i(LOG_ID,"disturbe");};};
                help.basehelp(R.string.disturbhelp, this, l ->  tonotaccesssettings());
                }
            return;
            }
        else {
            {if(doLog) {Log.i(LOG_ID,"don't ask disturbe");};};
            Natives.setaskedNotify(true);
            }
        } catch (Throwable th) {
        Log.stack("ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS", th);
        }
        }
    }
AlertDialog shownglucosealert=null;
void  cancelglucosedialog() {
    showmessage=null;
    if(shownglucosealert!=null) {
        shownglucosealert.dismiss();
        shownglucosealert=null;
        }
    }
void replaceDialogMessage(String message) {
    if(shownglucosealert!=null) {
        showmessage=null;
        shownglucosealert.setMessage(message);
        }
    }

void showindialog(String message,boolean cancel) {
    {if(doLog) {Log.i(LOG_ID,"showindialog "+message);};};
    var cont=this;
    if(cancel) {
        cancelglucosedialog();
        }
    final AlertDialog.Builder builder = new AlertDialog.Builder(cont);
    final var dialog=builder.setNegativeButton(R.string.cancel, (dia, id) -> {
        if(cancel) {
            shownglucosealert=null;
            }
        Notify.stopalarmnotsend(false);
        if(!isWearable) {
            Applic.app.numdata.stopalarm();
            }
        }).setTitle("  ").setMessage(message).create();;

       dialog.setCanceledOnTouchOutside(false);
        dialog.setOnShowListener(a ->  {
            final var colres= android.R.color.holo_orange_light; //Very infrequently button not shown. Maybe this helps.
            final var col=
               (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)?getResources().getColor(colres, getTheme()):
                    getResources().getColor(colres);
             var negbut=dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            negbut.setTextColor(col);
            if(!isWearable) {
                TextView textView = (TextView) dialog.findViewById(android.R.id.message);
                if(textView!=null)
                    textView.setTextSize(Applic.mediumfontsize*.62f);
                    }    
//                negbut.setTextSize(Applic.mediumfontsize);
                }
            );

    dialog.show();

    if(cancel) shownglucosealert=dialog;
    }

call fineres=null;
public void setfineres(call proc) {
    fineres=proc;
    }

private static int getLocationMode(Context context) {
       return Settings.Secure.getInt(context.getContentResolver(), Settings.Secure.LOCATION_MODE, Settings.Secure.LOCATION_MODE_OFF);
   }
public static boolean isLocationEnabled(Context context) {
       return getLocationMode(context) != Settings.Secure.LOCATION_MODE_OFF;
   }

boolean systemlocation() {
    if(Build.VERSION.SDK_INT > 30||Build.VERSION.SDK_INT < 23||!(hasNeedScan()||Build.VERSION.SDK_INT<26))  {
        return true;
    }
    {if(doLog) {Log.i(LOG_ID,"systemlocation()");};};
   try {
       if(!isLocationEnabled(this)) {
            {if(doLog) {Log.i(LOG_ID,"Location not Enabled");};};
            RunOnUiThread(()-> needsLocation());
            return false;
         }
      else
         {if(doLog) {Log.i(LOG_ID,"Location Enabled");};};
      }catch (Throwable th) {
         Log.stack(LOG_ID,"Settings.Secure.LOCATION_MODE",th);
         return false;
         }
    return true;
    }

    /*
private boolean systemlocation() {
    if(Build.VERSION.SDK_INT > 30||Build.VERSION.SDK_INT < 23||!(hasSibionics()||Build.VERSION.SDK_INT<26))  {
        return true;
    }

    {if(doLog) {Log.i(LOG_ID,"systemlocation()");};};
try {
    LocationManager locationManager =
            (LocationManager) getSystemService(Context.LOCATION_SERVICE);
    final boolean locationEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)||locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

    if (!locationEnabled) {
        {if(doLog) {Log.i(LOG_ID, "Location not enabled");};};
        // Build an alert dialog here that requests that the user enable
        // the location services, then when the user clicks the "OK" button,
        enableLocationSettings();
    } else
        {if(doLog) {Log.i(LOG_ID, "Location enabled");};};
}
catch (Throwable th) {
    Log.stack(LOG_ID,"LocationManager.isProviderEnabled",th);
    }
    return true;
}
*/
private static void needsLocation() {
     MainActivity main=thisone;
    if(main!=null) {
        AlertDialog.Builder builder = new AlertDialog.Builder(main);
        builder.setTitle("Location").
         setMessage("System Location needs to be turned on to find Bluetooth devices").
           setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            enableLocationSettings();
            }
   }).setOnCancelListener(l->enableLocationSettings()).show().setCanceledOnTouchOutside(false);
         }
     else {
      Applic.Toaster("Turn on Location in System settings"); 
       }
   }

private static void enableLocationSettings() {
      MainActivity main=thisone;
      if(thisone!=null) {
            {if(doLog) {Log.i(LOG_ID,"ACTION_LOCATION_SOURCE_SETTINGS");};};
             Intent settingsIntent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
             main.startActivity(settingsIntent);
             }
    }
/* Doesn't work on a lot of phones and watches
private boolean systemlocation() { 
     if(Build.VERSION.SDK_INT > 30||Build.VERSION.SDK_INT < 23||!(hasSibionics()||Build.VERSION.SDK_INT<26))  {
         return true;
         }
   {if(doLog) {Log.i(LOG_ID,"systemlocation()");};};
   try {
   LocationRequest locr= new Builder(PRIORITY_HIGH_ACCURACY,10000).build(); //How else to ask for android location settings
   LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locr);
    builder.setNeedBle(true).setAlwaysShow(true);
    Task<LocationSettingsResponse> task = LocationServices.getSettingsClient(this).checkLocationSettings(builder.build());
     task.addOnCompleteListener(new OnCompleteListener<LocationSettingsResponse>() {
     @Override
     public void onComplete(Task<LocationSettingsResponse> task) {
         try {
             LocationSettingsResponse response = task.getResult(ApiException.class);
             {if(doLog) {Log.i(LOG_ID,"settings are satisfied");};};
             // All location settings are satisfied. The client can initialize location
             // requests here.
         } catch (ApiException exception) {
     {if(doLog) {Log.i(LOG_ID,"exception "+exception.toString());};};
             switch (exception.getStatusCode()) {
                 case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                     // Location settings are not satisfied. But could be fixed by showing the
                     // user a dialog.
                     try {
                         // Cast to a resolvable exception.
                         ResolvableApiException resolvable = (ResolvableApiException) exception;
                         // Show the dialog by calling startResolutionForResult(),
                         // and check the result in onActivityResult().

                         resolvable.startResolutionForResult( MainActivity.this, REQUEST_CHECK_SETTINGS);
             {if(doLog) {Log.i(LOG_ID,"startResolutionForResult");};};
                         return;
                     } catch (IntentSender.SendIntentException e) {
                         // Ignore the error.
                     } catch (ClassCastException e) {
                         // Ignore, should be an impossible error.
                     }
                     break;
                 case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                     // Location settings are not satisfied. However, we have no way to fix the
                     // settings so we won't show the dialog.
                     Applic.Toaster("No location, don't know how to fix it");
                     break;
              }
         }
          hasLocationContinue();
     }
 });
 return false;
 }
 catch (Throwable th) {
   Log.stack(LOG_ID,"LocationSettingsRequest",th);
   return true;
      }

      }
*/

/*
   LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder();
   SettingsClient client = LocationServices.getSettingsClient(this);
   Task<LocationSettingsResponse> task = client.checkLocationSettings(builder.build());
   task.addOnSuccessListener(this, new OnSuccessListener<LocationSettingsResponse>() {
       @Override
       public void onSuccess(LocationSettingsResponse locationSettingsResponse) {
       }
   });
task.addOnFailureListener(this, new OnFailureListener() {
    @Override
    public void onFailure(@NonNull Exception e) {
        if (e instanceof ResolvableApiException) {
            try {
                // Show the dialog by calling startResolutionForResult(),
                // and check the result in onActivityResult().
                ResolvableApiException resolvable = (ResolvableApiException) e;
                resolvable.startResolutionForResult(MainActivity.this, REQUEST_CHECK_SETTINGS);
            } catch (IntentSender.SendIntentException sendEx) {
            }
        }
    } });
*/

public void useBluetooth(boolean val) {
    Applic.app.initbluetooth(val,this,true);
    if(fineres!=null)
        fineres.call();
    }

public  void setbluetoothmain(boolean on) {
    {if(doLog) {Log.i(LOG_ID,"setbluetoothmain "+on);};};
    if(on) {
         Natives.setusebluetooth(on);
         if(Build.VERSION.SDK_INT < 26||Build.VERSION.SDK_INT>30||hasNeedScan()) {
            if(!finepermission()) {
                return;
                }
            }
        }
    Applic.setbluetooth(this, on) ;
    if(fineres!=null)
        fineres.call();
    }
/*
class ScrollListener extends GestureDetector.SimpleOnGestureListener {
@Override
   public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
      {if(doLog) {Log.i(LOG_ID,"onScroll dX="+distanceX+" dY="+distanceY);};};
      return false;
      }
@Override
      public boolean onFling (MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
      {if(doLog) {Log.i(LOG_ID,"onFling volX="+velocityX+"volY="+velocityY);};};
      return false;
      }
};
private    GestureDetector mGestureDetector;

@Override
    public boolean onTouchEvent(MotionEvent event){
    mGestureDetector.onTouchEvent(event);
        return super.onTouchEvent(event);
    }     */

boolean sensorsVisible=false;
UnpairOverlayHost unpairer=null;
Runnable doswitch=null;



private void runNfcV(Tag tag) {
    if (Thread.currentThread().equals(Looper.getMainLooper().getThread())) {
        new Thread(() -> ScanNfcV.scan(curve, tag)).start();
    } else {
        ScanNfcV.scan(curve, tag);
    }
}


int mirrorlistcolor=-1;

private static final Set<TextView> selectableViews =
        Collections.newSetFromMap(new WeakHashMap<>());
private static final Set<RecyclerView> selectableRecyclerViews =
        Collections.newSetFromMap(new WeakHashMap<>());

/*
 * setTextIsSelectable(true) is the only Android-supported way to obtain the
 * normal selection handles and framework Copy action on a TextView.  Do this
 * once for each TextView.  For controls that were already clickable, keep a
 * short tap reliable by translating ACTION_UP into performClick(); long press
 * remains entirely with TextView's native selection implementation.
 */
private static void keepNormalClick(TextView text) {
    final int touchSlop =
            ViewConfiguration.get(text.getContext()).getScaledTouchSlop();
    final int longPressTimeout = ViewConfiguration.getLongPressTimeout();

    text.setOnTouchListener(new View.OnTouchListener() {
        float downX, downY;
        boolean moved;

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getX();
                    downY = event.getY();
                    moved = false;
                    return false;

                case MotionEvent.ACTION_MOVE: {
                    float dx = event.getX() - downX;
                    float dy = event.getY() - downY;
                    if (dx * dx + dy * dy > (float) touchSlop * touchSlop)
                        moved = true;
                    return false;
                }

                case MotionEvent.ACTION_UP:
                    if (!moved &&
                        event.getEventTime() - event.getDownTime() < longPressTimeout) {
                        v.cancelLongPress();
                        v.setPressed(false);
                        if(v.isEnabled())
                            v.post(v::performClick);
                        return true;
                    }
                    return false;

                case MotionEvent.ACTION_CANCEL:
                    moved = true;
                    return false;
            }
            return false;
        }
    });
}

private static void makeTextSelectable(View view) {
    if (view instanceof TextView && !(view instanceof EditText)) {
        TextView text = (TextView) view;

        if (selectableViews.add(text)) {
            /* Read before setTextIsSelectable(), because that method itself
             * makes a TextView clickable. */
            boolean wasClickable = text.isClickable();

            text.setTextIsSelectable(true);

            if (wasClickable)
                keepNormalClick(text);
        }
        return;
    }

    if (view instanceof RecyclerView) {
        RecyclerView recycler = (RecyclerView) view;
        if (selectableRecyclerViews.add(recycler)) {
            recycler.addOnChildAttachStateChangeListener(
                    new RecyclerView.OnChildAttachStateChangeListener() {
                @Override
                public void onChildViewAttachedToWindow(View child) {
                    if(Applic.DynamicTheme)
                        DynamicThemeUtils.applyTheme(child);
                    makeTextSelectable(child);
                }

                @Override
                public void onChildViewDetachedFromWindow(View child) {
                }
            });
        }
    }

    if (view instanceof ViewGroup) {
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); ++i)
            makeTextSelectable(group.getChildAt(i));
    }
}

public static void addMyContentView(Activity context,View view, ViewGroup.LayoutParams params) {
    context.addContentView(view,params);
    if(Applic.DynamicTheme)
            DynamicThemeUtils.applyTheme(view);
    makeTextSelectable(view);
    }

public void addMyContentView(View view, ViewGroup.LayoutParams params) {
    addMyContentView(this, view,  params);
    }

public boolean canForceMenuLandscape(Configuration config) {
    if(portraitMode()||config.orientation==Configuration.ORIENTATION_PORTRAIT||Natives.getRotate())
        return false;
    final boolean largeScreen=testPortrait || config.smallestScreenWidthDp >= 600;
    final boolean android16LargeScreen=testPortrait || hasAndroid16LargeScreenRestriction();
    return !(largeScreen && android16LargeScreen);
    }


public  Point getWindowSize() {
    final MainActivity act=this;
    Point size;
    if (Build.VERSION.SDK_INT >= 30) {
        Rect bounds = act.getWindowManager().getCurrentWindowMetrics().getBounds();
        size=new Point(bounds.width(), bounds.height());
        }
    else {
            size = new Point();
            act.getWindowManager().getDefaultDisplay().getRealSize(size);
            }
    GlucoseCurve.setgeo(size.x,size.y);
    return size;
   }

}


