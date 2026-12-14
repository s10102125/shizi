package tw.keys;
import android.widget.*;
import android.app.AlertDialog;
import android.content.*;
import android.text.*;
import java.util.*;
class Shelf {
 final Home h;final boolean book;final SharedPreferences data;
 LinearLayout list;EditText search;
 Shelf(Home h,LinearLayout p,boolean book){
  this.h=h;this.book=book;data=h.getSharedPreferences(book?"book":"personal",0);
  LinearLayout row=h.put(p,h.box(false),-1,-2,14,0);
  search=h.put(row,h.editor(book?"搜尋代碼或內容":"搜尋短碼或詞彙",46),0,-2,0,1);
  search.setSingleLine();
  h.put(row,h.action(book?"新增文字":"新增詞彙",true,v->edit("","")),-2,-2,10,0);
  h.note(p,book?"輸入 //代碼 再按 Tab 貼上整段文字。選取英文後連按兩下 Ctrl，也能將查詢結果存到這裡。":"輸入短碼再按 Tab，例如 mcu → 銘傳大學。也可用標準注音按鍵碼，第一聲以 _ 表示。",10);
  list=h.put(p,h.box(true),-1,-2,0,0);
  search.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(Editable e){refresh();}
  });
  refresh();
 }
 void refresh(){
  list.removeAllViews();String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);
  TreeMap<String,?> entries=new TreeMap<>(data.getAll());
  int shown=0;LinearLayout group=null;
  for(String code:entries.keySet()){
   String val=(String)entries.get(code);
   if(!(code+" "+val).toLowerCase(Locale.ROOT).contains(q))continue;
   if(++shown>60){h.note(list,"請搜尋以縮小範圍",10);break;}
   if(group==null)group=h.panel(list,14);else h.divider(group);
   LinearLayout b=h.put(group,h.box(true),-1,-2,shown==1?0:10,0);
   LinearLayout head=h.put(b,h.box(false),-1,-2,0,0);
   h.put(head,h.label((book?"//":"")+code,16,h.green,true),0,-2,0,1);
   h.put(head,h.action("編輯",false,v->edit(code,val)),-2,-2,0,0);
   TextView body=h.put(b,h.label(val,16,h.ink,false),-1,-2,6,0);body.setTextIsSelectable(true);
  }
  if(shown==0)h.note(list,q.isEmpty()?(book?"還沒有儲存的文字":"尚未新增個人詞彙"):"找不到相符項目",16);
 }
 void edit(String old,String text){
  LinearLayout b=h.box(true);h.pad(b,20,10);
  EditText key=h.put(b,h.editor(book?"代碼，例如 mail":"短碼，例如 mcu",48),-1,-2,0,0);
  key.setSingleLine();key.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);key.setText(old);
  EditText val=h.put(b,h.editor(book?"輸入文字，可換行":"輸入詞彙",book?128:60),-1,-2,12,0);
  val.setInputType(book?131073:1);val.setText(text);
  AlertDialog.Builder builder=new AlertDialog.Builder(h,h.night?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert)
    .setTitle(book?"快捷文字":"個人詞彙").setView(b).setPositiveButton("儲存",null).setNegativeButton("取消",null);
  if(!old.isEmpty())builder.setNeutralButton("刪除",null);
  AlertDialog dialog=builder.show();h.styleDialog(dialog);
  dialog.getButton(-1).setOnClickListener(v->{
   String code=key.getText().toString().trim().toLowerCase(Locale.ROOT);
   String content=val.getText().toString();
   if(!code.matches(book?"[a-z][a-z0-9-]{0,39}":"[a-z0-9,.;_/-]{1,40}")||code.startsWith("//")){key.setError(book?"以英文開頭，可含數字與連字號，最多 40 字":"請輸入 1–40 個英數或注音按鍵");return;}
   if(!old.equals(code)&&data.contains(code)){key.setError("這個代碼已使用");return;}
   if(content.trim().isEmpty()||content.length()>(book?4000:80)){val.setError(book?"請輸入 1–4000 字":"請輸入 1–80 字");return;}
   SharedPreferences.Editor change=data.edit();if(!old.isEmpty())change.remove(old);change.putString(code,content).apply();
   search.setText("");refresh();dialog.dismiss();h.toast("已儲存");
  });
  if(!old.isEmpty())dialog.getButton(-3).setOnClickListener(v->h.styleDialog(new AlertDialog.Builder(h,h.night?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setTitle("刪除「"+old+"」？").setNegativeButton("取消",null).setPositiveButton("刪除",(d,i)->{data.edit().remove(old).apply();refresh();dialog.dismiss();}).show()));
 }
}
