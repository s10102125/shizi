package tw.keys;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;

final class Glass extends Drawable {
 static boolean dark(Context c){
  int mode=c.getSharedPreferences("settings",0).getInt("theme",0);
  return mode==2||(mode==0&&(c.getResources().getConfiguration().uiMode&48)==32);
 }
 final boolean dark;
 final int kind;
 final float d,r;
 Paint p=new Paint(3);
 Glass(Context c,int radius,int type){
  dark=dark(c);kind=type;d=c.getResources().getDisplayMetrics().density;r=d*radius;
 }
 int tone(int day,int night){return dark?night:day;}
 void paint(int color){p.setStyle(Paint.Style.FILL);p.setShader(null);p.setColor(color);}
 void glow(Canvas c,float x,float y,float radius,int color){
  paint(-1);
  p.setShader(new RadialGradient(x,y,radius,color,color&0xffffff,Shader.TileMode.CLAMP));
  c.drawCircle(x,y,radius,p);
 }
 void sky(Canvas c,float w,float h){
  paint(-1);
  p.setShader(new LinearGradient(0,0,w,h,tone(0xfff3f3f3,0xff050505),tone(0xffdadada,0xff101010),Shader.TileMode.CLAMP));
  c.drawRect(0,0,w,h,p);
  float s=Math.max(w,h);
  glow(c,.19f*w,.84f*h,.51f*s,tone(0x80bebebe,0x50262626));
  glow(c,.89f*w,.02f*h,.47f*s,tone(0xbff4f4f4,0x44282828));
  Path curve=new Path();
  curve.moveTo(-w*.1f,h*1.08f);
  curve.cubicTo(w*.37f,h*.72f,w*.86f,h*1.03f,w*1.05f,h*.29f);
  curve.lineTo(w*1.05f,h*1.1f);curve.close();
  paint(-1);
  p.setShader(new LinearGradient(.6f*w,.65f*h,w,h,tone(0x49ffffff,0x10333333),tone(0x62a6a6a6,0x25252525),Shader.TileMode.CLAMP));
  c.drawPath(curve,p);
  paint(tone(0x70ffffff,0x14bbbbbb));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d);c.drawPath(curve,p);
 }
 static final int CLASSIC=8;
 void classic(Canvas c,RectF box,float w,float h){
  int top=tone(0xfffdfdfd,0xff343434),bottom=tone(0xf2f2f2f2,0xf5282828);
  paint(-1);p.setShader(new LinearGradient(0,0,w*.18f,h,new int[]{top,bottom,top},new float[]{0,.83f,1},Shader.TileMode.CLAMP));
  c.drawRoundRect(box,r,r,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d*1.25f);
  int light=tone(0xffffffff,0x77eeeeee),low=tone(0x44a5a5a5,0x255f5f5f);
  p.setShader(new LinearGradient(0,0,w,h,new int[]{light,low,light,low,light},new float[]{0,.24f,.49f,.8f,1},Shader.TileMode.CLAMP));
  c.drawRoundRect(box,r,r,p);
  box.inset(d*1.2f,d*1.2f);p.setStrokeWidth(d);
  p.setShader(new LinearGradient(0,0,0,h,tone(0xafffffff,0x32ffffff),0x04bbbbbb,Shader.TileMode.CLAMP));c.drawRoundRect(box,r,r,p);
 }
 public void draw(Canvas c){
  Rect b=getBounds();float w=b.width(),h=b.height();if(w<1||h<1)return;
  c.save();c.translate(b.left,b.top);
  if(kind==0){sky(c,w,h);c.restore();return;}
  RectF box=new RectF(.6f*d,.6f*d,w-.6f*d,h-.6f*d);
  if(kind==CLASSIC){classic(c,box,w,h);c.restore();return;}
  int top=tone(0xafffffff,0xb3212121),bottom=tone(0x53fbfbfb,0x900f0f0f);
  switch(kind){
   case 2:top=tone(0xeaffffff,0xc3444444);bottom=tone(0x98f8f8f8,0xa12b2b2b);break;
   case 3:top=tone(0xe9ffffff,0xeb191919);bottom=tone(0xd5f5f5f5,0xdd101010);break;
   case 4:top=tone(0xecffffff,0xea292929);bottom=tone(0xd8f5f5f5,0xdd101010);break;
   case 7:top=tone(0xbdffffff,0xb6343434);bottom=tone(0x98f5f5f5,0x99202020);break;
   case 5:top=tone(0x22858585,0x72343434);bottom=tone(0x28ffffff,0x35202020);break;
   case 6:top=tone(0xf1595959,0xf1404040);bottom=tone(0xe33f3f3f,0xeb292929);break;
  }
  paint(-1);p.setShader(new LinearGradient(0,0,w*.18f,h,new int[]{top,bottom,top},new float[]{0,.83f,1},Shader.TileMode.CLAMP));
  c.drawRoundRect(box,r,r,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d*1.25f);
  int light=tone(0xffffffff,0x58eeeeee),low=tone(0x44a5a5a5,0x255f5f5f);
  if(kind==4||kind==7){light=tone(0xffffffff,0xbdf1f1f1);low=tone(0x63909090,0x47737373);}
  p.setShader(new LinearGradient(0,0,w,h,new int[]{light,low,light,low,light},new float[]{0,.24f,.49f,.8f,1},Shader.TileMode.CLAMP));
  c.drawRoundRect(box,r,r,p);
  box.inset(d*1.2f,d*1.2f);p.setStrokeWidth(d);
  p.setShader(new LinearGradient(0,0,0,h,tone(0x84ffffff,0x28ffffff),0x04b7b7b7,Shader.TileMode.CLAMP));c.drawRoundRect(box,r,r,p);
  if(r>0 && w>12*d && h>12*d){
   // Separate bright and shaded inner edges give the rim optical depth.
   float band=Math.min(4*d,r*.24f);
   box.inset(band*.55f,band*.55f);
   p.setStrokeWidth(band);
   int glint=tone(0x6affffff,0x1df1f1f1);
   int shade=tone(0x154f4f4f,0x29171717);
   p.setShader(new LinearGradient(0,0,w*.32f,h,new int[]{glint,0x05ffffff,shade,0x04f4f4f4,glint},
    new float[]{0,.19f,.55f,.78f,1},Shader.TileMode.CLAMP));
   c.drawRoundRect(box,r-band,r-band,p);
   p.setStrokeWidth(.8f*d);
   p.setShader(new LinearGradient(0,h,w,0,new int[]{0x99f7f7f7,0x00ffffff,0x0cffffff,0x8fffffff},null,Shader.TileMode.CLAMP));
   c.drawRoundRect(box,r-band,r-band,p);
  }
  c.restore();
 }
 public void getOutline(Outline o){o.setRoundRect(getBounds(),r);o.setAlpha(.27f);}
 public void setAlpha(int a){}public void setColorFilter(ColorFilter f){}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
