package org.thakhin.keyboard;

import android.graphics.*;

// Original football fan monogram, not an official club crest.
final class FanBadge {
    static void draw(Canvas c,ThemePalette theme,float x,float y,float w,float h,Paint paint){
        String code=theme.fanCode(); if(code.isEmpty()||w<32||h<12)return;
        c.save(); c.translate(x+w/2,y+h/2);
        float unit=Math.min(h/32f,w/150f);c.scale(unit,unit);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(theme.enter);c.drawRoundRect(-68,-11,-41,11,6,6,p);
        p.setColor(theme.enterInk);p.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));p.setTextSize(9);p.setTextAlign(Paint.Align.CENTER);
        c.drawText(code,-54.5f,3.1f,p);
        String name=theme.name.toUpperCase(java.util.Locale.ROOT);
        p.setColor(theme.ink);p.setTextSize(11);float width=p.measureText(name);if(width>100)p.setTextSize(11*100/width);
        c.drawText(name,12.5f,3.4f,p);c.restore();
    }
}
