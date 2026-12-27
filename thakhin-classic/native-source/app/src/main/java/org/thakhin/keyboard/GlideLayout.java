package org.thakhin.keyboard;
import android.content.Context;
import android.graphics.Rect;
import android.view.*;
import android.widget.LinearLayout;
import java.util.ArrayList;
/** Intercepts only an English letter-to-letter drag; ordinary taps stay with Buttons. */
final class GlideLayout extends LinearLayout{
    interface Listener{void word(String path);}
    private final Listener listener;private final ArrayList<View> keys=new ArrayList<>();private final StringBuilder path=new StringBuilder();private final Rect rect=new Rect();private float downX,downY;private boolean armed,dragging;
    GlideLayout(Context c,Listener l){super(c);listener=l;}
    void register(View v,String letter){v.setTag(letter);keys.add(v);}
    private String at(float x,float y){for(View v:keys){v.getDrawingRect(rect);offsetDescendantRectToMyCoords(v,rect);if(rect.contains((int)x,(int)y))return (String)v.getTag();}return "";}
    private void append(float x,float y){String k=at(x,y);if(!k.isEmpty()&&path.length()<64&&(path.length()==0||path.charAt(path.length()-1)!=k.charAt(0)))path.append(k);}
    private void track(MotionEvent e){for(int i=0;i<e.getHistorySize();i++)append(e.getHistoricalX(i),e.getHistoricalY(i));append(e.getX(),e.getY());}
    private void reset(){path.setLength(0);armed=dragging=false;}
    @Override public boolean onInterceptTouchEvent(MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:reset();downX=e.getX();downY=e.getY();append(downX,downY);armed=path.length()>0;return false;
            case MotionEvent.ACTION_MOVE:if(!armed)return false;track(e);float limit=12*getResources().getDisplayMetrics().density;if(path.length()>=2&&Math.hypot(e.getX()-downX,e.getY()-downY)>limit){dragging=true;return true;}return false;
            case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_POINTER_DOWN:reset();return false;
            default:return false;
        }
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        if(!dragging)return super.onTouchEvent(e);
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_MOVE:track(e);break;
            case MotionEvent.ACTION_UP:track(e);String word=path.toString();reset();if(word.length()>=2)listener.word(word);break;
            case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_POINTER_DOWN:reset();break;
        }return true;
    }
}
