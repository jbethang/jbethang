package org.thakhin.keyboard;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.Button;

/** Compact native waveform and simple globe outline. */
final class IconKey extends Button {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final boolean globe;private int ink;private int state;
    IconKey(Context ctx,boolean globe,int color){super(ctx);this.globe=globe;ink=color;setText("");}
    void setVoiceState(int state){this.state=state;invalidate();}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float cx=getWidth()/2f,cy=getHeight()/2f;float density=getResources().getDisplayMetrics().density;float r=Math.min(Math.min(getWidth(),getHeight())*.24f,10*density);p.setColor(state==1?0xffdc5a51:state==2?0xffcf9b3b:ink);p.setStrokeWidth(Math.max(1.5f,1.6f*density));p.setStrokeCap(Paint.Cap.ROUND);p.setStyle(Paint.Style.STROKE);
        if(globe){c.drawCircle(cx,cy,r,p);c.drawOval(cx-r*.52f,cy-r,cx+r*.52f,cy+r,p);c.drawLine(cx-r,cy,cx+r,cy,p);c.drawLine(cx,cy-r,cx,cy+r,p);}
        else {for(int j=-2;j<=2;j++){float b=r*(.32f+(2-Math.abs(j))*.25f);c.drawLine(cx+j*r*.48f,cy-b,cx+j*r*.48f,cy+b,p);}}
        p.setStyle(Paint.Style.FILL);
    }
}
