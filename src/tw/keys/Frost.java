package tw.keys;
import android.app.Dialog;
import android.view.*;
import android.graphics.drawable.GradientDrawable;
import android.widget.FrameLayout;
import android.os.Build;

final class Frost {
 private Dialog popup;
 private DeskPanel source;
 private WindowManager manager;
 private final java.util.function.Consumer<Boolean> changed=enabled->{
  if(!enabled) clear();
 };
 void clear(){
  if(source!=null)source.setAlpha(1);
  source=null;
  if(manager!=null && Build.VERSION.SDK_INT>=31){
   try{manager.removeCrossWindowBlurEnabledListener(changed);}catch(RuntimeException ignored){}
  }
  manager=null;
  Dialog old=popup;popup=null;
  if(old!=null)try{old.dismiss();}catch(RuntimeException ignored){}
 }
 void show(Ime ctx,FrameLayout host,DeskPanel panel,Strip bar,DeskMenu menu,int w,int h){
  if(Build.VERSION.SDK_INT<31 || menu==null || menu.mode!=DeskMenu.Mode.PICK ||
     host.getWindowToken()==null || w<=0 || h<=0 || !host.isShown()){clear();return;}
  try{
   WindowManager wm=ctx.getSystemService(WindowManager.class);
   if(wm==null||!wm.isCrossWindowBlurEnabled()){clear();return;}
   Finish style=Finish.read(ctx);
   if(style.blurDp==0){clear();return;}
   boolean fresh=popup==null;
   if(fresh){
    popup=new Dialog(ctx,android.R.style.Theme_Material_Dialog_NoActionBar);
    Window win=popup.getWindow();
    win.setType(WindowManager.LayoutParams.TYPE_APPLICATION_PANEL);
    win.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
    win.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    win.setGravity(Gravity.TOP|Gravity.LEFT);
    win.setWindowAnimations(0);
    GradientDrawable shape=new GradientDrawable();
    shape.setColor(0x01000000);shape.setCornerRadius(ctx.dp(style.radius));
    win.setBackgroundDrawable(shape);
    win.setBackgroundBlurRadius(ctx.dp(style.blurDp));
   }
   Window win=popup.getWindow();
   if(source!=panel){
    DeskPanel copy=new DeskPanel(ctx,bar,menu);
    copy.setBackground(style.blurred(ctx.getResources().getDisplayMetrics().density));
    copy.setElevation(0);
    win.setContentView(copy,new ViewGroup.LayoutParams(-1,-1));
    source=panel;
   }
   int[] pos=new int[2];panel.getLocationInWindow(pos);
   WindowManager.LayoutParams lp=win.getAttributes();
   lp.token=host.getWindowToken();lp.width=w;lp.height=h;
   lp.x=pos[0];lp.y=pos[1];win.setAttributes(lp);
   if(fresh){
    popup.show();
    manager=wm;wm.addCrossWindowBlurEnabledListener(changed);
   }
   if(popup!=null && popup.isShowing())panel.setAlpha(0);
   else clear();
  }catch(RuntimeException unavailable){clear();}
 }
}
