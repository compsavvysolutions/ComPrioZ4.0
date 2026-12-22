package com.compsavvy.comprioz;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.animation.ValueAnimator;
import android.view.animation.DecelerateInterpolator;

final class ProgressRing extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds=new RectF();
    private final int target;
    private float current;
    private ValueAnimator animation;
    ProgressRing(Context context,int value){super(context);target=Math.max(0,Math.min(100,value));setContentDescription(target+" percent completed");}
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();animation=ValueAnimator.ofFloat(0,target);animation.setDuration(520);animation.setInterpolator(new DecelerateInterpolator());animation.addUpdateListener(a->{current=(Float)a.getAnimatedValue();invalidate();});animation.start();}
    @Override protected void onDetachedFromWindow(){if(animation!=null)animation.cancel();super.onDetachedFromWindow();}
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);
      float size=Math.min(getWidth(),getHeight()), cx=getWidth()/2f,cy=getHeight()/2f,stroke=size*.085f,radius=size*.40f;
      bounds.set(cx-radius,cy-radius,cx+radius,cy+radius);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(stroke);paint.setStrokeCap(Paint.Cap.ROUND);paint.setColor(0xff3b527c);canvas.drawArc(bounds,0,360,false,paint);
      paint.setColor(0xff80a8ff);canvas.drawArc(bounds,-90,360*current/100,false,paint);
      paint.setStyle(Paint.Style.FILL);paint.setColor(Color.WHITE);paint.setTextAlign(Paint.Align.CENTER);paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));paint.setTextSize(size*.235f);canvas.drawText(Math.round(current)+"%",cx,cy-(paint.ascent()+paint.descent())/2,paint);
    }
}
