package org.thakhin.keyboard;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.Button;
final class SpaceKey extends Button {
    private final ThemePalette palette;private final android.graphics.Bitmap logo;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    SpaceKey(Context c,ThemePalette palette,android.graphics.Bitmap logo){super(c);this.palette=palette;this.logo=logo;}
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);if(logo!=null)LogoStore.draw(canvas,logo,0,0,getWidth(),getHeight(),p,ThemePalette.flagLogoScale(palette.id,LogoStore.has(getContext(),palette.id)));else FanBadge.draw(canvas,palette,0,0,getWidth(),getHeight(),p);}
}
