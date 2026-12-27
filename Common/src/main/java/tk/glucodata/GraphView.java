// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;

import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Arrays;
import java.util.Objects;

import static android.view.ViewGroup.LayoutParams.*;
import static tk.glucodata.MainActivity.*;
import tk.glucodata.settings.Settings;

// Optional phone controls. Leave gestures, hit testing and the entire plot on
// the original surface. The enclosing window stays full size for dialogs.
final class GraphView extends FrameLayout {
    private final MainActivity act;
    private final View plot;
    private LinearLayout title,reading,tools,ranges,actions;
    private TextView latest,value,unit,stamp;
    private LinearLayout line;
    private ImageView arrow;
    private Button now;
    private final Button[] periods=new Button[4];
    private static final int[] hours={3,6,12,24};
    private int ink,muted,accent,panel,selected;
    private boolean dark,wide,other,compact,menu;
    volatile boolean enabled,framed;
    volatile int fullWidth,fullHeight;

    GraphView(MainActivity context,View graph) {
        super(context);
        act=context;
        plot=graph;
        addView(plot);
        enabled=act.graphControls();
        }

    void refresh() {
        enabled=act.graphControls();
        dirty=true;
        if(!enabled) {
            removeCallbacks(expire);
            if(reading!=null)
                clearReading();
            }
        requestLayout();
        act.requestRender();
        }

    // Only the inset plot needs zero native system bars. Native lists, scans
    // and statistics keep the full surface with its original physical insets.
    void applyBars() {
        if(framed)
            Natives.systembar(0,0,0,0);
        else
            Natives.systembar(systembarLeft,systembarTop,systembarRight,systembarBottom);
        }

    // The order is shared with PanelField in graphpanel.hpp.
    private static final int DURATION=0,ATNOW=1,LOCKED=2,SAMPLE=3,EXPIRES=4,
            ANGLE=5,UNIT=6,DARK=7,MENU=8,SENSORS=9,FIELDS=10;
    private final long[] frame=new long[FIELDS];
    private long[] last;
    private String previous;
    private volatile boolean dirty;

    // GL thread. Panning usually leaves the panel completely unchanged.
    void afterFrame(boolean graph) {
        String text=null;
        if(graph)
            text=Natives.graphpanel(frame);
        else
            Arrays.fill(frame,0);
        if(!dirty&&Arrays.equals(last,frame)&&Objects.equals(previous,text))
            return;
        dirty=false;
        last=frame.clone();
        previous=text;
        final long[] state=last;
        final String label=text;
        post(()->update(state,label));
        }

    private long[] shown;
    private String number;
    void update(long[] data,String label) {
        if(!enabled)
            return;
        boolean full=data[DURATION]==0;
        if(full!=other) {
            other=full;
            requestLayout();
            }
        if(full) {
            removeCallbacks(expire);
            return;
            }
        shown=data;
        number=label;
        if(menu!=(data[MENU]!=0)) {
            menu=data[MENU]!=0;
            requestLayout();
            }
        if(dark!=(data[DARK]!=0)) {
            dark=!dark;
            rebuild();
            }
        if(reading!=null)
            display();
        }

    private final Runnable expire=this::clearReading;
    private void clearReading() {
        number=null;
        latest.setText(act.getString(R.string.graphlatest)+"   —");
        line.setVisibility(GONE);
        value.setText("");
        unit.setVisibility(GONE);
        arrow.setVisibility(GONE);
        stamp.setText(shown==null||shown[SENSORS]==0?R.string.nonewdata:R.string.graphdetails);
        reading.setContentDescription(stamp.getText());
        }

    private void display() {
        removeCallbacks(expire);
        long left=shown[EXPIRES]-System.currentTimeMillis();
        if(number==null||left<=0)
            clearReading();
        else {
            latest.setText(R.string.graphlatest);
            line.setVisibility(VISIBLE);
            value.setText(number);
            unit.setVisibility(VISIBLE);
            unit.setText(shown[UNIT]==1?R.string.mmolL:R.string.mgdL);
            int angle=(int)shown[ANGLE];
            arrow.setVisibility(angle==360?GONE:VISIBLE);
            arrow.setRotation(angle);
            String trend=angle==360?"":act.getString(angle==0?R.string.graphtrendflat:
                    angle<0?R.string.graphtrendup:R.string.graphtrenddown)+"  ·  ";
            String time=android.text.format.DateFormat.format(
                    Natives.gethour24()?"HH:mm":"h:mm a",shown[SAMPLE]).toString();
            stamp.setText(trend+time);
            reading.setContentDescription(act.getString(R.string.graphlatest)+", "+number+" "+
                    unit.getText()+", "+stamp.getText());
            // Clear on expiry even if no new graph frame arrives.
            postDelayed(expire,left);
            }
        boolean history=shown[ATNOW]==0;
        now.setBackground(surface(history?selected:Color.TRANSPARENT,14));
        now.setTextColor(history?accent:ink);
        for(int i=0;i<periods.length;i++) {
            boolean current=shown[DURATION]==hours[i]*3600;
            Button b=periods[i];
            b.setSelected(current);
            b.setEnabled(shown[LOCKED]==0);
            b.setAlpha(b.isEnabled()?1f:.58f);
            b.setContentDescription(b.isEnabled()?b.getText():
                    b.getText()+", "+act.getString(R.string.graphfixed));
            b.setTextColor(current?accent:muted);
            b.setBackground(surface(current?selected:Color.TRANSPARENT,13));
            }
        }

    private void openMenu(int which) {
        Natives.graphmenu(which);
        act.requestRender();
        }

    private void dismissMenu() {
        if(menu)
            openMenu(-1);
        }

    private void addEntry() {
        dismissMenu();
        if(Natives.staticnum()) {
            help.help(R.string.staticnum,act);
            return;
            }
        GlucoseCurve c=act.curve;
        c.numberview.addnumberview(act);
        if(!NumberView.smallScreen)
            c.showkeyboard(act);
        }

    private void showList() {
        dismissMenu();
        Natives.makenumbers();
        act.requestRender();
        act.curve.getnumcontrol(act);
        }

    private void statistics() {
        dismissMenu();
        if(Natives.makepercentages()) {
            act.requestRender();
            Stats.mkstats(act);
            }
        }

    private int dp(int size) {
        return Math.round(size*getResources().getDisplayMetrics().density);
        }

    private GradientDrawable shape(int color,int radius) {
        var box=new GradientDrawable();
        box.setCornerRadius(dp(radius));
        box.setColor(color);
        return box;
        }

    private android.graphics.drawable.Drawable surface(int color,int radius) {
        if(Build.VERSION.SDK_INT<21)
            return shape(color,radius);
        return new RippleDrawable(ColorStateList.valueOf(0x3053b9ab),
                shape(color,radius),shape(Color.WHITE,radius));
        }

    private LinearLayout row() {
        var r=new LinearLayout(act);
        r.setGravity(Gravity.CENTER);
        addView(r);
        return r;
        }

    private void text(TextView v,int size,int color) {
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER);
        v.setMaxLines(1);
        v.setHorizontallyScrolling(false);
        v.setIncludeFontPadding(false);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP,size);
        v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        if(Build.VERSION.SDK_INT>=26)
            v.setAutoSizeTextTypeUniformWithConfiguration(dp(11),
                    Math.max(dp(12),(int)Math.ceil(v.getTextSize())),1,TypedValue.COMPLEX_UNIT_PX);
        }

    private Button button(LinearLayout row,int label,int icon,boolean iconOnly,
                          boolean above,float weight,Runnable run) {
        Button b=new Button(act) {
            @Override protected void onMeasure(int ws,int hs) {
                if(icon!=0&&!above&&MeasureSpec.getMode(ws)==MeasureSpec.EXACTLY) {
                    // Centre the icon and caption together inside the whole tap target.
                    int label=iconOnly?0:(int)Math.ceil(getPaint().measureText(getText().toString()));
                    int pad=Math.max(dp(2),(MeasureSpec.getSize(ws)-dp(28)-label)/2);
                    if(getPaddingLeft()!=pad)
                        setPadding(pad,0,pad,0);
                    }
                super.onMeasure(ws,hs);
                }
            };
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setAllCaps(false);
        if(Build.VERSION.SDK_INT>=21)
            b.setLetterSpacing(0);
        b.setPadding(dp(3),0,dp(3),0);
        b.setBackground(surface(Color.TRANSPARENT,12));
        if(Build.VERSION.SDK_INT>=21)
            b.setStateListAnimator(null);
        b.setContentDescription(act.getString(label));
        text(b,above?12:14,ink);
        if(!iconOnly)
            b.setText(label);
        if(icon!=0) {
            var d=androidx.appcompat.content.res.AppCompatResources.getDrawable(act,icon).mutate();
            int size=dp(iconOnly?23:19);
            d.setBounds(0,0,size,size);
            androidx.core.graphics.drawable.DrawableCompat.setTint(d,ink);
            b.setCompoundDrawablePadding(dp(above?3:5));
            b.setCompoundDrawablesRelative(above?null:d,above?d:null,null,null);
            }
        b.setOnClickListener(v-> {
            if(onbacknr()==0&&!other)
                run.run();
            });
        row.addView(b,new LinearLayout.LayoutParams(weight==0?dp(48):0,MATCH_PARENT,weight));
        return b;
        }

    private void rebuild() {
        if(title!=null)
            removeViews(1,getChildCount()-1);
        setBackgroundColor(dark?0xff0b1521:0xfff8fbfc);
        ink=dark?0xfff1f6fc:0xff122a38;
        muted=dark?0xffb1c0cc:0xff4c6471;
        panel=dark?0xff192735:0xffe6eef1;
        selected=dark?0xff20454a:0xffc4ebe6;
        accent=dark?0xff6ce3d1:0xff00685f;
        title=row();
        button(title,R.string.menus,R.drawable.graph_hamburger,true,false,0,()->openMenu(0));
        var all=button(title,R.string.app_name,0,false,false,1,()-> {
            dismissMenu();
            Menus.show(act);
            });
        all.setText(act.getString(R.string.app_name)+"  ▾");
        all.setContentDescription(act.getString(R.string.graphall));
        text(all,17,ink);
        all.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        button(title,R.string.settings,R.drawable.graph_settings,true,false,0,()-> {
            dismissMenu();
            Settings.set(act);
            });

        reading=row();
        reading.setOrientation(LinearLayout.VERTICAL);
        reading.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        reading.setOnClickListener(v->now.performClick());
        latest=new TextView(act);
        text(latest,13,muted);
        latest.setText(R.string.graphlatest);
        reading.addView(latest,MATCH_PARENT,dp(20));
        line=new LinearLayout(act);
        line.setGravity(Gravity.CENTER);
        line.setLayoutDirection(LAYOUT_DIRECTION_LTR);
        reading.addView(line,new LinearLayout.LayoutParams(MATCH_PARENT,0,1));
        value=new TextView(act);
        text(value,wide||compact?58:86,ink);
        value.setTextDirection(TEXT_DIRECTION_LTR);
        value.setMaxWidth(wide?dp(147):dp(210));
        line.addView(value,WRAP_CONTENT,MATCH_PARENT);
        var side=new LinearLayout(act);
        side.setOrientation(LinearLayout.VERTICAL);
        side.setGravity(Gravity.CENTER);
        side.setPadding(dp(6),0,0,0);
        line.addView(side,WRAP_CONTENT,dp(wide||compact?47:72));
        arrow=new ImageView(act);
        arrow.setImageDrawable(androidx.appcompat.content.res.AppCompatResources.getDrawable(act,R.drawable.graph_arrow));
        arrow.setColorFilter(accent);
        side.addView(arrow,new LinearLayout.LayoutParams(dp(42),0,1));
        unit=new TextView(act);
        text(unit,13,ink);
        side.addView(unit,dp(56),dp(19));
        stamp=new TextView(act);
        text(stamp,14,muted);
        reading.addView(stamp,MATCH_PARENT,dp(22));

        tools=row();
        button(tools,R.string.time,R.drawable.graph_calendar,false,false,1,()->openMenu(3));
        now=button(tools,R.string.now,R.drawable.graph_now,false,false,1,()-> {
            dismissMenu();
            Natives.settonow();
            act.requestRender();
            });
        button(tools,R.string.graphcurves,R.drawable.graph_layers,false,false,1,()->openMenu(2));

        ranges=row();
        ranges.setBackground(shape(panel,16));
        for(int i=0;i<hours.length;i++) {
            int period=hours[i];
            var b=button(ranges,R.string.time,0,false,false,1,()-> {
                dismissMenu();
                Natives.graphhours(period);
                act.requestRender();
                });
            b.setText(act.getString(R.string.graphhours,period));
            b.setContentDescription(b.getText());
            periods[i]=b;
            }

        actions=row();
        button(actions,R.string.graphjournal,R.drawable.graph_book,wide,!wide,1,this::showList);
        button(actions,R.string.graphstats,R.drawable.graph_chart,wide,!wide,1,this::statistics);
        var add=button(actions,R.string.graphentry,R.drawable.graph_add,wide,false,wide?1.45f:1.55f,this::addEntry);
        add.setBackground(surface(accent,17));
        add.setTextColor(dark?0xff032c27:Color.WHITE);
        androidx.core.graphics.drawable.DrawableCompat.setTint(add.getCompoundDrawablesRelative()[0],
                add.getCurrentTextColor());
        if(shown!=null)
            display();
        else
            clearReading();
        }

    @Override protected void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        if(title!=null)
            rebuild();
        requestLayout();
        }

    private static void measure(View child,int w,int h) {
        child.measure(MeasureSpec.makeMeasureSpec(w,MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(h,MeasureSpec.EXACTLY));
        }

    private int left,top,right,bottom,rail;
    @Override protected void onMeasure(int ws,int hs) {
        int w=MeasureSpec.getSize(ws),h=MeasureSpec.getSize(hs);
        setMeasuredDimension(w,h);
        fullWidth=w;
        fullHeight=h;
        left=systembarLeft;
        right=w-systembarRight;
        top=systembarTop;
        bottom=h-systembarBottom;
        int width=right-left,height=bottom-top;
        boolean landscape=width>height;
        rail=Math.min(dp(248),Math.max(dp(192),width/3));
        boolean small=height<dp(660);
        // Keep the original long-axis portrait transform and very small
        // multi-window surfaces intact. Never turn a landscape GL surface
        // into a portrait one by subtracting a side panel.
        framed=enabled&&!other&&(landscape?
                height>=dp(256)&&width-rail>=Math.max(dp(306),height-dp(104)):
                (act.portraitMode()||graphUsesCurrentOrientationAsLandscape)&&
                        width>=dp(284)&&height>=dp(510));
        // Give the native menu the whole screen on short plots.
        if(menu&&(landscape||height<dp(768)))
            framed=false;
        if(!framed) {
            for(int i=1;i<getChildCount();i++)
                getChildAt(i).setVisibility(GONE);
            measure(plot,w,h);
            return;
            }
        if(title==null||wide!=landscape||compact!=small) {
            wide=landscape;
            compact=small;
            rebuild();
            }
        for(int i=1;i<getChildCount();i++)
            getChildAt(i).setVisibility(VISIBLE);
        int xpad=dp(12);
        int panelWidth=wide?rail:width;
        int graphWidth=wide?width-rail:width;
        measure(title,panelWidth-dp(8),dp(48));
        measure(actions,panelWidth-2*xpad,dp(52));
        int readHeight=wide?Math.min(dp(140),height-dp(120)):dp(compact?92:146);
        measure(reading,panelWidth,number==null?dp(60):readHeight);
        measure(tools,graphWidth-2*xpad,dp(48));
        measure(ranges,graphWidth-2*xpad,dp(50));
        int graphHeight=height-dp(110);
        if(!wide)
            graphHeight-=dp(116)+reading.getMeasuredHeight();
        measure(plot,graphWidth,graphHeight);
        }

    private static int place(View v,int x,int y) {
        final int bottom=y+v.getMeasuredHeight();
        v.layout(x,y,x+v.getMeasuredWidth(),bottom);
        return bottom;
        }
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b) {
        if(!framed) {
            place(plot,0,0);
            return;
            }
        int afterTitle=place(title,left+dp(4),top);
        int y=wide?(top+bottom-reading.getMeasuredHeight())/2:afterTitle;
        int below=place(reading,left,y);
        int x=wide?left+rail:left;
        y=place(tools,x+dp(12),wide?top:below);
        y=place(plot,x,y);
        place(ranges,x+dp(12),y+dp(6));
        place(actions,left+dp(12),bottom-dp(60));
        }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        // Handler delays stop during deep sleep. Recheck the timestamp on return.
        if(visibility==VISIBLE&&reading!=null&&shown!=null&&
                shown[EXPIRES]<=System.currentTimeMillis())
            clearReading();
        }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(expire);
        super.onDetachedFromWindow();
        }
    }
