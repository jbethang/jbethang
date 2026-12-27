package org.thakhin.keyboard;
import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Lightweight original vector patterns; no copied theme artwork or network assets. */
final class ThemeArt {
    private ThemeArt(){}
    static void backdrop(Canvas c,ThemePalette p,float w,float h,Paint a){
        a.setStyle(Paint.Style.FILL);a.setShader(new LinearGradient(0,0,w,h,p.bg,p.endBg,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,a);a.setShader(null);
        if(p.pattern==0)return;
        int color=(p.accent&0x00ffffff)|0x30000000;a.setColor(color);a.setStrokeWidth(1.5f);
        if(p.pattern==1){a.setStyle(Paint.Style.STROKE);float step=Math.max(18,w/14);for(float x=-step;x<w+step;x+=step)for(float y=-step;y<h+step;y+=step){Path d=new Path();d.moveTo(x,y-step*.45f);d.lineTo(x+step*.42f,y);d.lineTo(x,y+step*.45f);d.lineTo(x-step*.42f,y);d.close();c.drawPath(d,a);}a.setStyle(Paint.Style.FILL);}
        else if(p.pattern==2){for(int i=0;i<38;i++){float x=((i*71+19)%997)/997f*w,y=((i*127+31)%997)/997f*h;a.setColor((p.accent&0xffffff)|(i%5==0?0x90000000:0x35000000));float s=i%5==0?2.4f:1.1f;c.drawRect(x,y,x+s,y+s,a);}a.setColor((p.accent&0xffffff)|0x21000000);c.drawCircle(w*.86f,h*.12f,Math.min(w,h)*.11f,a);}
        else if(p.pattern==3){for(int i=0;i<7;i++){float x=(i+.5f)*w/7;a.setColor((p.accent&0xffffff)|0x70000000);c.drawLine(x,0,x,h*.03f,a);c.drawRoundRect(x-w*.025f,h*.03f,x+w*.025f,h*.12f,5,5,a);}}
        else if(p.pattern==4){for(int i=0;i<8;i++){float x=((i*37+17)%97)/97f*w,y=((i*59+13)%97)/97f*h;float s=Math.max(2,Math.min(w,h)*.025f);a.setColor(color);c.drawCircle(x,y,s,a);c.drawCircle(x-s*1.4f,y-s*1.4f,s*.46f,a);c.drawCircle(x,y-s*2f,s*.46f,a);c.drawCircle(x+s*1.4f,y-s*1.4f,s*.46f,a);}}
        else{for(int i=0;i<8;i++){float x=(i+.5f)*w/8,y=h*.83f;a.setColor(color);c.drawOval(x-5,y-12,x+5,y+1,a);c.drawLine(x,y-1,x,y+9,a);}}
        a.setStyle(Paint.Style.FILL);
    }
    static final class Backdrop extends Drawable{
        private final ThemePalette palette;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        Backdrop(ThemePalette p){palette=p;}
        @Override public void draw(Canvas c){Rect r=getBounds();c.save();c.translate(r.left,r.top);backdrop(c,palette,r.width(),r.height(),paint);c.restore();}
        @Override public void setAlpha(int a){}
        @Override public void setColorFilter(ColorFilter f){}
        @Override public int getOpacity(){return PixelFormat.OPAQUE;}
    }
}
