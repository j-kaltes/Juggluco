// SPDX-License-Identifier: GPL-3.0-or-later
#pragma once
#include "fromjava.h"

// Called immediately after onestep on the GL thread. Reuse the active
// display set. Calling showlastsstream again would also mark Libre 2 views.
namespace {
enum PanelField { Duration, AtNow, Locked, Sample, Expires, Angle, Unit, Dark, Menu, SensorCount, Fields };

bool panelvalue(const JCurve &curve,const SensorGlucoseData *hist,time_t now,
                jlong *fields,char *text,int len) {
    if(!hist||hist->hide)
        return false;
    const auto warmup=hist->getinfo()->manualwarmup;
    if(warmup&&now<hist->getstarttime()+warmup*60)
        return false;
    const ScanData *poll=hist->lastValidStream();
    if(!poll||poll->t>now||now-poll->t>=maxbluetoothage)
        return false;

    fields[Sample]=poll->t*1000LL;
    fields[Expires]=(poll->t+maxbluetoothage)*1000LL;
    fields[Angle]=360; // no arrow for an unknown trend or a limit
    const int raw=poll->getmgdL();
    auto cali=make_calibrator<ScanData>(hist);
    double value=cali.calibrateNow(*poll);
    if(isnan(value)) {
        if(raw<hist->getminmgdL()) {
            appcurve.mkshowlow(text,len,hist->getminmgdL());
            return true;
            }
        if(raw>hist->getmaxmgdL()) {
            appcurve.mkshowhigh(text,len,hist->getmaxmgdL());
            return true;
            }
        value=raw;
        }
    snprintf(text,len,curve.gformat,curve.gconvert(value*10.0));
    // Same threshold and slope as drawarrow. Android angles increase clockwise.
    const float rate=poll->ch;
    if(std::isfinite(rate))
        fields[Angle]=glnearnull(rate)?0:lround(atan2(-30.0*rate,40.0)*180.0/NVG_PI);
    return true;
    }
}

extern "C" JNIEXPORT jstring JNICALL fromjava(graphpanel)(JNIEnv *env,jclass,jlongArray output) {
    if(env->GetArrayLength(output)!=Fields)
        return nullptr;
    jlong fields[Fields]{};
    char text[24];
    bool shown=false;
    if(!numlist&&!showpers) {
        fields[Duration]=appcurve.duration;
        fields[AtNow]=appcurve.starttime<=lastviewtime&&lastviewtime<appcurve.timeend();
        fields[Locked]=appcurve.fixatex;
        fields[Unit]=appcurve.glunit;
        fields[Dark]=appcurve.invertcolors;
        fields[Menu]=nrmenu!=0;
        fields[SensorCount]=usedsensors.size();
        // A single headline must never pick one of several sensors for the user.
        if(usedsensors.size()==1)
            shown=panelvalue(appcurve,sensors->getSensorData(usedsensors.front()),
                             lastviewtime,fields,text,sizeof(text));
        }
    env->SetLongArrayRegion(output,0,Fields,fields);
    return shown?env->NewStringUTF(text):nullptr;
    }

// Open the same menu as a tap in the corresponding quarter. No synthetic
// touch on a meal, reading or hidden-sensor button.
extern "C" JNIEXPORT void JNICALL fromjava(graphmenu)(JNIEnv *,jclass,jint menu) {
    if(numlist||showpers)
        return;
    if(menu<0||menu>=maxmenu||(nrmenu&&selmenu==menu)) {
        nrmenu=0;
        return;
        }
    selmenu=menu;
    nrmenu=getmenulen(menu);
    }

extern "C" JNIEXPORT void JNICALL fromjava(graphhours)(JNIEnv *,jclass,jint hours) {
    if(numlist||showpers||appcurve.fixatex||appcurve.dwidth<=0||
            (hours!=3&&hours!=6&&hours!=12&&hours!=24))
        return;
    // Keep Now under the same point, or zoom around the middle of history.
    // Invert the fifth power used by xscaleGesture, retaining its limits.
    const double duration=appcurve.duration;
    if(duration<=0)
        return;
    const double pos=(double(lastviewtime)-appcurve.starttime)/duration;
    const float focus=appcurve.dleft+appcurve.dwidth*(pos>=0&&pos<1?pos:.5);
    appcurve.xscaleGesture(pow(duration/(hours*3600),.2),focus);
    }
