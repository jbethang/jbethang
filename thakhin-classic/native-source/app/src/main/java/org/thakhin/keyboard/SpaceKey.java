package org.thakhin.keyboard;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.Button;
final class SpaceKey extends Button {
    private final ThemePalette palette;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    SpaceKey(Context c,ThemePalette palette){super(c);this.palette=palette;}
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);FanBadge.draw(canvas,palette,0,0,getWidth(),getHeight(),p);}
}
