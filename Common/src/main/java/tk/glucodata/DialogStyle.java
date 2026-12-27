// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ScrollView;
import tk.glucodata.settings.FormLayout;

import static android.view.ViewGroup.LayoutParams.*;
import static tk.glucodata.MainActivity.*;
import static tk.glucodata.util.getColorFromTheme;

public final class DialogStyle {
    private DialogStyle() {}

    public static void action(Button button) {
        int color=getColorFromTheme(button.getContext(),R.attr.colorMenuActionText);
        // A custom theme already supplies the button shape and text colors.
        if(button.getTextColors().getDefaultColor()==color)
            return;
        int left=button.getPaddingLeft(),right=button.getPaddingRight();
        int top=button.getPaddingTop(),bottom=button.getPaddingBottom();
        button.setBackgroundResource(R.drawable.menu_action);
        button.setPadding(left,top,right,bottom);
        button.setTextColor(color);
        }

    // A chevron opens a screen. A switch changes a preference here.
    public static void link(Button... buttons) {
        for(Button button:buttons) {
            if(button==null)
                continue;
            var arrow=button.getContext().getDrawable(R.drawable.form_next).mutate();
            arrow.setTint(button.getCurrentTextColor());
            arrow.setAlpha(175);
            button.setCompoundDrawablesRelativeWithIntrinsicBounds(null,null,arrow,null);
            button.setCompoundDrawablePadding(GlucoseCurve.dpToPx(4));
            button.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            }
        }

    public static void switches(CheckBox... boxes) {
        int pad=GlucoseCurve.dpToPx(10);
        for(CheckBox box:boxes) {
            if(box==null)
                continue;
            box.setButtonDrawable((android.graphics.drawable.Drawable)null);
            box.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            box.setCompoundDrawablesRelativeWithIntrinsicBounds(0,0,R.drawable.form_switch,0);
            box.setCompoundDrawablePadding(pad);
            box.setPaddingRelative(pad,pad/2,pad,pad/2);
            }
        }

    static void action(ImageButton button) {
        int pad=GlucoseCurve.dpToPx(8);
        button.setBackgroundResource(R.drawable.menu_action);
        button.setColorFilter(getColorFromTheme(button.getContext(),R.attr.colorMenuActionText));
        button.setPadding(pad,pad,pad,pad);
        button.setMinimumHeight(GlucoseCurve.dpToPx(48));
        Layout.getMargins(button).width=GlucoseCurve.dpToPx(64);
        }

    public static Layout receivers(Context context,Placer placer,Object[]... rows) {
        if(Applic.isWearable)
            return new Layout(context,placer,rows);
        return new Panel(context,placer,394,false,rows);
        }

    // Both the editor and its keyboard use physical X and Y coordinates.
    static FrameLayout.LayoutParams positioned() {
        return new FrameLayout.LayoutParams(WRAP_CONTENT,WRAP_CONTENT,Gravity.LEFT|Gravity.TOP);
        }

    static int keywidth(Context context,float density) {
        final int width=GlucoseCurve.getwidth()-systembarLeft-systembarRight;
        if(GlucoseCurve.isLandscape(context))
            return Math.round((width<600*density?56:72)*density);
        return Math.max(Math.round(48*density),Math.min(Math.round(104*density),
                (width-Math.round(48*density))/3));
        }

    static int keyheight(Context context,float density) {
        return Math.round((!GlucoseCurve.isLandscape(context)&&GlucoseCurve.getheight()>=700*density?56:48)*density);
        }

    static class Keys extends Layout {
        Keys(Context context,Placer placer,Object[]... rows) {
            super(context,placer,rows);
            final float density=getResources().getDisplayMetrics().density;
            int pad=Math.round(8*density);
            setBackgroundResource(R.drawable.dialogbackground);
            setPadding(pad,pad,pad,pad);
            for(int i=0;i<getChildCount();i++) {
                var button=(Button)getChildAt(i);
                button.setMinimumWidth(0);
                button.setMinWidth(0);
                button.setPadding(pad,pad/2,pad,pad/2);
                button.setTextSize(19);
                if(button.getTextSize()>26*density)
                    button.setTextSize(TypedValue.COMPLEX_UNIT_PX,26*density);
                }
            }

        @Override protected void onMeasure(int widthSpec,int heightSpec) {
            final float density=getResources().getDisplayMetrics().density;
            final int width=keywidth(getContext(),density),height=keyheight(getContext(),density);
            for(int i=0;i<getChildCount();i++) {
                var params=getChildAt(i).getLayoutParams();
                params.width=width;
                params.height=height;
                }
            super.onMeasure(widthSpec,heightSpec);
            }
        }

    // Keep the original Layout and placer on the outside. Only the rows
    // scroll, so the keypad stays in place when the font or window changes.
    static class Panel extends Layout {
        private final Layout form;
        private final int pad,maxwidth;
        private final boolean editor;
        private final float density;

        Panel(Context context,Placer placer,int width,boolean editor,Object[]... rows) {
            super(context,placer,new ScrollView[]{new ScrollView(context)});
            this.editor=editor;
            density=getResources().getDisplayMetrics().density;
            maxwidth=Math.round(width*density);
            pad=Math.round(8*density);
            setBackgroundResource(R.drawable.dialogbackground);
            setPadding(pad,pad,pad,pad);
            form=FormLayout.dialog(context,rows);
            ScrollView scroll=(ScrollView)getChildAt(0);
            scroll.setLayoutParams(new MarginLayoutParams(MATCH_PARENT,WRAP_CONTENT));
            scroll.addView(form,MATCH_PARENT,WRAP_CONTENT);
            }

        @Override public Layout portraitLayout(Object[]... rows) {
            form.portraitLayout(rows);
            return this;
            }

        @Override protected void onMeasure(int widthSpec,int heightSpec) {
            int width=GlucoseCurve.getwidth()-systembarLeft-systembarRight-2*pad;
            int height=GlucoseCurve.getheight()-systembarTop-systembarBottom-2*pad;
            if(editor&&!NumberView.smallScreen) {
                if(GlucoseCurve.isLandscape(getContext())) {
                    // The keypad is centred in the right half unless it hits
                    // the screen edge. Leave room for it at both positions.
                    int keys=3*keywidth(getContext(),density)+2*pad;
                    width=Math.min(width-keys,3*width/4-keys/2);
                    }
                else
                    height-=4*keyheight(getContext(),density)+2*pad;
                }
            final int available=width;
            width=Math.max(1,Math.min(width,Math.min(maxwidth,MeasureSpec.getSize(widthSpec))));
            height=Math.max(1,Math.min(height,MeasureSpec.getSize(heightSpec)));
            super.onMeasure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height,MeasureSpec.AT_MOST));
            if(editor) {
                setX(Math.max(systembarLeft+pad,Math.min(getX(),systembarLeft+pad+available-getMeasuredWidth())));
                setY(Math.max(systembarTop+pad,Math.min(getY(),systembarTop+pad+height-getMeasuredHeight())));
                }
            }
        }
    }
