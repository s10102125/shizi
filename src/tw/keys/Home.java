package tw.keys;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import android.os.Bundle;
import android.provider.Settings;
public class Home extends Activity{
 int bg,paper,ink,muted,green,tint,line,rail;
 boolean wide,night;
 LinearLayout pages,nav;
 Shelf personal,book;
 final BackupUi backups=new BackupUi(this);
 protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);
  if((code==BackupUi.IMPORT||code==BackupUi.EXPORT)&&result==RESULT_OK&&data!=null)backups.result(code,data.getData());
 }
 TextView[] tabs=new TextView[4];
 TextView state,enable;
 void styleDialog(AlertDialog dialog){
  if(dialog.getWindow()!=null){
   dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.InsetDrawable(new Glass(this,25,3),dp(12)));
   dialog.getWindow().setDimAmount(.22f);
  }
  for(int i=-3;i<=-1;i++)if(dialog.getButton(i)!=null)dialog.getButton(i).setTextColor(green);
 }
 void markFinish(TextView[] choices){
  int current=prefs.getInt("finish",0);
  for(int i=0;i<4;i++){choices[i].setSelected(i==current);choices[i].setText((i==current?"✓ ":"")+Finish.names[i]);}
 }
 void themes(LinearLayout host){
  LinearLayout options=put(host,box(false),wide?-1:155,48,wide?8:4,0);
  options.setBackground(new Glass(this,24,5));pad(options,4,4);
  int index=prefs.getInt("theme",0);
  String[] names={"系統","淺色","深色"};
  for(int i=0;i<3;i++){
   final int id=i;
   TextView t=put(options,label(names[i],13,i==index?green:muted,i==index),0,-1,0,1);
   t.setGravity(Gravity.CENTER);t.setSelected(i==index);t.setFocusable(true);
   if(i==index)t.setBackground(new Glass(this,20,2));
   t.setOnClickListener(v->{if(id!=index){prefs.edit().putInt("theme",id).apply();recreate();overridePendingTransition(android.R.anim.fade_in,android.R.anim.fade_out);}});
  }
 }
 void divider(LinearLayout host){
  View rule=put(host,new View(this),-1,1,15,0);rule.setBackgroundColor(line);
 }

 EditText trial,words;
 SharedPreferences prefs;
 int current=0;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable rect(int color,int radius,int border){
  GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));
  if(border!=0)g.setStroke(dp(1),border);return g;
 }
 <T extends View>T put(LinearLayout parent,T child,int w,int h,int gap,float weight){
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h),weight);
  if(parent.getOrientation()==1)lp.topMargin=dp(gap);else lp.leftMargin=dp(gap);
  parent.addView(child,lp);return child;
 }
 LinearLayout box(boolean vertical){
  LinearLayout v=new LinearLayout(this);v.setOrientation(vertical?1:0);
  if(!vertical)v.setGravity(Gravity.CENTER_VERTICAL);return v;
 }
 void pad(View v,int x,int y){v.setPadding(dp(x),dp(y),dp(x),dp(y));}
 TextView label(String s,int size,int color,boolean bold){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
  t.setTypeface(Typeface.create("sans-serif",bold?1:0));t.setGravity(Gravity.CENTER_VERTICAL);return t;
 }
 TextView title(LinearLayout p,String text,int size,int gap){return put(p,label(text,size,ink,true),-1,-2,gap,0);}
 void note(LinearLayout p,String text,int gap){put(p,label(text,14,muted,false),-1,-2,gap,0);}
 TextView action(String s,boolean primary,View.OnClickListener click){
  TextView b=label(s,14,primary?0xffffffff:green,true);pad(b,16,9);
  b.setGravity(Gravity.CENTER);b.setMinHeight(dp(44));b.setFocusable(true);
  b.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x336f6f6f),new Glass(this,22,primary?6:2),rect(0xffffffff,22,0)));
  b.setOnClickListener(click);return b;
 }
 LinearLayout panel(LinearLayout p,int gap){
  LinearLayout b=put(p,box(true),-1,-2,gap,0);b.setBackground(new Glass(this,24,1));pad(b,21,17);return b;
 }
 EditText editor(String hint,int min){
  EditText e=new EditText(this);e.setTextSize(18);e.setTextColor(ink);e.setHint(hint);e.setHintTextColor(muted);
  e.setGravity(Gravity.TOP);e.setBackground(new Glass(this,15,5));pad(e,14,12);e.setMinHeight(dp(min));e.setMaxLines(6);return e;
 }
 void show(int n){
  current=n;
  if(n==1)personal.refresh();if(n==2)book.refresh();
  for(int i=0;i<4;i++){
   tabs[i].setBackground(i==n?new Glass(this,22,2):null);tabs[i].setTextColor(i==n?green:muted);
   tabs[i].setSelected(i==n);pages.getChildAt(i).setVisibility(i==n?0:8);
  }
  if(n!=0)trial.clearFocus();if(n!=1)words.clearFocus();
 }
 LinearLayout page(String header){
  ScrollView sc=put(pages,new ScrollView(this),-1,-1,0,0);
  LinearLayout inner=box(true);sc.addView(inner);pad(inner,wide?38:18,wide?30:18);
  title(inner,header,25,0).setLetterSpacing(.025f);return inner;
 }
 void key(LinearLayout p,String key,String text){
  LinearLayout row=put(p,box(false),-1,-2,10,0);
  TextView k=put(row,label(key,14,green,true),100,34,0,0);
  k.setGravity(Gravity.CENTER);k.setBackground(new Glass(this,10,2));
  put(row,label(text,15,ink,false),0,-2,16,1);
 }
 void refresh(){
  String id=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);
  boolean active=id!=null&&id.startsWith(getPackageName()+"/");
  state.setText(active?"已選用拾字":"切換輸入法");
  boolean enabled=false;
  for(InputMethodInfo info:getSystemService(InputMethodManager.class).getEnabledInputMethodList())
   if(info.getPackageName().equals(getPackageName()))enabled=true;
  enable.setText(enabled?"系統設定":"啟用拾字");
  state.setContentDescription(active?"拾字使用中，點選切換輸入法":"切換輸入法");
 }
 protected void onResume(){super.onResume();refresh();if(book!=null)book.refresh();}
 public void onWindowFocusChanged(boolean on){super.onWindowFocusChanged(on);if(on&&state!=null)refresh();}
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("page",current);b.putString("text",trial.getText().toString());b.putString("words",words.getText().toString());}
 public void onCreate(Bundle saved){
  super.onCreate(saved);
  wide=getResources().getConfiguration().screenWidthDp>=740&&getResources().getConfiguration().screenHeightDp>=440;
  prefs=getSharedPreferences("settings",0);night=Glass.dark(this);
  bg=night?0xff050505:0xfff3f3f3;paper=night?0xff313131:0xfffafafa;
  ink=night?0xfff5f5f5:0xff2c2c2c;muted=night?0xffcdcdcd:0xff5c5c5c;
  line=night?0x34cecece:0x31626262;
  tint=night?0x6c616161:0xafffffff;green=night?0xffececec:0xff434343;
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  if(!night)getWindow().getDecorView().setSystemUiVisibility(8208);
  LinearLayout root=box(!wide);root.setBackground(new Glass(this,0,0));setContentView(root);
  if(android.os.Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,insets)->{
   android.graphics.Insets safe=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   v.setPadding(safe.left,safe.top,safe.right,safe.bottom);return insets;
  });
  LinearLayout side=put(root,box(true),wide?204:-1,wide?-1:-2,0,0);
  LinearLayout.LayoutParams sl=(LinearLayout.LayoutParams)side.getLayoutParams();
  int edge=dp(wide?16:8);sl.setMargins(edge,edge,wide?0:edge,wide?edge:0);
  side.setBackground(new Glass(this,wide?31:24,1));side.setElevation(dp(3));pad(side,wide?14:7,wide?22:7);
  LinearLayout brand=put(side,box(false),-1,-2,0,0);
  ImageView logo=put(brand,new ImageView(this),wide?44:32,wide?44:32,9,0);
  logo.setImageResource(getResources().getIdentifier(night?"mark_dark":"mark","drawable",getPackageName()));
  LinearLayout wordmark=put(brand,box(true),0,-2,10,1);
  TextView brandName=title(wordmark,"拾字",wide?23:19,0);brandName.setLetterSpacing(.16f);
  if(wide){
   TextView roman=put(wordmark,label("SHIZI",10,muted,true),-1,-2,0,0);roman.setLetterSpacing(.32f);
  }else themes(brand);
  nav=put(side,box(wide),-1,-2,wide?30:6,0);
  String[] items=wide?new String[]{"輸入設定","個人詞庫","快捷文字本","快捷鍵"}:new String[]{"設定","詞庫","文字本","快捷鍵"};
  for(int i=0;i<4;i++){
   final int n=i;
   TextView t=tabs[i]=put(nav,label(items[i],15,muted,true),wide?-1:0,48,wide?3:0,wide?0:1);
   t.setGravity(wide?Gravity.CENTER_VERTICAL:Gravity.CENTER);pad(t,wide?17:2,0);
   if(wide){
    int icon=getResources().getIdentifier("nav"+i,"drawable",getPackageName());
    t.setCompoundDrawablesWithIntrinsicBounds(icon,0,0,0);t.setCompoundDrawablePadding(dp(13));
    t.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(green));
   }
   t.setFocusable(true);t.setOnClickListener(v->show(n));
  }
  if(wide){
   put(side,new View(this),-1,0,0,1);
   if(getResources().getConfiguration().screenHeightDp>470)put(side,label("   外觀",13,muted,true),-1,-2,0,0);
   themes(side);
  }
  pages=put(root,box(true),wide?0:-1,wide?-1:0,0,1);
  LinearLayout main=page("輸入設定");
  LinearLayout preview=panel(main,wide?20:14);
  LinearLayout heading=put(preview,box(false),-1,-2,0,0);
  put(heading,label("試打區",15,green,true),0,-2,0,1);
  TextView clear=put(heading,label("清空",14,muted,false),-2,36,0,0);pad(clear,8,0);
  trial=put(preview,editor("試著打一句話…",wide?102:84),-1,-2,7,0);
  trial.setBackground(null);pad(trial,0,8);trial.setTextSize(wide?25:21);
  clear.setOnClickListener(v->trial.setText(""));
  divider(preview);
  note(preview,"試打 su3cl3 輸入「你好」　·　選取英文後連按兩次 Ctrl 查字",12);
  LinearLayout opts=panel(main,14);
  LinearLayout actions=put(opts,box(!wide),-1,-2,4,0);
  put(actions,label("中英混合注音",17,ink,true),wide?0:-1,-2,0,wide?1:0);
  LinearLayout controls=put(actions,box(false),wide?-2:-1,-2,wide?0:9,0);
  enable=put(controls,action("啟用拾字",false,v->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))),wide?-2:0,-2,0,wide?0:1);
  state=put(controls,action("切換輸入法",true,v->getSystemService(InputMethodManager.class).showInputMethodPicker()),wide?-2:0,-2,8,wide?0:1);refresh();
  divider(opts);
  Switch sw=put(opts,new Switch(this),-1,48,7,0);sw.setText("游標旁顯示候選詞");sw.setTextColor(ink);sw.setTextSize(16);
  sw.setThumbTintList(android.content.res.ColorStateList.valueOf(night?0xfff9f9f9:0xffffffff));
  sw.setTrackTintList(new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{night?0xffc4c4c4:0xff565656,0xff979797}));
  sw.setChecked(prefs.getBoolean("float",true));
  sw.setOnCheckedChangeListener((v,on)->{prefs.edit().putBoolean("float",on).apply();trial.clearFocus();});
  Switch back=put(opts,new Switch(this),-1,48,0,0);
  back.setText("實體鍵盤斷線後切回三星鍵盤");back.setTextSize(16);back.setTextColor(ink);
  back.setTrackTintList(sw.getTrackTintList());back.setThumbTintList(sw.getThumbTintList());
  back.setChecked(prefs.getBoolean("returnSamsung",true));
  back.setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean("returnSamsung",on).apply());
  note(opts,"重新連接後，從快速面板的「切換鍵盤」選擇拾字。",4);
  put(opts,action("加入快速面板",false,v->{
   if(android.os.Build.VERSION.SDK_INT>=33){
    getSystemService(android.app.StatusBarManager.class).requestAddTileService(
     new ComponentName(this,KeyboardTile.class),"切換鍵盤",
     android.graphics.drawable.Icon.createWithResource(this,getResources().getIdentifier("keyboard","drawable",getPackageName())),
     getMainExecutor(),result->toast(result==1||result==2?"已加入快速面板":"可從快速面板的編輯功能加入「切換鍵盤」"));
   }else toast("請編輯快速面板，加入「切換鍵盤」");
  }),-2,-2,9,0);
  divider(opts);
  title(opts,"選字框外觀",16,14);
  AppearanceEditor editorUI=new AppearanceEditor(this);
  LinearLayout finishes=put(opts,box(false),-1,46,10,0);
  TextView[] choices=new TextView[4];
  for(int i=0;i<4;i++){
   final int id=i;
   TextView item=choices[i]=put(finishes,label(Finish.names[i],14,ink,true),0,-1,i==0?0:5,1);
   item.setGravity(Gravity.CENTER);item.setFocusable(true);
   if(i>0){Finish f=new Finish(id);item.setBackground(f.surface(getResources().getDisplayMetrics().density));item.setTextColor(f.ink);}
   else item.setBackground(new Glass(this,17,2));
   item.setOnClickListener(v->{prefs.edit().putInt("finish",id).apply();markFinish(choices);editorUI.refresh();});
  }
  markFinish(choices);
  editorUI.attach(opts,choices);
  ShortcutUi.version(this,main);
  LinearLayout vocab=page("個人詞庫");
  backups.attach(vocab);
  personal=new Shelf(this,vocab,false);
  LinearLayout bank=panel(vocab,18);title(bank,"英文詞庫",18,0);
  note(bank,"以空格分隔，最多 200 個詞。每個詞限 2–32 個英文字母或連字號。",8);
  words=put(bank,editor("例如  MyProject  E-BOND",106),-1,-2,15,0);
  words.setText(prefs.getString("words",""));
  put(bank,action("儲存常用詞",true,v->save()),-2,-2,14,0);
  LinearLayout local=panel(vocab,14);title(local,"選字偏好",17,0);note(local,"拾字只在這台裝置記住你的選字。清除偏好會保留上方的英文詞庫。",8);
  put(local,action("清除選字偏好",false,v->styleDialog(new AlertDialog.Builder(this,night?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert).setTitle("清除選字偏好？").setMessage("清除後無法復原，常用詞不受影響。").setNegativeButton("取消",null).setPositiveButton("清除",(d,i)->{getSharedPreferences("fav",0).edit().clear().apply();toast("已清除選字偏好");}).show())),-2,-2,14,0);
  book=new Shelf(this,page("快捷文字本"),true);
  LinearLayout guide=page("快捷鍵");
  new ShortcutUi(this,guide);
  LinearLayout rows=panel(guide,18);
  String[] ks={"Ctrl × 2","F2 / F3","//代碼","Shift","空白鍵","6  3  4  7","↓","↑","←  →","1 – 9","Enter","→ / Tab","`","` → Space","Ctrl ＋ 標點","Esc"};
  String[] desc={"選取英文單字後連按兩下，查詢繁中釋義","查字時聽發音 / 加入快捷文字本","在中英混合模式按 Tab 插入文字","單按切換中英混合與英文","注音一聲或英文空格","二聲、三聲、四聲、輕聲","展開直式選字，↑↓ 移動，PgUp 或 PgDn 翻頁","查看原始英數鍵、注音或其他候選","移動組字位置或挑選候選詞","選單中按編號確認","確認目前的文字","游標在尾端時接受補全或修正","開啟符號；Tab 或 Page 鍵換分類","在符號選單按空白鍵，開啟快捷文字本","快速插入全形標點（Ctrl + . 輸入句號）","退出選單或取消組字"};
  for(int i=0;i<ks.length;i++)key(rows,ks[i],desc[i]);
  note(guide,"詞庫來源    McBopomofo  ·  CMUdict  ·  ECDICT",18);
  if(saved!=null){trial.setText(saved.getString("text"));words.setText(saved.getString("words"));}
  root.setFocusableInTouchMode(true);root.requestFocus();show(saved==null?0:saved.getInt("page"));
 }
 void toast(String msg){Toast.makeText(this,msg,0).show();}
 void save(){
  String value=words.getText().toString().trim();
  if(!value.isEmpty()){
   String[] items=value.split("[,，\\s]+");
   if(items.length>200){words.setError("最多 200 個詞");return;}
   for(String item:items)if(!item.matches("[a-zA-Z-]{2,32}")){words.setError("請檢查常用詞的長度和字元");return;}
  }
  prefs.edit().putString("words",value).apply();words.clearFocus();toast("已儲存常用詞");
 }
}
