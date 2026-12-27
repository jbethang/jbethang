package org.thakhin.keyboard;
import android.content.Context;
import android.graphics.*;
import android.view.View;

final class ThemePreviewView extends View {
    private ThemePalette palette;private final Bitmap logo;private final boolean customLogo;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    ThemePreviewView(Context ctx,ThemePalette p){this(ctx,p,p.id);}
    ThemePreviewView(Context ctx,ThemePalette p,int id){super(ctx);palette=p;logo=LogoStore.read(ctx,id);customLogo=LogoStore.has(ctx,id);setContentDescription("Keyboard preview "+p.name);}
    private void text(Canvas c,String t,float x,float y,float size,int color,boolean bold){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create(Typeface.DEFAULT,bold?Typeface.BOLD:Typeface.NORMAL));p.setTextAlign(Paint.Align.CENTER);Paint.FontMetrics fm=p.getFontMetrics();c.drawText(t,x,y-(fm.ascent+fm.descent)/2,p);}
    private void key(Canvas c,String t,float x,float y,float w,float h,int bg,int ink,int radius,float size){p.setColor(bg);c.drawRoundRect(x,y,x+w,y+h,radius,radius,p);text(c,t,x+w/2,y+h/2,size,ink,false);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;c.save();c.scale(w/320f,h/180f);
        ThemeArt.backdrop(c,palette,320,180,p);
        text(c,"☺",34,15,15,palette.ink,false);text(c,"◈",113,15,14,palette.ink,false);text(c,"⚙",193,15,14,palette.ink,false);
        p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(2);p.setColor(palette.accent);for(int j=-2;j<=2;j++){float bar=3+(2-Math.abs(j))*2.7f;c.drawLine(285+j*4,15-bar,285+j*4,15+bar,p);}
        String[] rows={"qwertyuiop","asdfghjkl","zxcvbnm"};float y=29;
        for(int row=0;row<3;row++){String s=rows[row];float keyW=row==2?31:29;float gap=3;float total=s.length()*(keyW+gap)-gap;float x=(320-total)/2;if(row==2){key(c,"⇧",5,y,34,34,palette.action,palette.ink,palette.radius,15);key(c,"⌫",281,y,34,34,palette.action,palette.ink,palette.radius,15);}
            for(int i=0;i<s.length();i++)key(c,s.substring(i,i+1),x+i*(keyW+gap),y,keyW,34,palette.key,palette.ink,palette.radius,16);y+=37;}
        key(c,"123",5,141,41,33,palette.action,palette.ink,palette.radius,12);key(c,"◎",49,141,31,33,palette.action,palette.ink,palette.radius,15);key(c,"",83,141,154,33,palette.key,palette.ink,palette.radius,14);if(logo!=null)LogoStore.draw(c,logo,83,141,154,33,p,ThemePalette.flagLogoScale(palette.id,customLogo));else FanBadge.draw(c,palette,83,141,154,33,p);key(c,".",240,141,28,33,palette.key,palette.ink,palette.radius,14);key(c,"↵",271,141,44,33,palette.enter,palette.enterInk,palette.radius,17);c.restore();
    }
}
