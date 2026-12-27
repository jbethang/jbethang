package org.thakhin.keyboard;
import android.content.Context;
import android.graphics.*;
import android.widget.Button;
/** Draw the visible Myanmar glyph, rather than sizing by the font's full line metrics. */
final class GlyphKey extends Button{
    private final Paint glyph=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
    private final Rect bounds=new Rect();
    private final String label;private final int sp;
    GlyphKey(Context c,String label,Typeface font,int color,int sp){super(c);this.label=label;this.sp=sp;glyph.setTypeface(font==null?Typeface.DEFAULT:font);glyph.setColor(color);glyph.setTextAlign(Paint.Align.LEFT);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float density=getResources().getDisplayMetrics().density;
        float size=sp*getResources().getDisplayMetrics().scaledDensity;glyph.setTextSize(size);
        glyph.getTextBounds(label,0,label.length(),bounds);
        float w=Math.max(glyph.measureText(label),bounds.width()),h=Math.max(1,bounds.height());
        float fit=Math.min(1f,Math.min((getWidth()-4*density)/Math.max(1,w),(getHeight()-5*density)/h));
        glyph.setTextSize(size*Math.max(.1f,fit));glyph.getTextBounds(label,0,label.length(),bounds);
        float x=(getWidth()-bounds.width())/2f-bounds.left,y=(getHeight()-bounds.height())/2f-bounds.top;
        c.drawText(label,x,y,glyph);
    }
}
