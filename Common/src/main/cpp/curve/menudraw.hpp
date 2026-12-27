// SPDX-License-Identifier: GPL-3.0-or-later
#pragma once

// Draw inside the same box used for the menu's touch coordinates.
static void drawmenupanel(NVGcontext *avg,float left,float top,float w,float h,float density,NVGcolor background) {
    nvgSave(avg);
    const float radius=std::min(14*density,std::min(w,h)*.25f);
    nvgBeginPath(avg);
    nvgRoundedRect(avg,left,top,w,h,radius);
    nvgFillColor(avg,nvgLerpRGBA(background,nvgRGB(22,39,56),.78f));
    nvgFill(avg);
    nvgStrokeWidth(avg,density);
    nvgStrokeColor(avg,nvgRGBA(159,198,229,110));
    nvgStroke(avg);
    nvgRestore(avg);
    }

// Keep the old font metrics for both columns. A round indicator denotes
// calibration, a square one the visibility of the corresponding series.
static void drawmenumark(NVGcontext *avg,float x,float y,float width,float size,float rowheight,bool on,bool calibration) {
    const float side=std::min(width*.9f,std::min(size,rowheight*.65f));
    const float left=x+(width-side)*.5f;
    const float top=y+(size-side)*.5f;
    const float radius=side*(calibration?.5f:.2f);
    nvgSave(avg);
    nvgBeginPath(avg);
    nvgRoundedRect(avg,left,top,side,side,radius);
    if(on) {
        nvgFillColor(avg,nvgRGB(111,225,204));
        nvgFill(avg);
        nvgBeginPath(avg);
        nvgMoveTo(avg,left+side*.17f,top+side*.54f);
        nvgLineTo(avg,left+side*.26f,top+side*.45f);
        nvgLineTo(avg,left+side*.42f,top+side*.61f);
        nvgLineTo(avg,left+side*.74f,top+side*.27f);
        nvgLineTo(avg,left+side*.83f,top+side*.36f);
        nvgLineTo(avg,left+side*.42f,top+side*.79f);
        nvgClosePath(avg);
        nvgFillColor(avg,nvgRGB(8,44,48));
        }
    else {
        const float inset=side*.12f;
        nvgRoundedRect(avg,left+inset,top+inset,side-2*inset,side-2*inset,radius-inset);
        nvgPathWinding(avg,NVG_HOLE);
        nvgFillColor(avg,nvgRGB(163,184,206));
        }
    nvgFill(avg);
    nvgRestore(avg);
    }

// A single long translation must not cover an option in the next column.
static void drawmenulabel(NVGcontext *avg,float x,float y,std::string_view text,float size,float width) {
    nvgSave(avg);
    nvgFontSize(avg,size);
    const auto begin=text.data(),end=begin+text.size();
    float bounds[4];
    nvgTextBounds(avg,x,y,begin,end,bounds);
    const float len=bounds[2]-bounds[0];
    if(len>width&&width>0.0f) {
        const float smaller=size*width/len;
        nvgFontSize(avg,smaller);
        nvgText(avg,x,y+(size-smaller)*.5f,begin,end);
        }
    else
        nvgText(avg,x,y,begin,end);
    nvgRestore(avg);
    }

#ifndef WEAROS
// Use the space above Scans. The two halves keep their original hit areas.
static void drawmenuseries(NVGcontext *avg,const std::string_view *names,bool rtl,float left,float right,float y,float size,float rowheight) {
    const float height=std::min(size*.8f,rowheight*.30f);
    const float width=(right-left-height)*.5f;
    if(width<=0)
        return;
    const float top=y+rowheight-height-(rowheight-size-height)*.25f;
    nvgSave(avg);
    nvgFillColor(avg,nvgRGB(111,225,204));
    nvgTextAlign(avg,NVG_ALIGN_LEFT|NVG_ALIGN_TOP);
    drawmenulabel(avg,left,top,names[rtl?1:0],height,width);
    nvgTextAlign(avg,NVG_ALIGN_RIGHT|NVG_ALIGN_TOP);
    drawmenulabel(avg,right,top,names[rtl?0:1],height,width);
    nvgRestore(avg);
    }
#endif
