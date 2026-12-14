package tw.keys;
import android.view.*;
import android.widget.*;
import android.os.Build;
import android.graphics.*;
import java.util.Arrays;

final class AppearanceEditor {
 final Home h;
 final String[] labels={"透明度","背景模糊","字級","最小寬度","圓角"};
 final String[] units={"%"," dp"," sp"," dp"," dp"};
 final String[] names={"原色","杏仁","紫藤","櫻花"};
 final TextView[] tones=new TextView[4],numbers=new TextView[5];
 final SeekBar[] sliders=new SeekBar[5];
 final Strip colors;
 final FrameLayout stage;
 final TextView back,frosted;
 final DeskMenu menu=new DeskMenu(DeskMenu.Mode.PICK,Arrays.asList("是","事","市","使","式","示","視","世","士","試"),1);
 boolean queued;
 AppearanceEditor(Home home){
  h=home;colors=new Strip(h,false);stage=new FrameLayout(h){
   final Path mask=new Path();
   float radius;
   protected void onLayout(boolean changed,int l,int t,int r,int b){
    super.onLayout(changed,l,t,r,b);
    if(getChildCount()<3)return;
    View sheet=getChildAt(2);
    radius=h.dp(Finish.read(h).radius);
    mask.reset();mask.addRoundRect(new RectF(sheet.getLeft(),sheet.getTop(),sheet.getRight(),sheet.getBottom()),radius,radius,Path.Direction.CW);
   }
   protected boolean drawChild(Canvas c,View child,long time){
    if(child!=getChildAt(1))return super.drawChild(c,child,time);
    int save=c.save();c.clipPath(mask);
    boolean result=super.drawChild(c,child,time);c.restoreToCount(save);return result;
   }
  };
  back=h.label("今天想記下的事\n\n雨停了，窗外的光\n落在桌上的筆記本。\n\n星期五　下午三點",17,h.muted,false);
  back.setGravity(Gravity.CENTER);back.setBackground(new Glass(h,0,0));
  stage.addView(back,new FrameLayout.LayoutParams(-1,-1));
  frosted=h.label(back.getText().toString(),17,h.muted,false);
  frosted.setGravity(Gravity.CENTER);frosted.setBackground(new Glass(h,0,0));
  stage.addView(frosted,new FrameLayout.LayoutParams(-1,-1));
  stage.setOutlineProvider(new ViewOutlineProvider(){
   public void getOutline(View v,Outline o){o.setRoundRect(0,0,v.getWidth(),v.getHeight(),h.dp(18));}
  });
  stage.setClipToOutline(true);
 }
 boolean canBlur(){
  if(Build.VERSION.SDK_INT<31)return false;
  WindowManager wm=h.getSystemService(WindowManager.class);
  return wm!=null&&wm.isCrossWindowBlurEnabled();
 }
 int get(int i){return Appearance.limit(i,h.prefs.getInt(Appearance.keys[i],Appearance.initial[i]));}
 void attach(LinearLayout parent,TextView[] choices){
  h.title(parent,"反白配色",15,16);
  LinearLayout row=h.put(parent,h.box(false),-1,44,6,0);
  for(int i=0;i<4;i++){
   final int k=i;
   TextView t=tones[i]=h.put(row,h.label(names[i],13,h.ink,true),0,-1,i==0?0:4,1);
   t.setGravity(Gravity.CENTER);t.setFocusable(true);
   if(i==0)t.setBackground(new Glass(h,16,2));
   else {t.setTextColor(0xff272322);t.setBackground(h.rect(new int[]{0,0xfff6d9a4,0xffd5c8ff,0xffffc7d0}[i],16,0));}
   t.setOnClickListener(v->{h.prefs.edit().putInt(Appearance.keys[5],k).apply();refresh();});
  }
  LinearLayout body=h.put(parent,h.box(!h.wide),-1,-2,16,0);
  h.put(body,stage,h.wide?0:-1,-2,0,h.wide?1:0);
  LinearLayout controls=h.put(body,h.box(true),h.wide?0:-1,-2,14,h.wide?1:0);
  for(int i=0;i<5;i++){
   final int k=i;
   LinearLayout line=h.put(controls,h.box(false),-1,-2,0,0);
   h.put(line,h.label(labels[i],14,h.ink,false),0,-2,0,1);
   numbers[i]=h.put(line,h.label("",13,h.muted,false),-2,-2,0,0);
   SeekBar s=sliders[i]=h.put(controls,new SeekBar(h),-1,42,0,0);
   s.setContentDescription(labels[i]);s.setMax(Appearance.max[i]-Appearance.min[i]);
   s.setProgress(get(i)-Appearance.min[i]);
   android.content.res.ColorStateList tint=android.content.res.ColorStateList.valueOf(h.green);
   s.setThumbTintList(tint);s.setProgressTintList(tint);
   s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
    public void onStartTrackingTouch(SeekBar b){}
    public void onStopTrackingTouch(SeekBar b){}
    public void onProgressChanged(SeekBar b,int progress,boolean user){
     if(!user)return;
     h.prefs.edit().putInt(Appearance.keys[k],progress+Appearance.min[k]).apply();
     if(!queued){queued=true;stage.postOnAnimation(()->{queued=false;refresh();});}
    }
   });
  }
  h.note(parent,canBlur()?"拖曳滑桿即時預覽，點選預覽可切換反白。設定會自動儲存。":"系統未開啟跨視窗模糊，選字框會降低透明度。設定會自動儲存。",8);
  h.put(parent,h.action("還原選字框外觀",false,v->{
   android.content.SharedPreferences.Editor edit=h.prefs.edit().remove("finish");
   for(String key:Appearance.keys)edit.remove(key);
   edit.apply();h.markFinish(choices);
   for(int i=0;i<5;i++)sliders[i].setProgress(get(i)-Appearance.min[i]);
   refresh();
  }),-2,-2,12,0);
  stage.setContentDescription("選字預覽，點一下切換反白");
  stage.setOnClickListener(v->{menu.index=(menu.index+1)%9;refresh();});
  refresh();
 }
 void refresh(){
  int chosen=get(5);
  for(int i=0;i<4;i++){tones[i].setText((chosen==i?"✓ ":"")+names[i]);tones[i].setSelected(chosen==i);}
  for(int i=0;i<5;i++)numbers[i].setText(get(i)+units[i]);
  Finish f=Finish.read(h);
  boolean blur=canBlur()&&f.blurDp>0;
  frosted.setVisibility(blur?View.VISIBLE:View.INVISIBLE);
  if(Build.VERSION.SDK_INT>=31)frosted.setRenderEffect(blur?RenderEffect.createBlurEffect(h.dp(f.blurDp),h.dp(f.blurDp),Shader.TileMode.CLAMP):null);
  if(stage.getChildCount()>2)stage.removeViewAt(2);
  DeskPanel panel=new DeskPanel(h,colors,menu);
  if(blur)panel.setBackground(f.blurred(h.getResources().getDisplayMetrics().density));
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(panel.listWidth,-2,Gravity.CENTER);
  lp.topMargin=lp.bottomMargin=h.dp(12);
  stage.addView(panel,lp);
 }
}
