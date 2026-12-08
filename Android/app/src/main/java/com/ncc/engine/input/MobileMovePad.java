package com.ncc.engine.input;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.view.MotionEvent;
import android.view.View;
/** Touch joystick overlay for a native game surface. */
public final class MobileMovePad extends View {
 public interface Listener { void onMove(float horizontal,float forward); void onRelease(); }
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private Listener listener; private float cx,cy,kx,ky,radius;
 public MobileMovePad(Context context){super(context);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
 public void setListener(Listener value){listener=value;}
 @Override protected void onSizeChanged(int w,int h,int ow,int oh){radius=Math.min(w,h)*.36f;cx=w*.5f;cy=h*.5f;kx=cx;ky=cy;}
 @Override protected void onDraw(Canvas c){super.onDraw(c);paint.setStyle(Paint.Style.FILL);paint.setColor(Color.argb(90,20,25,32));c.drawCircle(cx,cy,radius,paint);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3);paint.setColor(Color.argb(145,210,220,230));c.drawCircle(cx,cy,radius,paint);paint.setStyle(Paint.Style.FILL);paint.setColor(Color.argb(190,235,240,245));c.drawCircle(kx,ky,radius*.38f,paint);}
 @Override public boolean onTouchEvent(MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:case MotionEvent.ACTION_MOVE:float dx=e.getX()-cx,dy=e.getY()-cy,len=(float)Math.sqrt(dx*dx+dy*dy);if(len>radius&&len>0){dx=dx/len*radius;dy=dy/len*radius;}kx=cx+dx;ky=cy+dy;invalidate();if(listener!=null)listener.onMove(dx/radius,-dy/radius);return true;case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:kx=cx;ky=cy;invalidate();if(listener!=null)listener.onRelease();return true;default:return true;}}
}