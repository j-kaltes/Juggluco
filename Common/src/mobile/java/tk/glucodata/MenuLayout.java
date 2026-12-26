// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ViewGroup;

/* Keep the same four menus in reading order. Measure after the system bars
 * have been taken out by the enclosing ScrollView. */
public class MenuLayout extends ViewGroup {
    private static final int DISPLAY=2;
    private int columns;
    private final int gap;

    public MenuLayout(Context context,AttributeSet attrs) {
        super(context,attrs);
        gap=Math.round(8*getResources().getDisplayMetrics().density);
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
        final int minheight=(MeasureSpec.getMode(heightSpec)==MeasureSpec.EXACTLY)?
                (MeasureSpec.getSize(heightSpec)-gap*(rows+1))/rows:0;
        int height=gap;
        for(int start=0;start<getChildCount();start+=columns) {
            // Reserve room for the second check box on the Display menu.
            final int extra=columns>1&&start<=DISPLAY&&start+columns>DISPLAY?
                    Math.round((columns==2?60:44)*density):0;
            final int normal=(space-extra)/columns;
            int rowheight=minheight;
            for(int i=start;i<start+columns;i++) {
                var child=getChildAt(i);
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
            height+=rowheight+gap;
            }
        setMeasuredDimension(width,resolveSize(height,heightSpec));
        }

    @Override
    protected void onLayout(boolean changed,int l,int t,int r,int b) {
        int left=gap,top=gap;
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
