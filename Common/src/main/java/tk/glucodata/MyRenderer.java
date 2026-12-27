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


import static tk.glucodata.Applic.headfontsize;
import static tk.glucodata.Applic.menufontsize;
import static tk.glucodata.GlucoseCurve.STEPBACK;
import static tk.glucodata.GlucoseCurve.smallfontsize;

import android.opengl.GLSurfaceView;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class MyRenderer implements GLSurfaceView.Renderer {
//       boolean started=false;
        private final GlucoseCurve curve;
        MyRenderer(GlucoseCurve curve) {
            this.curve=curve;
            }
        int stepresult = 0;
        int badscan = 0;
        public String sensorid;

        public void onDrawFrame(GL10 gl) {
            if(Applic.Nativesloaded)
                curve.syncNativeDisplayRotation();
            if(badscan!=0) {
                if((stepresult = Natives.badscan(badscan,sensorid))!=STEPBACK)
                        badscan=0;
            } else
                stepresult = Natives.step();
            final GraphView controls=curve.controls;
            if(controls!=null&&controls.enabled)
                controls.afterFrame(stepresult==0);

        }

public static int widthdiff=0;
public void onSurfaceChanged(GL10 gl, int w, int h) {
//    eglSurfaceAttrib(eglGetCurrentDisplay(), eglGetCurrentSurface(EGL_DRAW), EGL_SWAP_BEHAVIOR , EGL_BUFFER_PRESERVED);
    if(Applic.Nativesloaded) {
           // Natives.resize(w, h-MainActivity.systembarBottom,Applic.initscreenwidth);
            curve.syncNativeDisplayRotation();
            // The phone panel places its surface inside the safe area.
            if(curve.controls!=null)
                curve.controls.applyBars();
            Natives.resize(w, h,Applic.initscreenwidth);
            widthdiff=w-Applic.initscreenwidth;
        }
       curve.windowGeometry(w,h);
        }
   public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        if(Applic.Nativesloaded) {
                Natives.initopengl(smallfontsize, menufontsize, GlucoseCurve.metrics.density, headfontsize);
                }
        }
    }


