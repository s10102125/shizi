package tw.keys;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
final class Finish {
 static final String[] names={"跟隨","曜黑","霧白","暖灰"};
 static int current(Context c){
  int n=c.getSharedPreferences("settings",0).getInt("finish",0);
  return n>=1&&n<=3?n:Glass.dark(c)?1:2;
 }
 final int ink,small,focus,active,edge,top,bottom;
 Finish(int n){
  if(n==1){
   ink=0xfff5f5f5;small=0xffededed;focus=0xafffffff;active=0xff101010;
   top=0xf51c1c1c;bottom=0xef080808;edge=0x58ffffff;
  }else if(n==2){
   ink=0xff202020;small=0xff393939;focus=0xad151515;active=0xffffffff;
   top=0xfaffffff;bottom=0xeff1f1f1;edge=0x44000000;
  }else{
   ink=0xff352e27;small=0xff493f37;focus=0xb0473527;active=0xfffffaf3;
   top=0xf9f5efe7;bottom=0xf1dfd6ca;edge=0x535a493c;
  }
 }
 Drawable surface(float d){return new Lens(d,false,false);}
 Drawable blurred(float d){return new Lens(d,true,false);}
 Drawable highlight(float d){return new Lens(d,false,true);}
 final class Lens extends Drawable {
  final float d,r;
  final boolean blur,pick;
  final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.DITHER_FLAG);
  final RectF box=new RectF();
  Shader fill,rim,inner;
  Lens(float scale,boolean blurred,boolean highlight){
   d=scale;blur=blurred;pick=highlight;r=(pick?10:17)*d;
  }
  int tint(int color,int alpha){return (color&0xffffff)|(alpha<<24);}
  protected void onBoundsChange(Rect b){
   if(b.isEmpty())return;
   float w=b.width(),h=b.height();
   boolean dark=ink==0xfff5f5f5;
   int a=blur?(dark?182:170):223;
   int[] tones=pick?new int[]{tint(focus,210),focus,tint(focus,154),tint(focus,198)}
      :new int[]{tint(top,a+16),tint(bottom,a),tint(top,a-14),tint(bottom,a+7)};
   fill=new LinearGradient(0,0,w*.42f,h,tones,new float[]{0,.33f,.78f,1},Shader.TileMode.CLAMP);
   int shine=dark?0x99ffffff:0xfaffffff;
   rim=new LinearGradient(0,0,w,h,new int[]{shine,0x20ffffff,edge,0x88ffffff,0x16444444,shine},
      new float[]{0,.12f,.38f,.58f,.82f,1},Shader.TileMode.CLAMP);
   inner=new LinearGradient(0,0,0,h,new int[]{0x65ffffff,0x04ffffff,0x02000000,0x37ffffff},
      new float[]{0,.17f,.83f,1},Shader.TileMode.CLAMP);
  }
  public void draw(Canvas canvas){
   Rect b=getBounds();if(b.isEmpty())return;
   canvas.save();canvas.translate(b.left,b.top);
   box.set(.65f*d,.65f*d,b.width()-.65f*d,b.height()-.65f*d);
   paint.setStyle(Paint.Style.FILL);paint.setShader(fill);canvas.drawRoundRect(box,r,r,paint);
   paint.setStyle(Paint.Style.STROKE);paint.setShader(rim);paint.setStrokeWidth(1.15f*d);
   canvas.drawRoundRect(box,r,r,paint);
   box.inset(1.45f*d,1.45f*d);paint.setShader(inner);paint.setStrokeWidth(1.4f*d);
   canvas.drawRoundRect(box,r-1.45f*d,r-1.45f*d,paint);canvas.restore();
  }
  public void getOutline(Outline o){o.setRoundRect(getBounds(),r);o.setAlpha(.25f);}
  public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
  public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
}
