// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;

import android.content.Context;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.core.view.ViewCompat;

/* Keep the same four menus in reading order. Measure after the system bars
 * have been taken out by the enclosing ScrollView. */
public class MenuLayout extends ViewGroup {
    private static final int DISPLAY=2;
    private int columns,edge,heading;
    private final int gap;

    public MenuLayout(Context context,AttributeSet attrs) {
        super(context,attrs);
        gap=Math.round(8*getResources().getDisplayMetrics().density);
        }

    // Each series can be shown with or without its original values.
    private void label(int id,String name,int type) {
        CheckBox box=findViewById(id);
        String detail=getResources().getString(type);
        var text=new SpannableString(name+"\n"+detail);
        text.setSpan(new StyleSpan(android.graphics.Typeface.BOLD),0,name.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new RelativeSizeSpan(.92f),name.length()+1,text.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        box.setText(text);
        box.setContentDescription(name+" · "+detail);
        }

    private void series(int source,int calibrated) {
        String name=((CheckBox)findViewById(source)).getText().toString();
        label(source,name,R.string.menu_original);
        label(calibrated,name,R.string.calibrated);
        }

    @Override protected void onFinishInflate() {
        super.onFinishInflate();
        heading=((ViewGroup)getChildAt(0)).getChildAt(0).getMinimumHeight();
        for(int i=0;i<getChildCount();i++)
            ViewCompat.setAccessibilityHeading(((ViewGroup)getChildAt(i)).getChildAt(0),true);
        series(R.id.scans,R.id.calibratedscans);
        series(R.id.stream,R.id.calibratedstream);
        series(R.id.history,R.id.calibratedhistory);
        }

    @Override
    protected void onMeasure(int widthSpec,int heightSpec) {
        final int width=MeasureSpec.getSize(widthSpec);
        final var res=getResources();
        final float density=res.getDisplayMetrics().density;
        final float scale=Math.max(1.0f,res.getConfiguration().fontScale);
        columns=width>=600*density*scale?4:(width>=350*density*scale?2:1);
        final int rows=getChildCount()/columns;
        final int space=width-gap*(columns+1);
        // Fit a short viewport by reducing the heading and outside space.
        // Leave the buttons at their normal touch size. Longer text can scroll.
        final int viewport=MeasureSpec.getSize(heightSpec);
        final var first=(ViewGroup)getChildAt(0);
        final int controls=first.getPaddingTop()+first.getPaddingBottom()+
                (first.getChildCount()-1)*first.getChildAt(1).getMinimumHeight();
        final int room=viewport-(rows-1)*gap-rows*controls;
        final int small=Math.round(24*density);
        edge=gap;
        int title=heading;
        if(room>=rows*small+Math.round(4*density)) {
            edge=Math.min(gap,(room-rows*small)/2);
            title=Math.min(heading,(room-2*edge)/rows);
            }
        final int minheight=(MeasureSpec.getMode(heightSpec)==MeasureSpec.EXACTLY)?
                (viewport-2*edge-(rows-1)*gap)/rows:0;
        int height=edge;
        for(int start=0;start<getChildCount();start+=columns) {
            // Reserve room for the second check box on the Display menu.
            final int extra=columns>1&&start<=DISPLAY&&start+columns>DISPLAY?
                    Math.round(58*density):0;
            final int normal=(space-extra)/columns;
            int rowheight=minheight;
            for(int i=start;i<start+columns;i++) {
                var child=(ViewGroup)getChildAt(i);
                var label=(TextView)child.getChildAt(0);
                if(label.getMinimumHeight()!=title) {
                    label.setMinHeight(title);
                    label.setMinimumHeight(title);
                    }
                int w=normal+(i==DISPLAY?extra:0);
                child.measure(MeasureSpec.makeMeasureSpec(Math.max(0,w),MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
                rowheight=Math.max(rowheight,child.getMeasuredHeight());
                }
            for(int i=start;i<start+columns;i++) {
                var child=getChildAt(i);
                child.measure(MeasureSpec.makeMeasureSpec(child.getMeasuredWidth(),MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(rowheight,MeasureSpec.EXACTLY));
                }
            height+=rowheight+(start+columns==getChildCount()?edge:gap);
            }
        setMeasuredDimension(width,resolveSize(height,heightSpec));
        }

    @Override
    protected void onLayout(boolean changed,int l,int t,int r,int b) {
        int left=gap,top=edge;
        for(int i=0;i<getChildCount();i++) {
            var child=getChildAt(i);
            final int right=left+child.getMeasuredWidth(),bottom=top+child.getMeasuredHeight();
            child.layout(left,top,right,bottom);
            if((i+1)%columns==0) {
                top=bottom+gap;
                left=gap;
                }
            else
                left=right+gap;
            }
        }
    }
