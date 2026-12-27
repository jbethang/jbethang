package org.thakhin.keyboard;
import android.content.Context;
import android.graphics.*;
import android.view.View;
/** Original, consistent line icons drawn locally, with no emoji dependency. */
final class UiIcon extends View{
 private final String icon;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 UiIcon(Context c,String icon,int color){super(c);this.icon=icon;p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);}
 private void line(Canvas c,float a,float b,float x,float y){c.drawLine(a,b,x,y,p);}
 private void box(Canvas c,float l,float t,float r,float b){c.drawRoundRect(l,t,r,b,2,2,p);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();float s=Math.min(getWidth(),getHeight())*.54f/24;c.translate(getWidth()/2f-12*s,getHeight()/2f-12*s);c.scale(s,s);
 switch(icon){
 case "emoji":c.drawCircle(12,12,9,p);c.drawCircle(8.5f,9,0.8f,p);c.drawCircle(15.5f,9,0.8f,p);c.drawArc(7,10,17,17,15,150,false,p);break;
 case "clipboard":box(c,5,5,19,22);box(c,9,2,15,7);line(c,8,12,16,12);line(c,8,16,16,16);break;
 case "calculator":box(c,5,2,19,22);box(c,8,5,16,9);for(int y=12;y<=18;y+=3)for(int x=9;x<=15;x+=3)c.drawCircle(x,y,.6f,p);break;
 case "convert":line(c,3,7,21,7);line(c,17,3,21,7);line(c,17,11,21,7);line(c,3,17,21,17);line(c,7,13,3,17);line(c,7,21,3,17);break;
 case "onehand":box(c,2,5,16,20);for(int y=9;y<17;y+=3)for(int x=5;x<15;x+=3)c.drawCircle(x,y,.5f,p);line(c,22,8,19,12);line(c,19,12,22,16);break;
 case "translate":line(c,2,5,13,5);line(c,7,3,7,5);c.drawArc(3,2,12,15,5,145,false,p);line(c,4,8,13,15);line(c,14,20,18,10);line(c,18,10,22,20);line(c,16,16,20,16);break;
 case "float":box(c,3,6,21,17);line(c,8,20,16,20);line(c,7,10,17,10);line(c,7,13,17,13);break;
 case "resize":line(c,4,20,20,4);line(c,4,20,4,13);line(c,4,20,11,20);line(c,20,4,13,4);line(c,20,4,20,11);break;
 case "grid":for(int y:new int[]{3,13})for(int x:new int[]{3,13})box(c,x,y,x+8,y+8);break;
 case "voice":for(int i=0;i<5;i++){float h=new float[]{4,7,10,7,4}[i];line(c,4+i*4,12-h,4+i*4,12+h);}break;
 case "globe":c.drawCircle(12,12,9,p);c.drawOval(8,3,16,21,p);line(c,3,12,21,12);line(c,5,7,19,7);line(c,5,17,19,17);break;
 case "keyboard":box(c,2,5,22,19);for(int y=8;y<15;y+=3)for(int x=5;x<20;x+=3)line(c,x,y,x+.7f,y);line(c,8,16,16,16);break;
 case "image":box(c,3,3,21,21);c.drawCircle(8,8,2,p);line(c,4,18,11,11);line(c,11,11,15,16);line(c,15,16,20,10);break;
 case "palette":c.drawCircle(12,12,9,p);for(int[] q:new int[][]{{8,8},{15,7},{17,13},{7,15}})c.drawCircle(q[0],q[1],1,p);break;
 case "touch":c.drawCircle(12,7,4,p);line(c,12,7,12,18);line(c,12,18,8,14);line(c,8,14,6,16);line(c,6,16,11,22);line(c,11,22,18,22);line(c,18,22,20,13);line(c,20,13,12,13);break;
 case "text":line(c,3,6,21,6);line(c,12,6,12,20);line(c,8,20,16,20);line(c,3,6,3,10);line(c,21,6,21,10);break;
 case "swipe":line(c,3,18,9,6);line(c,9,6,15,16);line(c,15,16,21,5);for(int[] q:new int[][]{{3,18},{9,6},{15,16},{21,5}})c.drawCircle(q[0],q[1],1.5f,p);break;
 case "moon":c.drawArc(3,3,21,21,-65,280,false,p);c.drawArc(10,2,23,17,82,185,false,p);break;
 case "book":box(c,3,4,12,20);box(c,12,4,21,20);line(c,6,8,9,8);line(c,15,8,18,8);break;
 case "info":c.drawCircle(12,12,9,p);line(c,12,11,12,17);c.drawCircle(12,7,.6f,p);break;
 case "home":line(c,2,11,12,3);line(c,12,3,22,11);line(c,5,9,5,21);line(c,5,21,19,21);line(c,19,21,19,9);line(c,10,21,10,14);line(c,10,14,14,14);line(c,14,14,14,21);break;
 case "settings":for(int y:new int[]{5,12,19})line(c,3,y,21,y);line(c,8,2,8,8);line(c,16,9,16,15);line(c,10,16,10,22);break;
 case "chat":box(c,3,4,21,17);line(c,7,17,7,21);line(c,7,21,12,17);for(int x:new int[]{7,12,17})c.drawCircle(x,10,.6f,p);break;
 default:c.drawCircle(12,12,9,p);line(c,7,12,17,12);line(c,12,7,12,17);
 }c.restore();}
}
