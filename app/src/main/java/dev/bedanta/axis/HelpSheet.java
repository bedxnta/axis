package dev.bedanta.axis;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Rect;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;

/** Keep the handle usable even when the help text has scrolled. */
final class HelpSheet extends Dialog {
    private final int slop;
    private final float density;
    private final Rect bounds=new Rect();
    private final LinearLayout panel;
    final ScrollView scroll;
    private final View handle;
    private float startX,startY;
    private long startTime;
    private boolean tracking,dragging,closing;

    final SheetContent content;
    HelpSheet(Context context,SheetContent content){
        super(context);
        this.content=content;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        density=context.getResources().getDisplayMetrics().density;
        slop=ViewConfiguration.get(context).getScaledTouchSlop();
        panel=new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        FrameLayout grip=new FrameLayout(context);
        handle=grip;
        View bar=new View(context);
        android.graphics.drawable.GradientDrawable shape=new android.graphics.drawable.GradientDrawable();
        shape.setColor(0xff858585);shape.setCornerRadius(3*density);
        bar.setBackground(shape);
        grip.addView(bar,new FrameLayout.LayoutParams(dp(40),dp(4),Gravity.CENTER));
        panel.addView(grip,-1,dp(36));
        scroll=new ScrollView(context);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        panel.addView(scroll,-1,-2);
        setContentView(panel);
    }
    private int dp(int n){return Math.round(density*n);}
    void background(android.graphics.drawable.Drawable shape){
        panel.setBackground(shape);
        panel.setClipToOutline(true);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
    }
    private void finishDrag(boolean close){
        tracking=dragging=false;
        closing=close;
        ViewPropertyAnimator a=panel.animate().translationY(close?panel.getHeight():0)
            .setInterpolator(new DecelerateInterpolator()).setDuration(close?170:190);
        if(close)a.withEndAction(()->{
            if(isShowing()){
                getWindow().setWindowAnimations(0);
                dismiss();
            }
        });
        a.start();
    }
    @Override public boolean dispatchTouchEvent(MotionEvent e){
        if(closing)return true;
        int action=e.getActionMasked();
        float x=e.getRawX(),y=e.getRawY();
        if(action==MotionEvent.ACTION_DOWN){
            panel.animate().cancel();
            startX=x;startY=y-panel.getTranslationY();startTime=e.getEventTime();
            dragging=panel.getTranslationY()>0;
            boolean grip=handle.getGlobalVisibleRect(bounds)&&e.getY()<handle.getHeight()+panel.getTop();
            tracking=grip||!scroll.canScrollVertically(-1);
            if(dragging)return true;
            return super.dispatchTouchEvent(e)||tracking;
        }
        if(!dragging&&tracking){
            float dx=Math.abs(x-startX),dy=y-startY;
            if(action==MotionEvent.ACTION_POINTER_DOWN||dx>slop&&dx>=Math.abs(dy)||dy < -slop)tracking=false;
            if(tracking&&action==MotionEvent.ACTION_MOVE&&dy>slop&&dy>dx){
                MotionEvent cancel=MotionEvent.obtain(e);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(cancel);
                cancel.recycle();
                dragging=true;
            }
        }
        if(dragging){
            float travel=Math.max(0,y-startY);
            panel.setTranslationY(travel);
            if(action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN){
                finishDrag(false);
            }else if(action==MotionEvent.ACTION_UP){
                float speed=travel*1000/Math.max(1,e.getEventTime()-startTime);
                finishDrag(travel>=Math.min(dp(124),panel.getHeight()*.24f)
                    ||(travel>=dp(36)&&speed>dp(650)));
            }
            return true;
        }
        return super.dispatchTouchEvent(e);
    }
}
