package tw.keys;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.widget.*;

final class ShortcutUi{
 final Home h;
 final TextView[] buttons=new TextView[3];
 int[] values(){
  int[] a=new int[3];
  for(int i=0;i<3;i++)a[i]=h.prefs.getInt(Bindings.keys[i],0);return a;
 }
 void update(){
  int[] a=values();
  for(int i=0;i<3;i++)buttons[i].setText(Bindings.label(a[i]));
 }
 ShortcutUi(Home home,LinearLayout guide){
  h=home;
  LinearLayout group=h.panel(guide,16);
  h.title(group,"自訂功能鍵",17,0);h.note(group,"可加設 F4 到 F12。原本的快捷鍵仍可用，已指定的功能鍵會優先交給拾字。",6);
  for(int i=0;i<3;i++){
   final int id=i;
   LinearLayout row=h.put(group,h.box(false),-1,-2,8,0);
   h.put(row,h.label(Bindings.names[i],15,h.ink,false),0,-2,0,1);
   buttons[i]=h.put(row,h.action("",false,v->choose(id)),106,-2,6,0);
  }
  h.put(group,h.action("取消全部指定",false,v->{
   for(String k:Bindings.keys)h.prefs.edit().remove(k).apply();
   update();
  }),-2,-2,8,0);
  update();
 }
 void choose(int action){
  String[] items=new String[10];int[] a=values();
  for(int i=0;i<items.length;i++){
   items[i]=Bindings.label(i);int owner=Bindings.match(i+133,a);
   if(owner>=0&&owner!=action)items[i]+="　已用於"+Bindings.names[owner];
  }
  AlertDialog dialog=new AlertDialog.Builder(h,h.night?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert)
   .setTitle(Bindings.names[action]).setSingleChoiceItems(items,a[action],(d,which)->{
    if(!Bindings.allowed(action,which,values())){h.toast("這個按鍵已指定，請選其他按鍵");((AlertDialog)d).getListView().setItemChecked(a[action],true);return;}
    h.prefs.edit().putInt(Bindings.keys[action],which).apply();update();d.dismiss();
   }).setNegativeButton("取消",null).show();
  h.styleDialog(dialog);
 }
 static void version(Home h,LinearLayout parent){
  LinearLayout row=h.put(parent,h.box(false),-1,-2,16,0);
  String version="1.0.0-rc.1";
  try{version=h.getPackageManager().getPackageInfo(h.getPackageName(),0).versionName;}catch(Exception ignored){}
  final String v=version;
  h.put(row,h.label("拾字 "+v,14,h.muted,false),0,-2,0,1);
  h.put(row,h.action("檢查更新 ↗",false,x->{
   try{h.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/s10102125/shizi/blob/main/updates/"+v+".md")));}
   catch(android.content.ActivityNotFoundException e){h.toast("請用瀏覽器開啟 github.com/s10102125/shizi");}
  }),-2,-2,0,0);
 }
}
