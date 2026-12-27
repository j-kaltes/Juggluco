// SPDX-License-Identifier: GPL-3.0-or-later
package tk.glucodata.settings;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import androidx.core.graphics.ColorUtils;
import tk.glucodata.CheckDirectionBox;
import tk.glucodata.DialogStyle;
import tk.glucodata.R;

import static tk.glucodata.util.getColorFromTheme;

/* A receiver list or a configuration dialog owns the checked state.
 * Keep using its CheckDirectionBox, but present a button with the saved state. */
public final class ConnectionButton extends CheckDirectionBox {
    private final String active,inactive;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int pad,badgewidth,highlight,foreground,muted;

    ConnectionButton(Context context) {
        super(context,null,android.R.attr.buttonStyle);
        setButtonDrawable((Drawable)null);
        DialogStyle.link(this);
        active=getResources().getString(R.string.link_active);
        inactive=getResources().getString(R.string.link_inactive);
        final int background=getColorFromTheme(context,R.attr.colorButtonBackground);
        final int text=getCurrentTextColor();
        final int action=getColorFromTheme(context,R.attr.colorMenuAction);
        // Some themes use the same color for actions and ordinary buttons.
        highlight=action==background?text:action;
        int label=action==background?background:getColorFromTheme(context,R.attr.colorMenuActionText);
        if(ColorUtils.calculateContrast(label,highlight)<4.5)
            label=ColorUtils.calculateLuminance(highlight)>.18?Color.BLACK:Color.WHITE;
        foreground=label;
        int shade=ColorUtils.blendARGB(background,text,.10f);
        if(ColorUtils.calculateContrast(text,shade)<4.5)
            shade=ColorUtils.blendARGB(background,ColorUtils.calculateLuminance(text)>.5?Color.BLACK:Color.WHITE,.30f);
        muted=shade;
        pad=Math.round(6*getResources().getDisplayMetrics().density);
        paint.setTextSize(.86f*getTextSize());
        paint.setTypeface(getTypeface());
        paint.setTextAlign(Paint.Align.CENTER);
        badgewidth=3*pad+(int)Math.ceil(Math.max(paint.measureText(active),paint.measureText(inactive)));
        setCompoundDrawablePadding(badgewidth+2*pad);
        }

    public ConnectionButton(Context context,int name,boolean checked) {
        this(context);
        setText(name);
        setChecked(checked);
        }

    private String status() {
        return isChecked()?active:inactive;
        }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        final int left=getLayoutDirection()==LAYOUT_DIRECTION_RTL?
                getCompoundPaddingLeft()-badgewidth-pad:getWidth()-getCompoundPaddingRight()+pad;
        final float mid=getHeight()*.5f;
        final float radius=(paint.descent()-paint.ascent()+pad)*.5f;
        paint.setColor(isChecked()?highlight:muted);
        if(!isEnabled())
            paint.setAlpha(115);
        canvas.drawRoundRect(left,mid-radius,left+badgewidth,mid+radius,radius,radius,paint);
        paint.setColor(isChecked()?foreground:getCurrentTextColor());
        if(!isEnabled())
            paint.setAlpha(165);
        canvas.drawText(status(),left+badgewidth*.5f,mid-(paint.ascent()+paint.descent())*.5f,paint);
        }

    @Override public CharSequence getAccessibilityClassName() {
        return Button.class.getName();
        }

    @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName(Button.class.getName());
        info.setCheckable(false);
        info.setChecked(false);
        if(Build.VERSION.SDK_INT>=30)
            info.setStateDescription(status());
        else
            info.setContentDescription(getText()+" · "+status());
        }
    }
