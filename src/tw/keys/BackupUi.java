package tw.keys;
import android.app.AlertDialog;
import android.content.*;
import android.net.Uri;
import android.widget.*;
import java.io.*;

final class BackupUi {
 static final int EXPORT=461,IMPORT=462;
 final Home h;
 BackupUi(Home home){h=home;}
 void attach(LinearLayout parent){
  LinearLayout b=h.panel(parent,14);
  h.title(b,"備份與還原",17,0);
  h.note(b,"包含已儲存的個人詞彙、英文常用詞和快捷文字。備份未加密，請存放在私人位置。",6);
  LinearLayout row=h.put(b,h.box(false),-1,-2,12,0);
  h.put(row,h.action("匯出備份",true,v->open(true)),0,-2,0,1);
  h.put(row,h.action("匯入合併",false,v->open(false)),0,-2,8,1);
 }
 boolean ready(){
  if(h.words.getText().toString().trim().equals(h.prefs.getString("words","")))return true;
  h.toast("請先儲存英文常用詞");return false;
 }
 void open(boolean save){
  if(!ready())return;
  Intent i=new Intent(save?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT);
  i.setType(save?"application/octet-stream":"*/*").addCategory(Intent.CATEGORY_OPENABLE);
  if(save)i.putExtra(Intent.EXTRA_TITLE,"Shizi-"+System.currentTimeMillis()+".shizi");
  try{h.startActivityForResult(i,save?EXPORT:IMPORT);}catch(ActivityNotFoundException e){h.toast("找不到系統檔案選擇器");}
 }
 Archive current()throws IOException{
  Archive a=new Archive();
  a.collect(h.getSharedPreferences("personal",0).getAll(),h.getSharedPreferences("book",0).getAll(),h.prefs.getString("words",""));return a;
 }
 void result(int code,Uri uri){
  if(uri==null||!"content".equals(uri.getScheme())||!ready())return;
  new Thread(()->{
   try{
    Archive local=current();int before=local.count();
    if(code==EXPORT){
     byte[] bytes=local.encode();
     try(OutputStream out=h.getContentResolver().openOutputStream(uri,"wt")){if(out==null)throw new IOException();out.write(bytes);}
     h.runOnUiThread(()->h.toast("已備份 "+before+" 筆"));return;
    }
    Archive from;
    try(InputStream in=h.getContentResolver().openInputStream(uri)){if(in==null)throw new IOException();from=Archive.read(in);}
    int conflict=local.merge(from);local.encode();int added=local.count()-before;
    h.runOnUiThread(()->confirm(from,added,conflict));
   }catch(Exception e){h.runOnUiThread(()->h.toast(code==EXPORT?"匯出失敗，請檢查位置及資料大小":"無法合併，請檢查備份格式、4 MB 限制及英文詞數上限 200")); }
  }).start();
 }
 void confirm(Archive from,int added,int conflict){
  if(h.isFinishing()||h.isDestroyed())return;
  AlertDialog.Builder b=new AlertDialog.Builder(h,h.night?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert)
   .setTitle("合併備份").setMessage("新增 "+added+" 筆，略過 "+(from.count()-added)+" 筆。\n其中 "+conflict+" 筆代碼內容不同，保留本機版本。")
   .setNegativeButton(added==0?"關閉":"取消",null);
  if(added>0)b.setPositiveButton("合併",(d,i)->{
   if(!ready())return;
   try{
    Archive merged=current();merged.merge(from);merged.encode();
    SharedPreferences.Editor p=h.getSharedPreferences("personal",0).edit(),q=h.getSharedPreferences("book",0).edit();
    merged.personal.forEach((k,v)->p.putString(k,v));merged.book.forEach((k,v)->q.putString(k,v));
    String words=String.join(" ",merged.words);
    p.apply();q.apply();h.prefs.edit().putString("words",words).apply();h.words.setText(words);
    h.personal.refresh();h.book.refresh();h.toast("合併完成");
   }catch(IOException ex){h.toast("合併超出上限，未匯入");}
  });
  h.styleDialog(b.show());
 }
}
