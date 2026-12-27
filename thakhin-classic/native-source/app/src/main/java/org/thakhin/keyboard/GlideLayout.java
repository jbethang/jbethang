package org.thakhin.keyboard;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.widget.LinearLayout;
import java.util.*;
/** Local gesture trace for English and Myanmar key tokens. A normal tap/long press stays with its key. */
final class GlideLayout extends LinearLayout{
    interface Listener{void word(List<String> path);}
    private final Listener listener;private final ArrayList<View> keys=new ArrayList<>();private final ArrayList<String> path=new ArrayList<>();private final ArrayList<PointF> trace=new ArrayList<>();private final Rect rect=new Rect();private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private float downX,downY;private boolean armed,dragging;
    GlideLayout(Context c,int color,Listener l){super(c);listener=l;paint.setColor((color&0x00ffffff)|0x99000000);paint.setStrokeWidth(6*c.getResources().getDisplayMetrics().density);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);paint.setStyle(Paint.Style.STROKE);}
    void register(View v,String letter){v.setTag(letter);keys.add(v);}
    private String at(float x,float y){for(View v:keys){v.getDrawingRect(rect);offsetDescendantRectToMyCoords(v,rect);if(rect.contains((int)x,(int)y))return (String)v.getTag();}return "";}
    private void append(float x,float y){String k=at(x,y);if(!k.isEmpty()&&path.size()<64&&(path.isEmpty()||!path.get(path.size()-1).equals(k)))path.add(k);
        if(trace.isEmpty()||Math.hypot(x-trace.get(trace.size()-1).x,y-trace.get(trace.size()-1).y)>1.5){if(trace.size()>=90)trace.remove(0);trace.add(new PointF(x,y));}}
    private void track(MotionEvent e){for(int i=0;i<e.getHistorySize();i++)append(e.getHistoricalX(i),e.getHistoricalY(i));append(e.getX(),e.getY());if(dragging)invalidate();}
    private void reset(){path.clear();trace.clear();armed=dragging=false;invalidate();}
    @Override protected void dispatchDraw(Canvas c){super.dispatchDraw(c);if(dragging&&trace.size()>1){Path p=new Path();p.moveTo(trace.get(0).x,trace.get(0).y);for(int i=1;i<trace.size();i++)p.lineTo(trace.get(i).x,trace.get(i).y);c.drawPath(p,paint);}}
    @Override public boolean onInterceptTouchEvent(MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:reset();downX=e.getX();downY=e.getY();append(downX,downY);armed=!path.isEmpty();return false;
            case MotionEvent.ACTION_MOVE:if(!armed)return false;if(path.size()==1&&e.getEventTime()-e.getDownTime()>ViewConfiguration.getLongPressTimeout()){armed=false;return false;}track(e);float limit=12*getResources().getDisplayMetrics().density;if(path.size()>=2&&Math.hypot(e.getX()-downX,e.getY()-downY)>limit){dragging=true;invalidate();return true;}return false;
            case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_POINTER_DOWN:reset();return false;
            default:return false;
        }
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        if(!dragging)return super.onTouchEvent(e);
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_MOVE:track(e);break;
            case MotionEvent.ACTION_UP:track(e);List<String> word=new ArrayList<>(path);reset();if(word.size()>=2)listener.word(word);break;
            case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_POINTER_DOWN:reset();break;
        }return true;
    }
}
