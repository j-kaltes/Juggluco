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

import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
import static android.graphics.Color.BLACK;
import static android.graphics.Color.RED;
import static android.graphics.Color.WHITE;
import static android.net.NetworkCapabilities.TRANSPORT_BLUETOOTH;
import static android.net.NetworkCapabilities.TRANSPORT_WIFI;
import static android.net.NetworkCapabilities.TRANSPORT_WIFI_AWARE;
import static android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS;
//import java.text.DateFormat;
import static java.lang.String.format;
import static java.util.Locale.US;
import static tk.glucodata.GlucoseCurve.STEPBACK;
import static tk.glucodata.GlucoseCurve.smallfontsize;
import static tk.glucodata.Log.doLog;
import static tk.glucodata.MessageSender.initwearos;
import static tk.glucodata.Natives.hasData;
import static tk.glucodata.util.getlocale;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.Keep;
import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import tk.glucodata.nums.AllData;
import tk.glucodata.nums.numio;
import tk.glucodata.settings.Broadcasts;
//import static tk.glucodata.MessageSender.messagesender;

public class Applic extends Application {
static  boolean supportsRtl;

public static void ifRTLseekbar(SeekBar seekbar) {
    if(MainActivity.rtl&&!supportsRtl)
        seekbar.setScaleX(-1f);
    }
static final boolean TEST=doLog;
static final boolean ALLGALAXY=true;
static final boolean hasNewSibionics=true;
public static final  boolean scrollbar=true;
public static final  boolean horiScrollbar=true;
//static final float mgdLmult= doLog?18.0182f:18.0f;
//static final float mgdLmult= BuildConfig.DEBUG?18.0182f:18.0f;
static final float mgdLmult=18.0f;
//public static tk.glucodata.MessageSender messagesender=null;
   static boolean Nativesloaded=false;
public static boolean hour24=true;
static public final int TargetSDK=BuildConfig.targetSDK;
static public final boolean isWearable= BuildConfig.isWear==1;
static public final boolean DynamicTheme=!isWearable;
//static final boolean DontTalk=isWearable;
static public final boolean DontTalk=false;
static public final boolean useZXing= BuildConfig.noZXing==0;
//static public final boolean includeLib= isWearable;
static public final boolean includeLib= true;
static public final boolean isRelease= BuildConfig.isRelease==1;
//static public final boolean isRelease= !BuildConfig.DEBUG;

static final String JUGGLUCOIDENT=isWearable?"juggluco":"jugglucowatch";
public static final Locale usedlocale=US;
static boolean setremoveviews=false;
//final public static boolean usemeal=Natives.usemeal();
// boolean usebluetooth=true;
final private static String LOG_ID="Applic";
//ArrayList<String> labels = null;
public  ArrayList<String> getlabels() {
        return  Natives.getLabels();
    }
public tk.glucodata.nums.AllData numdata=null;
public GlucoseCurve curve=null;
    public static int unit=0;
public void redraw() {
    var tmpcurve=curve;
    if(tmpcurve!=null)
        tmpcurve.requestRender();
    }

static private Handler mHandler;
private static  long uiThreadId;
public static Handler getHandler() {
    return mHandler;
    }
static public MainActivity getActivity() {
   return MainActivity.thisone;
    }
static public Context getContext() {
      Context cont=getActivity();
      if(cont!=null)
        return cont;
      return app;
      }
static public void Toaster(String mess) {
    RunOnUiThread(()-> Applic.argToaster(app,mess, Toast.LENGTH_SHORT)) ;
    }
    static public void Toaster(int res) {
        RunOnUiThread(()-> { Applic.argToaster(app,res, Toast.LENGTH_SHORT);}) ;
    }

static public void Toast(String mess,int duraction) {
    RunOnUiThread(()-> { Applic.argToaster(app,mess, duraction);}) ;
    }
static public    void argToaster(Context context,int res,int duration) {
     argToaster(context,context.getString(res), duration);
}
static public    void argToaster(Context context,String message,int duration) {
   // Toast.makeText(context,message, duration).show();

    FullToasts.argToaster(context, message, duration);
    if(!DontTalk) {
        if(initproccalled&&Natives.speakmessages()) 
            speak(message);
        }
    }




public static void argToasterWait(Context context, String message) {
    FullToasts.argToasterWait(context, message);
    if(!DontTalk) {
        if(initproccalled&&Natives.speakmessages()) 
            speak(message);
        }
    }






static public void RunOnUiThread(Runnable action) {
    if (Thread.currentThread().getId() != uiThreadId) {
        mHandler.post(action);
      } else {
        action.run();
        }
    }
static public void postDelayed(Runnable action,long mmsecs) {
    Applic.getHandler().postDelayed( action ,mmsecs);
    }
    /*
static  public void RunOnUiThread(Runnable action) {
   app.RunOnUiThreader(action);
    } */
public static  Applic app;
private final IntentFilter mintimefilter ;
@MainThread
public Applic() {
    super();
    app=this;
    android.util.Log.i(LOG_ID,"start tk.glucodata");
    mintimefilter = new IntentFilter();
    mintimefilter.addAction(Intent.ACTION_TIME_TICK);
    mHandler = new Handler(Looper.getMainLooper());
    uiThreadId=Thread.currentThread().getId();
    if(!isWearable) {
        numdata=new AllData();
        }
    }
void setnotify(boolean on) {
    Notify.alertwatch=on;
    {if(doLog) {Log.i(LOG_ID,"setnotify="+on);};};
    }
public void setunit(int unit)  {
     if(Applic.unit!=unit)
        SuperGattCallback.previousglucosevalue=0.0f;
    Natives.setunit(unit);
    Applic.unit=unit;
    Notify.mkunitstr(app,unit);
    // Kerfstok and the Libre3/Kerfstok superset share the GLUNITS protocol.
    // This also updates a direct-Libre3 watch when no phone glucose packets are
    // currently being sent (those packets normally carry the unit themselves).
    if(!isWearable && numdata!=null && Natives.gethasgarmin())
        numdata.sendunits(unit);
    }
public void sendlabels() {
    if(!isWearable) {
        if(Natives.gethasgarmin())
            numdata.sendlabels();
        }
    }
void setcurve(GlucoseCurve curve) {
    this.curve=curve;
    if(setremoveviews)
        curve.removeviews();
    }
//void savestate() { if(blue!=null) blue.savestate(); }
public static String curlang=null;

private static boolean hasSystemtimeformat=true;
public static boolean systemtimeformat() {
//    return DateFormat.is24HourFormat(app)==hour24;
    return hasSystemtimeformat;
    }
//private static boolean was24=true;

private static void setlanguage() {
        var lang=getlocale().getLanguage();
        {if(doLog) {Log.i(LOG_ID,"Applic.setlangauge="+lang+" cur="+curlang);};};
        if(!lang.equals(curlang)) {
            curlang=lang;
            if(!DontTalk) {
                if(Talker.istalking())    
                        SuperGattCallback.newtalker(null);
                }
            }
        else  {
            return;
            }
        Natives.setlocale(lang,Build.VERSION.SDK_INT);
     }

@Override
public void onConfigurationChanged(@NonNull Configuration newConfig) {
   super.onConfigurationChanged(newConfig);
   if(Nativesloaded)  {
        needsnatives();

//        var new24 = DateFormat.is24HourFormat(this);
        hasSystemtimeformat=DateFormat.is24HourFormat(app)==hour24;
        Notify.timef = java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT);
        {if(doLog) {Log.i(LOG_ID,"Applic.onConfigurationChanged "+(Applic.hour24?" 24uur":" 12uur"));};};
 //       was24=new24;
        setlanguage();
        }
    }     

static private void setjavahour24(boolean val) {
    Applic.hour24=val;
    Notify.mkDateformat();
    hasSystemtimeformat=DateFormat.is24HourFormat(app)==hour24;
      if(!isWearable) {
         var main=MainActivity.thisone;
         if(main!=null) {
            var tmpcurve=main.curve;
            if(tmpcurve!=null) {
               if(tmpcurve.search!=null)
                  tmpcurve.clearsearch(null);
               }
              }
            }
       }

static public void sethour24(boolean val) {
     Natives.sethour24(val);
    setjavahour24(val);
    }
@Override
public void onTerminate () {
    super.onTerminate();
    if(!isWearable) {
        if (numdata != null) {
            numdata.onCleared();
        }
    }
}

private static final String[] scanpermissions=( (Build.VERSION.SDK_INT >= 31)? (new String[]{Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_ADVERTISE, Manifest.permission.BLUETOOTH_CONNECT}):((Build.VERSION.SDK_INT >= 29)?new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION}:new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION}));



static String[] hasPermissions(Context context, String[] perms) {
    var over=new ArrayList<String>();
    {if(doLog) {Log.i(LOG_ID,"hasPermissions: ");};};
    for(var p:perms) {
        if(ContextCompat.checkSelfPermission(context, p)!= PackageManager.PERMISSION_GRANTED) {
            over.add(p);
            Log.i(LOG_ID,p+" not granted");
            }
        else  {
            Log.i(LOG_ID,p+" granted");
            }
        }
    var uit=new String[over.size()];
    {if(doLog) {Log.i(LOG_ID,"no perm="+over.size());};};
    return over.toArray(uit);
    }

/*
 * Permission checks are deliberately kept out of the BLE hot paths. Android's
 * checkSelfPermission() is useful before Bluetooth work begins and after an
 * explicit permission result, but calling it for every scan result/reconcile
 * can generate hundreds of checks per second on busy radios (and has caused an
 * ANR on XA1).  Keep one process-wide snapshot and let Bluetooth operations
 * consult only these cached booleans.
 */
private static volatile boolean bluetoothPermissionSnapshotValid=false;
private static volatile boolean cachedMayScan=Build.VERSION.SDK_INT<23;
private static volatile boolean cachedBluetoothScan=Build.VERSION.SDK_INT<31;
private static volatile boolean cachedBluetoothAdvertise=Build.VERSION.SDK_INT<31;
private static volatile boolean cachedBluetoothConnect=Build.VERSION.SDK_INT<31;

static String[] refreshBluetoothPermissions(Context context) {
    final String[] missing;
    if(Build.VERSION.SDK_INT>=23)
        missing=hasPermissions(context,scanpermissions);
    else
        missing=new String[0];

    boolean mayScan=missing.length==0;
    boolean scan=true;
    boolean advertise=true;
    boolean connect=true;
    if(Build.VERSION.SDK_INT>=31) {
        scan=true;
        advertise=true;
        connect=true;
        for(String permission:missing) {
            if(Manifest.permission.BLUETOOTH_SCAN.equals(permission))
                scan=false;
            else if(Manifest.permission.BLUETOOTH_ADVERTISE.equals(permission))
                advertise=false;
            else if(Manifest.permission.BLUETOOTH_CONNECT.equals(permission))
                connect=false;
            }
        // Preserve the old Android-12+ policy: the generic Bluetooth path was
        // considered usable only when all three Nearby Devices permissions were
        // present. Individual BleMirror operations can still query their specific
        // cached permission below.
        mayScan=scan&&advertise&&connect;
        }
    synchronized(Applic.class) {
        cachedMayScan=mayScan;
        cachedBluetoothScan=scan;
        cachedBluetoothAdvertise=advertise;
        cachedBluetoothConnect=connect;
        bluetoothPermissionSnapshotValid=true;
        }
    if(doLog)
        Log.i(LOG_ID,"Bluetooth permission snapshot: scan="+cachedBluetoothScan+
                " advertise="+cachedBluetoothAdvertise+" connect="+cachedBluetoothConnect+
                " mayScan="+cachedMayScan);
    return missing;
    }

static void ensureBluetoothPermissions(Context context) {
    if(bluetoothPermissionSnapshotValid)
        return;
    synchronized(Applic.class) {
        if(!bluetoothPermissionSnapshotValid)
            refreshBluetoothPermissions(context);
        }
    }

static boolean bluetoothPermissionGranted(String permission) {
    ensureBluetoothPermissions(app);
    if(Build.VERSION.SDK_INT<31)
        return true;
    if(Manifest.permission.BLUETOOTH_SCAN.equals(permission))
        return cachedBluetoothScan;
    if(Manifest.permission.BLUETOOTH_ADVERTISE.equals(permission))
        return cachedBluetoothAdvertise;
    if(Manifest.permission.BLUETOOTH_CONNECT.equals(permission))
        return cachedBluetoothConnect;
    return false;
    }

static String[] noPermissions(Context context) {
    String[] noperms=refreshBluetoothPermissions(context);
    if(doLog) {
        {if(doLog) {Log.i(LOG_ID,"nopermissions:");};};
        for(var el:noperms) {
            {if(doLog) {Log.i(LOG_ID,el);};};
            }
        }
    return noperms;
    }
static boolean mayscan() {
    if(Build.VERSION.SDK_INT>=23) {
        ensureBluetoothPermissions(app);
        return cachedMayScan;
        }
    return true;
    }
static boolean canBluetooth() {
    if(Build.VERSION.SDK_INT>30) {
        ensureBluetoothPermissions(app);
        return cachedBluetoothScan&&cachedBluetoothAdvertise&&cachedBluetoothConnect;
        }
    return true;
    }
@Keep
static int bluePermission() {
    if(Build.VERSION.SDK_INT>23) {
        ensureBluetoothPermissions(app);
        if(Build.VERSION.SDK_INT>30) {
            if(cachedBluetoothScan&&cachedBluetoothAdvertise&&cachedBluetoothConnect)
                return 2;
            return 0;
            }
        if(cachedMayScan)
            return 2;
        return 1;
        }
    return 2;
    }
public static void updateservice(Context context,boolean usebluetooth) {
        if(isWearable||usebluetooth||Natives.backuphostNr( )>0) {
            if(keeprunning.start(context))
                {if(doLog) {Log.i(LOG_ID,"updateservice: keeprunning started");};}
            else
                {if(doLog) {Log.i(LOG_ID,"updateservice keeprunning not started="+keeprunning.started);};};

            }
        else
            keeprunning.stop();
         }
static void dontusebluetooth() {
    {if(doLog) {Log.i(LOG_ID,"dontusebluetooth()");};};
    SensorBluetooth.destructor();
    if(!isWearable&&Natives.backuphostNr( )<=0) {
        keeprunning.stop();
        }
               //  act.setbluetoothmain( isChecked);
//    Natives.setusebluetooth(false);
    }


boolean usingbluetooth=false;
boolean canusebluetooth() {
    return usingbluetooth&&Natives.getusebluetooth();
    }

static     void explicit(Context context) {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
        try {
        final PowerManager pm = (PowerManager)context.getSystemService(Activity.POWER_SERVICE);
        var name=context.getPackageName();
        if(pm.isIgnoringBatteryOptimizations(name))
            return;
        Intent intent;
        if(isHarmonyOS()) {
             intent = new Intent("android.intent.action.MAIN");
             intent.addCategory("android.intent.category.LAUNCHER");
             intent.setComponent(new ComponentName("com.android.settings", "com.android.settings.Settings$HighPowerApplicationsActivity"));
             }
        else {
            intent = new Intent(ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + name));
            }
        context.startActivity(intent);
        } catch(Throwable e) {
            Log.stack(LOG_ID,"explicit",e);
            }
        }
    }
private boolean netstarted=false;
void initbluetooth(boolean usebluetooth,Context context,boolean frommain) {
    // Establish the permission snapshot before BleMirror.init()/SensorBluetooth
    // can start Bluetooth work. Normally finepermission() already populated it,
    // so the first call is only a cached read. If Bluetooth is explicitly started
    // later in this process after having been off, refresh once at that boundary.
    if(netstarted&&usebluetooth&&!usingbluetooth)
        refreshBluetoothPermissions(context);
    else
        ensureBluetoothPermissions(context);
    if(!netstarted) {
        initializeNet(); 
        netstarted=true;
        }
    usingbluetooth=usebluetooth;
    if(doLog) {Log.i(LOG_ID,"initbluetooth "+usebluetooth);};
    if(!isWearable) {
         if(Natives.getusegarmin()&&numdata.devices==null)
              numdata.initIQ(context);
        }
    
    if(!keeprunning.started) {
        MainActivity act= frommain?((MainActivity)context):getActivity();
        if(act!=null) {
               act.askNotify();
            }
        else {
            Log.i(LOG_ID,"can't askNotify, no MainActivity");
            }
        if(isWearable||usebluetooth||Natives.backuphostNr( )>0) { //You can't use Wearable without net or bluetooth
            if(keeprunning.start(context))
                {if(doLog) {Log.i(LOG_ID,"keeprunning started");};}
            else
                {if(doLog) {Log.i(LOG_ID,"keeprunning not started="+keeprunning.started);};};
            }
        }
    SensorBluetooth.start(usebluetooth);

    if(!isWearable) {
        BluetoothGlucoseMeter.startDevices();
        }
    }
static boolean possiblybluetooth(Context context) {
    {if(doLog) {Log.i(LOG_ID,"possiblybluetooth");};};
    final boolean useblue=Natives.getusebluetooth();
    ((Applic)context.getApplicationContext()).initbluetooth(useblue,context,false);
    return useblue;
    }
public static boolean hasip() {
    String[] ips=Backup.gethostnames();
    return ips.length>0&&ips[ips.length-1]!=null;
    }
//@RequiresApi(api = Build.VERSION_CODES.M)
private static boolean hasonAvailable=false;
/*
public static void sendsettings() {
      {if(doLog) {Log.i(LOG_ID,"sendsettings");};};
         if(!MessageSender.cansend()) {
                       {if(doLog) {Log.i(LOG_ID,"!cansend()");};};
            return;
            }
        var sender=tk.glucodata.MessageSender.getMessageSender();
        if(sender!=null) {
            sender.sendsettings();
            }
        } */


static private boolean MessageReceiverEnabled() {
    if(!isWearable) {
        try{
        Application app= Applic.app;
          PackageManager manage = app.getPackageManager();
        ComponentName scan= new ComponentName(app, "tk.glucodata.MessageReceiver");
        return manage.getComponentEnabledSetting(scan)!=COMPONENT_ENABLED_STATE_DISABLED;
        }
        catch (Throwable e) {

            Log.stack(LOG_ID,e);
        }
        }
    return false;
    }
static public boolean useWearos() {
    if(isWearable)
        return true;
    else
        return MessageReceiverEnabled();
    }
private void initializeNet() {
      Natives.startthreads();
      BleMirror.init(this);
      if(doLog) {Log.i(LOG_ID,"after startthreads");};
        if(isWearable) {
            if(Natives.getWifi())
                UseWifi.usewifi();
            }
        if(tk.glucodata.Applic.useWearos()) {
            initwearos(this);
            }
        if (android.os.Build.VERSION.SDK_INT >=  android.os.Build.VERSION_CODES.LOLLIPOP) {
            ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            connectivityManager.registerNetworkCallback((new NetworkRequest.Builder()).build(), new ConnectivityManager.NetworkCallback() {
        @Override
        public void onAvailable(@NonNull Network network) {
           hasonAvailable=true;
           {if(doLog) {Log.i(LOG_ID, "network: onAvailable(" + network+")");};};
           BleMirror.networkChanged();
           if(useWearos()||hasip()) {
             Natives.networkpresent();
             MessageSender.reinit();
            if(useWearos()) {
               MessageSender.sendnetinfo();
               Applic.scheduler.schedule(()-> { resetWearOS(); }, 20, TimeUnit.SECONDS);
               }    
              Applic.wakemirrors();
            }
        }
        @Override
        public void onUnavailable () {
            {if(doLog) {Log.i(LOG_ID,"network: onUnavailable()");};};
            }
        @Override
        public void onLosing (Network network, int maxMsToLive) {
            {if(doLog) {Log.i(LOG_ID,"network: OnLosing("+network+","+maxMsToLive+")");};};
            }
        @Override
        public void onCapabilitiesChanged (Network network, NetworkCapabilities networkCapabilities) {
            var down=networkCapabilities.getLinkDownstreamBandwidthKbps();
            var up=networkCapabilities.getLinkUpstreamBandwidthKbps();
            var wifi=networkCapabilities.hasTransport(TRANSPORT_WIFI);
            var blue=networkCapabilities.hasTransport(TRANSPORT_BLUETOOTH);
            boolean aware= false;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                aware = networkCapabilities.hasTransport(TRANSPORT_WIFI_AWARE);
            }
            {if(doLog) {Log.i(LOG_ID, "network: onCapabilitiesChanged(" + network+"downstream "+down+" Kbps up="+up+" Kbps "+(wifi?"":"no ")+" wifi, "+(blue?"":"no ")+" bluetooth, "+(aware?"":" no ")+"WIFI aware)");};};
            }
        @Override
        public void onLinkPropertiesChanged (Network network, LinkProperties linkProperties) {
            {if(doLog) {Log.i(LOG_ID, "network: onLinkPropertiesChanged("+network+", LinkProperties linkProperties) ");};};
            // DHCP/address changes do not necessarily produce a new onAvailable().
            // Refresh both authenticated BLE endpoint exchange and Wear /netinfo,
            // otherwise peers can retain the previous private IP indefinitely.
            BleMirror.networkChanged();
            if(useWearos())
                MessageSender.networkChanged();
            }
        @Override
        public void onLost(Network network) {
              {if(doLog) {Log.i(LOG_ID, "onLost(" + network+")");};};
            BleMirror.networkChanged();
            Natives.networkabsent();
                 MessageSender.reinit();
//           if(hasonAvailable) 
               if(useWearos()) {
                Applic.wakemirrors();
                Applic.scheduler.schedule(()-> { resetWearOS(); }, 20, TimeUnit.SECONDS);
            }
        }
        });

        if(hasip()) Natives.networkpresent();
        }
    else
        Natives.networkpresent();

      if(isWearable&&!(dataAtStart=hasData())) {
          final ScheduledFuture<?>[] askstarthandle={null};
            askstarthandle[0] = scheduler.scheduleWithFixedDelay(()->{
             if(initStarted) {
                 if(askstarthandle[0]!=null)
                       askstarthandle[0].cancel(false);
               return;
               }
             else
                MessageSender.sendaskforstart();
              }, 4, 30,TimeUnit.SECONDS);
          }
        else 
           MessageSender.sendnetinfo();
    initbroadcasts();
  }



public static int initscreenwidth=-1;

static private final BroadcastReceiver minTimeReceiver = new BroadcastReceiver() {
    @Override
    public void onReceive(Context context, Intent intent) {
        Applic app=(Applic) context.getApplicationContext();
        app.initproc();
        app.domintime();
        }
};
void domintime() {
    {if(doLog) {Log.i(LOG_ID,"TICK");};};
    if (curve != null) {
        if((curve.render.stepresult & STEPBACK) == 0) {
            {if(doLog) {Log.i(LOG_ID,"requestRender()");};};
            curve.requestRender();
            if (!isWearable) {
                numdata.sendmessages();
            }
        }
    }
}
    static final ScheduledExecutorService scheduler =Executors.newScheduledThreadPool(2);

void setmintime() {
    try {
         registerReceiver(minTimeReceiver, mintimefilter);   
         }
     catch(Throwable th) {
        Log.stack(LOG_ID,"registerReceiver",th);
        }
  }
void cancelmintime() {
    try {
          unregisterReceiver(minTimeReceiver);
          }
     catch(Throwable th) {
        Log.stack(LOG_ID,"cancelmintime",th);
        }
    }
/*
void startstrictmode() {
    if(BuildConfig.isRelease!=1) {
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder() .detectAll().penaltyLog().build());
        StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().detectAll() .penaltyLog() .build());
        }
    }*/
static boolean initproccalled=false;
static boolean initStarted=false;
/*
public static void initwearos(Context app) {
    {if(doLog) {Log.i(LOG_ID,"before new MessageSender");};};
    messagesender=new MessageSender(app);
    {if(doLog) {Log.i(LOG_ID,"before sendnetinfo");};};
    MessageSender.sendnetinfo();
    }*/
static boolean dataAtStart=false;
boolean initproc() {
    if(!initproccalled) {
        if(!numio.setlibrary(this))
            return false;
        needsnatives();
        if(doLog) {Log.i("Applic","initproc width="+initscreenwidth);};
        libre3init.init();
        SuperGattCallback.initAlarmTalk();
       // initializeNet();
        NumAlarm.handlealarm(this);
        Maintenance.setMaintenancealarm(this);
       // initbroadcasts();
        initproccalled=true;
        Specific.start(this);
        if(isWearable) {
             tk.glucodata.glucosecomplication.GlucoseValue.updateall();
             }
        }
    return true;
    }

public static void setbluetooth(Context activity,boolean on) {
    {if(doLog) {Log.i(LOG_ID,"setbluetooth(Context activity,"+on+")");};};
    Natives.setusebluetooth(on);
    if(on)  {
        Applic.app.initbluetooth(on,activity,activity instanceof MainActivity);
        }
    else {
        Applic.dontusebluetooth();
        }
    app.redraw();
    }
public static    int stopprogram=0;
/** Set by DataTransferPending when an imported backup was swapped in at this process start. */
static boolean importWasApplied=false;
    @Override
    public void onCreate() {
        super.onCreate();

    // Must run before anything opens the native data files or reads SharedPreferences.
    DataTransferPending.apply(this);
    supportsRtl = (getContext().getApplicationInfo().flags & ApplicationInfo.FLAG_SUPPORTS_RTL) != 0;
    if(DiskSpace.check(this)) {
        initproc();
        }
    else {
        android.util.Log.e(LOG_ID,"Stop program");
        stopprogram=1;
        }
    if(importWasApplied) {
        importWasApplied=false;
        Toaster(R.string.dt_import_applied);
        }
    }

//static public int backgroundcolor= BLACK;
static public int backgroundcolor= isWearable?BLACK:RED;
void setbackgroundcolor(Context context) {
if(!isWearable) {
   if(Build.VERSION.SDK_INT >= 21) {
        TypedValue typedValue = new TypedValue();
        if(context.getTheme().resolveAttribute(android.R.attr.windowBackground, typedValue, true) && typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) 
        backgroundcolor= typedValue.data;
        }
     }    
    }

//static private Runnable updater=null;
static private ArrayList<Runnable> updaters=new ArrayList<Runnable>();
public static void  setscreenupdater(Runnable up) {
    updaters.add(up);    
//    updater=up;
    }
public static void  removescreenupdater(Runnable up) {
    updaters.remove(up);    
//    updater=up;
    }
static void updatescreen() {
    app.redraw();
    for(var el:updaters)
        el.run();
    updaters.clear();
    }
static float headfontsize;
static float mediumfontsize;
  static public float largefontsize;
static float menufontsize ;
boolean needsnatives() {
  {if(doLog) {Log.i(LOG_ID,"needsnatives");};};
  final var res=getResources();
  var metrics=GlucoseCurve.metrics= res.getDisplayMetrics();
  MainActivity.screenheight= metrics.heightPixels; 
  MainActivity.screenwidth= metrics.widthPixels;
  {if(doLog) {Log.i(LOG_ID,"heightPixels="+GlucoseCurve.metrics.heightPixels+" widthPixels="+GlucoseCurve.metrics.widthPixels);};};
  var newinitscreenwidth= Math.max(GlucoseCurve.metrics.heightPixels,GlucoseCurve.metrics.widthPixels);
  boolean ret;
  menufontsize = res.getDimension(R.dimen.abc_text_size_menu_material);
  final double screensize=(newinitscreenwidth/menufontsize);
  final boolean smallsize=screensize<34.5;
   if(smallsize!= NumberView.smallScreen) {
                NumberView.smallScreen=smallsize;
                if(curve!=null) {
                    curve.removeviews();            
                    }
                ret=true;
                }
     else
                ret=false;
     initscreenwidth=newinitscreenwidth;
     {if(doLog) {Log.i(LOG_ID,"initscreenwidth="+newinitscreenwidth);};};
     {if(doLog) {Log.i(LOG_ID,"menufontsize="+menufontsize);};};
     {if(doLog) {Log.i(LOG_ID,"screensize="+screensize);};};

     headfontsize = res.getDimension(R.dimen.abc_text_size_display_4_material);
     if(headfontsize<=1.0||Float.isNaN(headfontsize)||Float.isInfinite(headfontsize)) {
         headfontsize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 112, metrics);
        }
     Notify.glucosesize= headfontsize*.35f;
     if(doLog) {Log.i(LOG_ID,"headfontsize="+headfontsize+" glucosesize="+Notify.glucosesize);};;
     smallfontsize = res.getDimension(R.dimen.abc_text_size_small_material);
     largefontsize = res.getDimension(R.dimen.abc_text_size_large_material);
     mediumfontsize = res.getDimension(R.dimen.abc_text_size_medium_material);
//     Natives.setfontsize(smallfontsize, menufontsize, GlucoseCurve.metrics.density, headfontsize);
      Notify.mkpaint();
     return ret;
     }
   /*
@Keep
static void toCalendar(String name) {
   MainActivity.tocalendarapp=true;
    MainActivity.calendarsensor=name;
   } */
@Keep
static boolean bluetoothEnabled() {    
    return SensorBluetooth.bluetoothIsEnabled();
    }
static final boolean usewakelock=true;
@Keep
static void doglucose(String SerialNumber, int mgdl, float gl, float rate, int alarm, long timmsec,boolean wasblueoff,long sensorstartmsec, long sensorptr,int sensorgen) {
   if(doLog) {Log.i(LOG_ID,"doglucose "+SerialNumber+" "+ mgdl+" "+ gl+" "+rate+" "+ alarm+" "+timmsec+" "+ wasblueoff+ " "+ sensorstartmsec +" sensorptr="+format("%x",sensorptr)+" "+ sensorgen);};

    var wakelock=    usewakelock?(((PowerManager) app.getSystemService(POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Juggluco::Applic")):null;
    if(wakelock!=null)
        wakelock.acquire();
    if(!wasblueoff) {
        Applic.dontusebluetooth();
        }
    SuperGattCallback.dowithglucose( SerialNumber,  mgdl, gl,rate,  alarm,  timmsec,sensorstartmsec,Notify.glucosetimeout,sensorgen);
    if(!isWearable) {
            if(sensorptr!=0L) {
                {if(doLog) {Log.i(LOG_ID,"sensorptr="+format("%x",sensorptr));};};
                if(Build.VERSION.SDK_INT >= 28) {
                    HealthConnection.Companion.writeAll(sensorptr,SerialNumber);
                    }
               }
        }
    if(wakelock!=null)
        wakelock.release();
    }
@Keep
static boolean updateDevices() { //Rename to reset
     if(Natives.getusebluetooth()) {
         final var blue=  tk.glucodata.SensorBluetooth.blueone;
         if(blue!=null) {
           if(blue.updateDevicers()) {
                var main=MainActivity.thisone;
                if(main!=null)
                    main.finepermission();
                 }
              return true;
             }
        Log.e(LOG_ID,"tk.glucodata.SensorBluetooth.blueone==null");
        return false;
        }
    else {
        Applic.dontusebluetooth();
        return false;
        }
     }
/*
@Keep
static boolean updateDevices() { //Rename to reset
    if(tk.glucodata.SensorBluetooth.blueone!=null) {
           if(tk.glucodata.SensorBluetooth.blueone.resetDevices()) {
        var main=MainActivity.thisone;
        if(main!=null)
            main.finepermission();
         }
          return true;
      }
    Log.e(LOG_ID,"tk.glucodata.SensorBluetooth.blueone==null");
    return false;
     }
         */
     /*
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    } */

public static void wakemirrors() {
    {if(doLog) {Log.i(LOG_ID,"wakemirrors");};};
    MessageSender.sendwake();
    Natives.wakebackup();
    }
public static void switchSync() {
    {if(doLog) {Log.i(LOG_ID,"switchSync");};};
    MessageSender.sendwake();
    Natives.switchSync( );
    }
@Keep 
static public void resetWearOS() {
    MessageSender.reinit();
    wakemirrors();
    }
private static    void initbroadcasts() {
if(isWearable) {
    Specific.setclose(!Natives.getdontuseclose());
    }

    Floating.init(); 
   final var initversion=Natives.getinitVersion();
    if(initversion<39) {
          if(initversion<29) {
             if(initversion<22) {
                if(initversion<14) {
                   if(initversion<13) {
                      Broadcasts.updateall();
                      }
                   if(Notify.arrowNotify!=null)
                      Natives.setfloatingFontsize((int) Notify.glucosesize);
                   Natives.setfloatingbackground(WHITE);
                    Natives.setfloatingforeground(BLACK);
                   }
                }
             sethour24(DateFormat.is24HourFormat(app));
             }
          Natives.setinitVersion(39);
          }

   setjavahour24(Natives.gethour24());
    XInfuus.setlibrenames();
   EverSense.setreceivers();
    JugglucoSend.setreceivers();
    SendLikexDrip.setreceivers();
        }

static public  boolean    talkbackrunning=false;
static    void        talkbackon(Context cont) {
    if(!DontTalk) {
        SuperGattCallback.newtalker(cont);
        talkbackrunning=true;

        Natives.settouchtalk(true);
        Natives.setspeakmessages(true);
        Natives.setspeakalarms(true);
        }

    }

static    void        talkbackoff() {
    if(!DontTalk) {
        talkbackrunning=false;
        }
    }
@Keep
static public void speak(String message) {
    if(!DontTalk) {
        var talker=SuperGattCallback.talker;
        if(talker==null) {
            SuperGattCallback.newtalker(null);
            talker=SuperGattCallback.talker;
            }
        talker.speak(message);
        }
    }
static public boolean getHeartRate() {
    return initproccalled&&Natives.getheartrate();
    }
/*@Keep
static void changedProfile() {
        SuperGattCallback.init();
        } */
@Keep
static void setinittext(String str) {
   RunOnUiThread(()-> {Specific.settext(str);});
    }
@Keep
static void rminitlayout() {
     Specific.rmlayout();
    }
@Keep
static void toGarmin(int base) {
   if(!isWearable) { 
        app.numdata.changedback(base);
        }
    }
@Keep
static void Garmindeletelast(int base,int pos,int end ) {
       if(!isWearable) { 
            app.numdata.deletelast(base,pos,end);
            app.numdata.changedback(base);
          }
        }
static public void startMain() {
    final var act=MainActivity.thisone;
    final var intent=new Intent(Applic.app,MainActivity.class);
    intent.putExtra(Notify.fromnotification,true);
    intent.addCategory(Intent. CATEGORY_LAUNCHER ) ;
    intent.setAction(Intent. ACTION_MAIN ) ;
    if(act!=null) {
       intent.setFlags(
          Intent.FLAG_ACTIVITY_NEW_TASK 
         | Intent. FLAG_ACTIVITY_CLEAR_TOP 
         | Intent. FLAG_ACTIVITY_SINGLE_TOP );
        if(doLog) {Log.i(LOG_ID,"startActivityIfNeeded( new Intent(Applic.app,MainActivity)). ");};
        act.startActivityIfNeeded( intent,1003);
        }
    else {
        final var service=keeprunning.theservice;
        if(service!=null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            {if(doLog) {Log.i(LOG_ID,"startActivity MainActivity.thisone==null");};};
            service.startActivity( intent);
            }
       else {
            if(doLog) {Log.i(LOG_ID,"keeprunning.theservice==null");};
          }
        }
      }


static boolean sendbluetooth(String name,byte[] netinfo,boolean watchBluetooth) {
        if(!isWearable) {
            Log.i(LOG_ID,"switchbluetooth "+name+" watchBluetooth="+watchBluetooth);
            if(netinfo!=null) {
                var sender=tk.glucodata.MessageSender.getMessageSender();
                if(sender!=null) {
                    sender.sendBluetoothHandoff(name,netinfo,watchBluetooth);
                    return true;
                    }
                }
              }
    return false;
   }


@Keep
static boolean switchbluetooth(String name,byte[] netinfo,boolean watchBluetooth) {
        if(!isWearable) {
            Log.i(LOG_ID,"switchbluetooth "+name+" watchBluetooth="+watchBluetooth);
            if(sendbluetooth(name,netinfo,watchBluetooth)) {
                    var main=MainActivity.thisone;
                    boolean here= !watchBluetooth;
                    Applic.setbluetooth(main==null?Applic.app:main,here);
                    return true;
                    }
              }
    return false;
   }



private static boolean isHarmonyOS() {
        try {
            Class<?> cls = Class.forName("com.huawei.system.BuildEx");
            Method method = cls.getMethod("getOsBrand", new Class[0]);
            if(method==null)
                return false;
            var os=method.invoke(cls, new Object[0]);
            if(os==null)
                return false;
            return "harmony".equals(os);
        } catch (Throwable e) {
            Log.stack(LOG_ID,"isHarmonyOS",e);
            return false;
        }
    }


/*
public static int getResourceIdFromTheme(Context context, int attributeResId) {
    var typedValue = new TypedValue();
    context.getTheme().resolveAttribute(attributeResId, typedValue, true);
    return typedValue.resourceId;
    }
*/
private final java.util.IdentityHashMap< ActivityLifecycleCallbacks, ActivityLifecycleCallbacks> nfcWrappers = new java.util.IdentityHashMap<>();

@Override
public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {
    if((doLog||Build.VERSION.SDK_INT == 36) && callback.getClass().getName().equals("android.nfc.NfcActivityManager")) {
        if(doLog) Log.i(LOG_ID,"registerActivityLifecycleCallbacks");
        ActivityLifecycleCallbacks wrapper = new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity a, android.os.Bundle b) {
                if(doLog) Log.i(LOG_ID,"onActivityCreated");
                callback.onActivityCreated(a, b);
            }

            @Override
            public void onActivityStarted(Activity a) {
                if(doLog) Log.i(LOG_ID,"onActivityStarted");
                callback.onActivityStarted(a);
            }
/*
            @Override
            public void onActivityResumed(Activity a) {
                if(doLog) Log.i(LOG_ID,"onActivityResumed start");
                try {
                    callback.onActivityResumed(a);
                } catch (RuntimeException e) {
                    if (e.getCause() instanceof android.os.DeadObjectException) {
                        android.util.Log.w("Applic", "NFC service died during resume", e);
                    } else {
                        throw e;
                    }
                }
                finally {
                    if(doLog) Log.i(LOG_ID,"onActivityResumed end");
                    }
            }
*/
@Override
public void onActivityResumed(Activity a) {

    if(doLog) Log.i(LOG_ID, "onActivityResumed START " + a.getClass().getName() + " callback=" + callback.getClass().getName());
    try {
        callback.onActivityResumed(a);
        if(doLog) Log.i(LOG_ID, "onActivityResumed SUCCESS" );

    } catch (RuntimeException e) {
        boolean deadObject = false;

        for (Throwable cause = e; cause != null;cause = cause.getCause()) {
            if (cause instanceof android.os.DeadObjectException) {
                deadObject = true;
                break;
            }
        }

        if (deadObject) {
            if(doLog) 
                Log.stack(LOG_ID, "onActivityResumed DeadObjectException", e);
            return;
            }

        if(doLog) 
            Log.stack(LOG_ID, "onActivityResumed unexpected exception", e);
        throw e;
    }
   }


/*
private boolean traceNextNfcResume = true;

@Override
public void onActivityResumed(Activity a) {
    long start = android.os.SystemClock.elapsedRealtimeNanos();
    if(doLog) Log.i(LOG_ID, "onActivityResumed START " + a.getClass().getName() + " callback=" + callback.getClass().getName());
    boolean tracing = false;
    java.io.File traceFile = null;

    if(traceNextNfcResume) {
        traceNextNfcResume = false;

      //  java.io.File dir = a.getExternalFilesDir(null);
        java.io.File dir = a.getFilesDir();
        if (dir != null) {
            traceFile = new java.io.File(dir, "/logs/nfc-resume.trace");

            try {
                android.os.Debug.startMethodTracing(
                    traceFile.getAbsolutePath(),
                    16 * 1024 * 1024
                );
                tracing = true;
            } catch (RuntimeException e) {
                if(doLog) Log.stack(LOG_ID, "Cannot start NFC trace", e);
            }
        }
    }

    try {
        callback.onActivityResumed(a);
    } catch (RuntimeException e) {
        boolean deadObject = false;
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof android.os.DeadObjectException) {
                deadObject = true;
                break;
            }
        }

        if (!deadObject) {
            throw e;
        }

        if(doLog) Log.stack(LOG_ID, "NFC DeadObjectException suppressed", e);
    } finally {
        if (tracing) {
            android.os.Debug.stopMethodTracing(); 
            if(doLog) Log.i(LOG_ID, "NFC method trace: " + traceFile.getAbsolutePath());
        }

    if(doLog) Log.i(LOG_ID, "onActivityResumed END " + a.getClass().getName() + " callback=" + callback.getClass().getName());
    }
}
*/
            @Override
            public void onActivityPaused(Activity a) {
                if(doLog) Log.i(LOG_ID,"onActivityPaused");
                callback.onActivityPaused(a);
            }

            @Override
            public void onActivityStopped(Activity a) {
                if(doLog) Log.i(LOG_ID,"onActivityStopped");
                callback.onActivityStopped(a);
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, android.os.Bundle b) {
                if(doLog) Log.i(LOG_ID, "onActivitySaveInstanceState");
                callback.onActivitySaveInstanceState(a, b);
                }

            @Override
            public void onActivityDestroyed(Activity a) {
                if(doLog) Log.i(LOG_ID,"onActivityDestroyed");
                callback.onActivityDestroyed(a);
            }
        };

        nfcWrappers.put(callback, wrapper);
        super.registerActivityLifecycleCallbacks(wrapper);
    } else {
        super.registerActivityLifecycleCallbacks(callback);
        }
}

@Override
public void unregisterActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {
    if(doLog) Log.i(LOG_ID,"unregisterActivityLifecycleCallbacks");
    ActivityLifecycleCallbacks wrapper = nfcWrappers.remove(callback);
    super.unregisterActivityLifecycleCallbacks(wrapper != null ? wrapper : callback);
    }


}
