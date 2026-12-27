// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata.settings;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Spinner;

import androidx.core.view.ViewCompat;

import tk.glucodata.Layout;
import tk.glucodata.Placer;
import tk.glucodata.R;

import static tk.glucodata.Applic.isWearable;
import static tk.glucodata.util.getColorFromTheme;

/* A regular Layout owns the controls, the row order and the portrait switch.
 * On the phone, give the controls in a row equal space, except for numeric
 * fields and controls with an explicit width. */
public final class FormLayout extends Layout {
    private final TextView title;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int pad,minheight;
    private int[] tops=new int[0];
    private int[] starts=new int[0];
    private int[] heights=new int[0];
    private int left,width,field,cell;
    private boolean sections,units;

    private static class Section extends TextView {
        Section(Context context,CharSequence name) {
            super(context);
            int pad=Math.round(4*getResources().getDisplayMetrics().density);
            setPaddingRelative(pad,2*pad,pad,pad);
            setText(name);
            setTextSize(14);
            setTextColor(getColorFromTheme(context,R.attr.colorMenuTitle));
            setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));
            ViewCompat.setAccessibilityHeading(this,true);
            }
        }

    public static View[] section(Context context,int name) {
        return section(context,context.getText(name));
        }

    public static View[] section(Context context,CharSequence name) {
        return new View[]{new Section(context,name)};
        }

    static void ringtones(View... buttons) {
        final int width=Math.round(164*buttons[0].getResources().getDisplayMetrics().density);
        for(View button:buttons)
            getMargins(button).width=width;
        }

    static Layout make(Context context,int name,Placer placer,Object[]... rows) {
        if(isWearable)
            return new Layout(context,placer,rows);
        TextView title=(TextView)View.inflate(context,R.layout.form_heading,null);
        title.setText(name);
        ViewCompat.setAccessibilityHeading(title,true);
        var form=new FormLayout(context,title,placer,rows);
        form.units=name==R.string.settings;
        return form;
        }

    public static Layout dialog(Context context,Object[]... rows) {
        return new FormLayout(context,null,(l,w,h)->new int[]{w,h},rows);
        }

    private static Object[][] withtitle(TextView title,Object[][] rows) {
        if(title==null)
            return rows;
        Object[][] out=new Object[rows.length+1][];
        out[0]=new View[]{title};
        System.arraycopy(rows,0,out,1,rows.length);
        return out;
        }

    private FormLayout(Context context,TextView title,Placer placer,Object[][] rows) {
        super(context,placer,withtitle(title,rows));
        this.title=title;
        float density=getResources().getDisplayMetrics().density;
        pad=Math.round(8*density);
        minheight=Math.round(48*density);
        paint.setColor(getColorFromTheme(context,android.R.attr.textColorPrimary));
        }

    @Override public Layout portraitLayout(Object[]... rows) {
        return super.portraitLayout(withtitle(title,rows));
        }

    static ScrollView scroll(Layout layout) {
        var scroll=new ScrollView(layout.getContext());
        scroll.addView(layout);
        scroll.setFillViewport(true);
        return scroll;
        }

    private int fixedWidth(View view) {
        if(view instanceof EditText edit&&(edit.getInputType()&InputType.TYPE_MASK_CLASS)==InputType.TYPE_CLASS_NUMBER)
            return Math.min(field,width/3);
        final int w=view.getLayoutParams().width;
        return w>0?Math.min(w,width/3):0;
        }

    // Keep a range or a value with its unit together. In a narrow window
    // the label can use a separate line and the controls keep their order.
    private int lineEnd(int start,int count) {
        int row=getviewrow(getChildAt(start));
        int end=start,space=width,flex=0,radios=0;
        boolean spinner=false;
        int needed=cell;
        // Put the units beside the heading only when both fit on one line.
        if(start==0&&units&&width>=5*cell)
            ++row;
        while(end<count&&getviewrow(getChildAt(end))<=row) {
            var child=getChildAt(end++);
            if(child.getVisibility()==GONE)
                continue;
            int fixed=fixedWidth(child);
            if(fixed==0)
                ++flex;
            else
                space-=fixed;
            if(child instanceof RadioButton)
                ++radios;
            if(child instanceof Spinner)
                spinner=true;
            if(child instanceof ConnectionButton button)
                needed=Math.max(needed,button.getCompoundPaddingLeft()+button.getCompoundPaddingRight()+field);
            }
        if(end-start<=1||flex==0)
            return end;
        if(getChildAt(start) instanceof ImageButton&&getChildAt(end-1) instanceof ImageButton)
            return end;
        if(title==null&&spinner&&flex>1&&space<2*field*flex)
            return start+1;
        if(radios==2&&width>=3*field)
            return end;
        if(space>=needed*flex)
            return end;
        if(flex==1||radios==2) {
            if(fixedWidth(getChildAt(start))==0&&!(getChildAt(start) instanceof RadioButton))
                return start+1;
            return end-1;
            }
        return start+Math.max(1,(end-start)/2);
        }

    private void radioLayout(RadioGroup group,int w) {
        boolean across=w>=4*cell;
        if(across==(group.getOrientation()==RadioGroup.HORIZONTAL))
            return;
        group.setOrientation(across?RadioGroup.HORIZONTAL:RadioGroup.VERTICAL);
        for(int i=0;i<group.getChildCount();i++)
            group.getChildAt(i).setLayoutParams(new RadioGroup.LayoutParams(
                    across?0:LayoutParams.MATCH_PARENT,LayoutParams.WRAP_CONTENT,across?1:0));
        }

    @Override protected void onMeasure(int widthSpec,int heightSpec) {
        super.onMeasure(widthSpec,heightSpec);
        final var res=getResources();
        final float scale=res.getDisplayMetrics().density*Math.max(1,res.getConfiguration().fontScale);
        field=Math.round(76*scale);
        cell=Math.round((title==null?108:132)*scale);
        final int inset=title==null?0:Math.max(pad,getPaddingLeft());
        final int available=getMeasuredWidth()-inset-getPaddingRight();
        width=title==null?available:Math.max(0,Math.min(available,112*pad)-2*pad);
        left=inset+(available-width)/2;
        int n=getChildCount();
        if(tops.length<n) {
            tops=new int[n];
            starts=new int[n];
            heights=new int[n];
            }
        int top=getPaddingTop(),lines=0;
        sections=false;
        for(int start=0;start<n;) {
            final int end=lineEnd(start,n);
            int flex=0,space=width,fields=0;
            for(int i=start;i<end;i++) {
                var child=getChildAt(i);
                if(child.getVisibility()==GONE)
                    continue;
                if(child instanceof EditText)
                    ++fields;
                int fixed=fixedWidth(child);
                if(fixed==0)
                    ++flex;
                else
                    space-=fixed;
                }
            int height=0,x=left;
            for(int i=start;i<end;i++) {
                var child=getChildAt(i);
                if(child.getVisibility()==GONE)
                    continue;
                int w=fixedWidth(child);
                if(end==start+1)
                    w=width;
                else if(w==0)
                    w=Math.max(0,space/flex);
                else if(fields==2&&flex==0&&child instanceof EditText)
                    w+=space/2;
                if(child instanceof RadioGroup group)
                    radioLayout(group,w);
                // In portrait the alarm value and ringtone occupy a row of
                // their own. Keep the ringtone at the outer edge in both directions.
                if(flex==0&&space>0&&i>start&&
                        (child instanceof Button||getChildAt(i-1) instanceof Button))
                    x+=space;
                starts[i]=x;
                x+=w;
                child.measure(MeasureSpec.makeMeasureSpec(w,MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
                if((child instanceof Button||child instanceof EditText||child instanceof Spinner)
                        &&child.getMeasuredHeight()<minheight)
                    child.measure(MeasureSpec.makeMeasureSpec(w,MeasureSpec.EXACTLY),
                            MeasureSpec.makeMeasureSpec(minheight,MeasureSpec.EXACTLY));
                height=Math.max(height,child.getMeasuredHeight());
                }
            if(height>0) {
                ++lines;
                if(getChildAt(start) instanceof Section) {
                    sections=true;
                    height=Math.max(height,4*pad);
                    }
                else
                    height=Math.max(height,start==0&&title!=null?5*pad:minheight);
                }
            if(end==n&&title!=null)
                top+=pad;
            for(int i=start;i<end;i++) {
                tops[i]=top;
                heights[i]=height;
                }
            if(height>0)
                top+=height;
            start=end;
            }
        final int content=top+getPaddingBottom();
        final int height=resolveSize(content,heightSpec);
        if(lines>0&&height>content) {
            // Use some of the spare height in a tall viewport for spacing.
            final int extra=Math.min(pad,(height-content)/lines);
            int offset=0,previous=-1;
            for(int i=0;i<n;i++) {
                if(tops[i]!=previous&&heights[i]>0) {
                    if(previous>=0)
                        offset+=extra;
                    previous=tops[i];
                    }
                tops[i]+=offset;
                if(heights[i]>0)
                    heights[i]+=extra;
                }
            }
        setMeasuredDimension(getMeasuredWidth(),height);
        }

    @Override protected void onLayout(boolean changed,int l,int t,int r,int b) {
        for(int i=0;i<getChildCount();i++) {
            var child=getChildAt(i);
            if(child.getVisibility()==GONE)
                continue;
            int x=starts[i];
            int y=tops[i]+(heights[i]-child.getMeasuredHeight())/2;
            child.layout(x,y,x+child.getMeasuredWidth(),y+child.getMeasuredHeight());
            }
        }

    @Override protected void dispatchDraw(Canvas canvas) {
        final int n=getChildCount();
        if(sections) {
            // Draw a common background between successive headings.
            int first=-1;
            for(int i=0;i<=n;i++) {
                if(i<n&&getChildAt(i).getVisibility()==GONE)
                    continue;
                if(i<n&&!(getChildAt(i) instanceof Section)) {
                    if(first<0)
                        first=i;
                    continue;
                    }
                if(first>=0&&first<n&&getChildAt(first)!=title) {
                    int last=i-1;
                    paint.setAlpha(12);
                    canvas.drawRoundRect(left,tops[first],left+width,tops[last]+heights[last],2*pad,2*pad,paint);
                    }
                first=-1;
                }
            }
        else if(title!=null&&n>2) {
            paint.setAlpha(12);
            int bottom=tops[n-1]-pad;
            canvas.drawRoundRect(left-pad,tops[1],left+width+pad,bottom,2*pad,2*pad,paint);
            paint.setAlpha(22);
            for(int i=2;i<n&&tops[i]<bottom;i++)
                if(heights[i]>0&&tops[i]!=tops[i-1]&&getChildAt(i).getLayoutParams().width<=0
                        &&!(getChildAt(i) instanceof EditText))
                    canvas.drawLine(left+pad,tops[i],left+width-pad,tops[i],paint);
            }
        super.dispatchDraw(canvas);
        }
    }
