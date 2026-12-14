package tw.keys;
import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.*;

import java.util.*;
public class Ime extends InputMethodService {
 android.widget.LinearLayout lookup;
 Dictionary.Audio audio;
 int queryId;
 long lastCtrl,ctrlDown;
 String entryWord,entryBody;
 android.widget.TextView saveButton;
 void message(String s){android.widget.Toast.makeText(this,s,0).show();}
 void removeLookup(){
  queryId++;
  if(lookup!=null&&lookup.getParent() instanceof ViewGroup)((ViewGroup)lookup.getParent()).removeView(lookup);
  lookup=null;saveButton=null;entryWord=null;entryBody=null;
 }
 void dismissLookup(){
  removeLookup();
  if(e!=null&&!e.raw.isEmpty()){bar.setVisibility(View.VISIBLE);paint();}
  else setCandidatesViewShown(false);
 }
 android.widget.TextView line(String text,int size,int color){
  android.widget.TextView v=new android.widget.TextView(this);v.setText(text);v.setTextSize(size);v.setTextColor(color);return v;
 }
 android.widget.TextView chip(String text,View.OnClickListener click){
  android.widget.TextView v=line(text,14,bar.accent);v.setGravity(Gravity.CENTER);
  v.setMinHeight(dp(42));v.setPadding(dp(10),0,dp(10),0);
  android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();
  g.setColor(bar.selected);g.setCornerRadius(dp(10));v.setBackground(g);v.setOnClickListener(click);return v;
 }
 void saveEntry(){
  if(entryBody==null)return;
  android.content.SharedPreferences book=getSharedPreferences("book",0);
  String base=entryWord.replace("'","-"),code=base;
  for(int i=2;book.contains(code)&&!entryBody.equals(book.getString(code,""));i++)code=base.substring(0,Math.min(32,base.length()))+"-"+i;
  book.edit().putString(code,entryBody).apply();
  e.book=book.getAll();saveButton.setText("已收藏  //"+code);saveButton.setEnabled(false);
 }
 void showEntry(String word,String[] data){
  setCandidatesViewShown(true);
  if(layer==null){message("無法顯示字典");return;}
  closeMenu();hideCard();bar.setVisibility(View.INVISIBLE);
  entryWord=word;
  lookup=new android.widget.LinearLayout(this);lookup.setOrientation(1);lookup.setPadding(dp(16),dp(10),dp(16),dp(14));
  lookup.setBackground(new Glass(this,22,3));lookup.setElevation(dp(7));
  android.widget.LinearLayout head=new android.widget.LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);
  android.widget.TextView title=line(word,22,bar.ink);title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);title.setMaxLines(2);
  head.addView(title,new android.widget.LinearLayout.LayoutParams(0,-2,1));
  android.widget.TextView close=line("×",25,bar.muted);close.setContentDescription("關閉字典");close.setGravity(17);close.setOnClickListener(v->dismissLookup());
  head.addView(close,dp(42),dp(42));lookup.addView(head);
  if(data!=null&&!data[1].isEmpty())lookup.addView(line("["+data[1]+"]",15,bar.muted));
  String meaning=data==null?"離線字典查無此字，請試試原形。":data[2];
  entryBody=word+(data==null?"":"\n"+meaning);
  android.widget.ScrollView scroll=new android.widget.ScrollView(this);
  android.widget.TextView def=line(meaning,16,bar.ink);def.setPadding(0,dp(10),0,dp(10));scroll.addView(def);
  lookup.addView(scroll,new android.widget.LinearLayout.LayoutParams(-1,0,1));
  android.widget.LinearLayout actions=new android.widget.LinearLayout(this);
  actions.addView(chip("聽發音",v->audio.play(word)));
  saveButton=chip("加入快捷文字本",v->saveEntry());
  android.widget.LinearLayout.LayoutParams button=new android.widget.LinearLayout.LayoutParams(0,-2,1);
  button.leftMargin=dp(10);actions.addView(saveButton,button);lookup.addView(actions);
  android.widget.FrameLayout.LayoutParams lp=new android.widget.FrameLayout.LayoutParams(dp(368),dp(244),Gravity.TOP|Gravity.LEFT);
  layer.addView(lookup,lp);
  layer.post(this::locateLookup);
  InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.requestCursorUpdates(InputConnection.CURSOR_UPDATE_IMMEDIATE);
 }
 void locateLookup(){
  if(lookup==null||layer==null||layer.getWidth()<1||layer.getHeight()<1)return;
  int[] p=caret();
  PopupBounds box=new PopupBounds(layer.getWidth(),layer.getHeight(),dp(10),dp(368),dp(244),p[0],p[1],p[2]);
  int w=box.w,h=box.h;
  android.widget.FrameLayout.LayoutParams lp=(android.widget.FrameLayout.LayoutParams)lookup.getLayoutParams();
  lp.width=w;lp.height=h;lp.leftMargin=box.x;lp.topMargin=box.y;
  if(lookup.getWidth()!=w||lookup.getHeight()!=h||lookup.getLeft()!=lp.leftMargin||lookup.getTop()!=lp.topMargin)lookup.setLayoutParams(lp);
 }
 void query(){
  InputConnection ic=getCurrentInputConnection();if(ic==null||skip)return;
  CharSequence selected=ic.getSelectedText(0);
  String source=selected==null||selected.length()==0?e.pending:selected.toString();
  String w=Dictionary.word(source);
  if(w.isEmpty()){message("請先選取一個英文單字");return;}
  removeLookup();int id=queryId;
  new Thread(()->{
   String[] data=Dictionary.read(this,w);
   new android.os.Handler(getMainLooper()).post(()->{if(queryId==id&&!skip)showEntry(w,data);});
  }).start();
 }
 Engine e; boolean shift,english,skip;
 DeskMenu menu;
 DeskPanel panel;
 final Frost frost=new Frost();
 Engine.Alternates alternatives;
 List<String> shelfValues=Collections.emptyList();
 void closeMenu(){
  if(layer!=null)layer.removeCallbacks(resizeMenu);
  frost.clear();
  if(panel!=null&&panel.getParent() instanceof ViewGroup)((ViewGroup)panel.getParent()).removeView(panel);
  panel=null;menu=null;alternatives=null;shelfValues=Collections.emptyList();
 }
 void displayMenu(){
  if(menu==null)return;
  setCandidatesViewShown(true);
  if(layer==null||bar==null)return;
  drawMenu();
  InputConnection ic=getCurrentInputConnection();
  if(ic!=null)ic.requestCursorUpdates(InputConnection.CURSOR_UPDATE_IMMEDIATE);
 }
 void drawMenu(){
  hideCard();bar.setVisibility(View.INVISIBLE);
  if(panel!=null)layer.removeView(panel);
  lastHeight=-1;menu.capacity=menuCapacity();
  panel=new DeskPanel(this,bar,menu);
  panel.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(panel==v)locateMenu();});
  int w=menuWidth();
  layer.addView(panel,new android.widget.FrameLayout.LayoutParams(w,-2,Gravity.TOP|Gravity.LEFT));
  layer.post(this::place);
 }
 int[] caret(){
  int[] loc=new int[2];layer.getLocationOnScreen(loc);
  if(point==null)return new int[]{-1,-1,-1};
  int x=Math.round(point[0])-loc[0],b=Math.round(point[1])-loc[1];
  if(x<0||x>layer.getWidth()||b<0||b>layer.getHeight())return new int[]{-1,-1,-1};
  int t=Float.isFinite(point[3])?Math.round(point[3])-loc[1]:b-dp(26);
  return new int[]{x,Math.max(0,Math.min(t,b)),b};
 }
 int menuWidth(){
  int width=layer.getWidth();
  int want=menu.mode==DeskMenu.Mode.PICK?panel.listWidth:dp(menu.mode==DeskMenu.Mode.SHELF?390:menu.mode==DeskMenu.Mode.ALTERNATE?520:342);
  return width<=0?want:Math.min(want,Math.max(1,width-2*dp(8)));
 }
 int lastHeight=-1,lastCount;
 DeskMenu.Mode lastMode;
 int menuCapacity(){
  int h=layer.getHeight();if(h<=0)return DeskMenu.PAGE;
  int[] pos=caret();
  int room=PopupBounds.room(h,pos[1],pos[2],dp(8),dp(132));
  if(lastHeight!=room||lastMode!=menu.mode){
   lastHeight=room;lastMode=menu.mode;lastCount=DeskPanel.capacity(this,menu,room);
  }
  return lastCount;
 }
 final Runnable resizeMenu=()->{
  if(menu!=null&&panel!=null&&this.layer!=null&&this.layer.isAttachedToWindow()&&
     (menu.capacity!=menuCapacity()||panel.getLayoutParams().width!=menuWidth())){
   frost.clear();drawMenu();
  }
 };
 void locateMenu(){
  if(panel==null||menu==null||layer==null||layer.getWidth()<1||layer.getHeight()<1||panel.getHeight()<1)return;
  if(menu.capacity!=menuCapacity()||panel.getLayoutParams().width!=menuWidth()){
   layer.removeCallbacks(resizeMenu);layer.post(resizeMenu);return;
  }
  int[] p=caret();
  PopupBounds bounds=new PopupBounds(layer.getWidth(),layer.getHeight(),dp(8),panel.getWidth(),panel.getHeight(),p[0],p[1],p[2]);
  panel.setTranslationX(bounds.x);panel.setTranslationY(bounds.y);
  frost.show(this,layer,panel,bar,menu,bounds.w,bounds.h);
 }
 void openShelf(){
  TreeMap<String,Object> ordered=new TreeMap<>();
  ordered.putAll(e.book);
  ArrayList<String> labels=new ArrayList<>(), values=new ArrayList<>();
  for(Map.Entry<String,Object> item:ordered.entrySet()){
   String value=String.valueOf(item.getValue());
   labels.add(item.getKey()+" · "+DeskMenu.preview(value,24));values.add(value);
  }
  shelfValues=values;menu=new DeskMenu(DeskMenu.Mode.SHELF,labels,0);displayMenu();
 }
 void selectMenu(int i){
  if(i<0||i>=menu.values.size())return;
  InputConnection connection=getCurrentInputConnection();if(connection==null){reset();return;}
  switch(menu.mode){
   case PICK:e.index=i;closeMenu();confirmChoice();return;
   case ALTERNATE:
    String chosen=alternatives.values.get(i);
    if(!alternatives.learnKeys.isEmpty()&&!chosen.equals(alternatives.rawValue)
       &&!chosen.equals(alternatives.phoneticValue))
     prefs.edit().putString(alternatives.learnKeys,chosen).apply();
    connection.commitText(alternatives.replace(i),1);reset();return;
   case SYMBOL:
    String symbol=menu.values.get(i);finish();connection.commitText(symbol,1);return;
   case SHELF:
    String value=shelfValues.get(i);finish();connection.commitText(value,1);return;
  }
 }
 boolean menuKey(int k,KeyEvent event){
  if(menu==null)return false;
  if(k==KeyEvent.KEYCODE_ESCAPE||k==KeyEvent.KEYCODE_BACK||k==KeyEvent.KEYCODE_GRAVE){closeMenu();if(e.raw.isEmpty()&&e.right.isEmpty())reset();else paint();return true;}
  if(event.isCtrlPressed()||event.isAltPressed()||event.isMetaPressed()){closeMenu();return false;}
  if(menu.mode==DeskMenu.Mode.SYMBOL&&k==KeyEvent.KEYCODE_SPACE){openShelf();return true;}
  if(k>=KeyEvent.KEYCODE_1&&k<=KeyEvent.KEYCODE_9){selectMenu(menu.number(k-KeyEvent.KEYCODE_0));return true;}
  if(k>=KeyEvent.KEYCODE_NUMPAD_1&&k<=KeyEvent.KEYCODE_NUMPAD_9){selectMenu(menu.number(k-KeyEvent.KEYCODE_NUMPAD_0));return true;}
  if(k==KeyEvent.KEYCODE_ENTER||k==KeyEvent.KEYCODE_NUMPAD_ENTER){selectMenu(menu.index);return true;}
  if(k==KeyEvent.KEYCODE_TAB||k==KeyEvent.KEYCODE_PAGE_UP||k==KeyEvent.KEYCODE_PAGE_DOWN){
   int dir=k==KeyEvent.KEYCODE_PAGE_UP||(k==KeyEvent.KEYCODE_TAB&&event.isShiftPressed())?-1:1;
   if(menu.mode==DeskMenu.Mode.SYMBOL)menu.category(dir);else menu.flip(dir);
   displayMenu();return true;
  }
  if(k>=KeyEvent.KEYCODE_DPAD_UP&&k<=KeyEvent.KEYCODE_DPAD_RIGHT){
   int stride=menu.stride();
   int d=k==KeyEvent.KEYCODE_DPAD_UP?-stride:k==KeyEvent.KEYCODE_DPAD_DOWN?stride:k==KeyEvent.KEYCODE_DPAD_LEFT?-1:1;
   menu.next(d);displayMenu();return true;
  }
  closeMenu();return false;
 }
 Strip bar,card;
 android.widget.FrameLayout layer;
 boolean floating;
 float[] point;

 boolean tracking;
 void stopTracking(){
  if(tracking&&getCurrentInputConnection()!=null)getCurrentInputConnection().requestCursorUpdates(0);
  tracking=false;point=null;
 }
 public void onWindowHidden(){closeMenu();removeLookup();stopTracking();hideCard();super.onWindowHidden();}
 public void onConfigurationChanged(android.content.res.Configuration config){
  closeMenu();removeLookup();stopTracking();hideCard();shift=false;used.clear();lastHeight=-1;
  super.onConfigurationChanged(config);
 }
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 void configure(){
  android.content.SharedPreferences settings=getSharedPreferences("settings",0);
  if(bar!=null&&card!=null){bar.theme(false);card.theme(true);}
  floating=settings.getBoolean("float",true);
  if(e!=null){
   e.personal=getSharedPreferences("personal",0).getAll();
   e.book=getSharedPreferences("book",0).getAll();
   e.custom.clear();
   for(String term:settings.getString("words","").split("[,，\\s]+"))
    if(term.length()>1&&term.length()<=32&&e.custom.size()<200)e.custom.add(term);
  }
 }
 void hideCard(){
  if(card!=null)card.setVisibility(View.INVISIBLE);
  if(bar!=null)bar.setAlpha(1);
 }
 public void onUpdateCursorAnchorInfo(CursorAnchorInfo info){
  super.onUpdateCursorAnchorInfo(info);
  point=null;
  if(!floating||skip||info==null||(info.getInsertionMarkerFlags()&CursorAnchorInfo.FLAG_HAS_INVISIBLE_REGION)!=0){hideCard();if(menu!=null||lookup!=null)place();return;}
  float[] p={info.getInsertionMarkerHorizontal(),info.getInsertionMarkerBottom(),info.getInsertionMarkerHorizontal(),info.getInsertionMarkerTop()};
  info.getMatrix().mapPoints(p);
  if(Float.isFinite(p[0])&&Float.isFinite(p[1])&&p[0]>=0&&p[1]>0)point=p;
  place();
 }
 public void onComputeInsets(Insets out){
  super.onComputeInsets(out);
  if(layer==null||!layer.isShown())return;
  int bottom=getWindow().getWindow().getDecorView().getHeight();
  out.contentTopInsets=bottom;
  out.visibleTopInsets=bottom;
  out.touchableInsets=Insets.TOUCHABLE_INSETS_REGION;
  out.touchableRegion.setEmpty();
  if(lookup!=null&&lookup.isShown()){
   int[] xy=new int[2];lookup.getLocationInWindow(xy);
   out.touchableRegion.set(xy[0],xy[1],xy[0]+lookup.getWidth(),xy[1]+lookup.getHeight());
  }
 }
 void place(){
  if(lookup!=null){locateLookup();return;}
  if(menu!=null){locateMenu();return;}
  if(layer==null||card==null||!layer.isAttachedToWindow()||point==null||!floating||e==null||
     (e.raw.isEmpty()&&e.right.isEmpty())){hideCard();return;}
  int[] loc=new int[2];layer.getLocationOnScreen(loc);
  int width=layer.getWidth(),height=layer.getHeight();
  int caretX=Math.round(point[0])-loc[0],bottom=Math.round(point[1])-loc[1];
  if(width<dp(160)||caretX<0||caretX>width||bottom<0||bottom>height){hideCard();return;}
  if(!card.getText().toString().equals(bar.getText().toString()))card.render(e,false);
  int max=Math.min(width-dp(16),dp(660));if(card.getMaxWidth()!=max)card.setMaxWidth(max);
  card.measure(View.MeasureSpec.makeMeasureSpec(width-dp(16),View.MeasureSpec.AT_MOST),0);
  int w=card.getMeasuredWidth(),h=card.getMeasuredHeight();
  int x=Math.max(dp(6),Math.min(caretX,width-w-dp(6)));
  int top=Float.isFinite(point[3])?Math.round(point[3])-loc[1]:bottom-dp(30);
  int y=bottom+dp(6);
  if(y+h>height-dp(8))y=top-h-dp(6);
  if(y<dp(6)){hideCard();return;}
  card.setTranslationX(x);card.setTranslationY(y);
  card.setVisibility(View.VISIBLE);bar.setAlpha(0);
 }
 private boolean destroyed;
 public void onDestroy(){destroyed=true;if(route!=null)route.stop();closeMenu();removeLookup();audio.close();hideCard();super.onDestroy();}
 android.content.SharedPreferences prefs;
 Set<Integer> used=new HashSet<>();
 KeyboardRoute route;
 public void onCreate(){
  super.onCreate();audio=new Dictionary.Audio(this);prefs=getSharedPreferences("fav",0);
  route=new KeyboardRoute(this);
  new Thread(()->{
   try{Engine loaded=new Engine(getAssets().open("lex"));new android.os.Handler(getMainLooper()).post(()->{if(destroyed)return;e=loaded;configure();});}
   catch(java.io.IOException ex){android.util.Log.e("Keys","Dictionary unavailable",ex);}
  }).start();
 }
 public boolean onEvaluateInputViewShown(){return false;}
 public boolean onEvaluateFullscreenMode(){return false;}
 public View onCreateCandidatesView(){
  layer=new android.widget.FrameLayout(this){
   protected void onMeasure(int w,int h){
    int available=View.MeasureSpec.getSize(h);
    if(available==0)available=getResources().getDisplayMetrics().heightPixels;
    super.onMeasure(w,View.MeasureSpec.makeMeasureSpec(available,View.MeasureSpec.EXACTLY));
   }
  };
  layer.setBackgroundColor(0);
  layer.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(v==layer) v.post(Ime.this::place);});
  bar=new Strip(this,false);
  layer.addView(bar,new android.widget.FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));
  card=new Strip(this,true);card.setVisibility(View.INVISIBLE);
  layer.addView(card,new android.widget.FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.LEFT));
  return layer;
 }
 void reset(){closeMenu();removeLookup();ctrlDown=lastCtrl=0;stopTracking();hideCard();if(e!=null){e.right=e.suffix="";e.parse("",Collections.emptyMap());}setCandidatesViewShown(false);}
 public void onStartInput(EditorInfo info,boolean restarting){
  super.onStartInput(info,restarting);shift=false;used.clear();reset();
  route.update();
  point=null;configure();
  int v=info.inputType&4080;
  skip=(info.inputType&15)!=1||v==128||v==144||v==224||v==16||v==32||v==208||(info.imeOptions&0x1000000)!=0;
 }
 public void onFinishInput(){point=null;reset();super.onFinishInput();}
 void paint(){
  android.text.SpannableString text=new android.text.SpannableString(e.display());
  if(text.length()>0)text.setSpan(new android.text.style.UnderlineSpan(),0,text.length(),33);
  InputConnection ic=getCurrentInputConnection();
  if(ic==null){reset();return;}
  ic.setComposingText(text,1);
  if(e.raw.isEmpty()&&e.right.isEmpty()){reset();return;}
  setCandidatesViewShown(true);
  if(bar!=null){
   bar.setVisibility(View.VISIBLE);bar.render(e,false);
   if(card!=null)card.render(e,false);
   if(floating){
    if(!tracking){
     tracking=ic!=null&&ic.requestCursorUpdates(InputConnection.CURSOR_UPDATE_IMMEDIATE|InputConnection.CURSOR_UPDATE_MONITOR);
     if(!tracking&&ic!=null&&!ic.requestCursorUpdates(InputConnection.CURSOR_UPDATE_IMMEDIATE))point=null;
    }
    bar.post(this::place);
   }
  }
 }
 final Map<String,String> favorites=new AbstractMap<String,String>(){
  public boolean containsKey(Object k){return prefs.contains((String)k);}
  public String get(Object k){return prefs.getString((String)k,null);}
  public Set<Map.Entry<String,String>> entrySet(){
   Map<String,String> copy=new HashMap<>();
   for(Map.Entry<String,?> item:prefs.getAll().entrySet())
    if(item.getValue() instanceof String)copy.put(item.getKey(),(String)item.getValue());
   return copy.entrySet();
  }
 };
 void parse(String s){closeMenu();e.parse(s,favorites);paint();}
 void finish(){
  InputConnection connection=getCurrentInputConnection();
  if(e!=null&&(!e.raw.isEmpty()||!e.right.isEmpty())&&connection!=null)connection.finishComposingText();
  reset();
 }
 // Space / candidate pick confirms only the current segment and keeps the
 // composition going (ASUS-style); Enter sends the whole composition.
 void confirmChoice(){
  if(!e.key.isEmpty()&&!e.choices.isEmpty())
   prefs.edit().putString(e.key,e.choices.get(e.index)).apply();
  if(e.confirmSegment(favorites))paint();else{paint();finish();}
 }
 public boolean onKeyUp(int k,KeyEvent ev){
  if((k==113||k==114)&&ctrlDown!=0){
   long now=ev.getEventTime();boolean tapped=now-ctrlDown<450&&!ev.isCanceled();ctrlDown=0;
   if(tapped&&lastCtrl!=0&&now-lastCtrl<=550){lastCtrl=0;query();return true;}
   lastCtrl=tapped?now:0;
  }
  if((k==59||k==60)&&shift){
   shift=false;finish();english=!english;
   android.widget.Toast.makeText(this,english?"英文":"中英混合",0).show();
  }
  return used.remove(k)||super.onKeyUp(k,ev);
 }
 public boolean onKeyDown(int k,KeyEvent ev){
  shift=false;
  if(e==null||skip||getCurrentInputConnection()==null)return super.onKeyDown(k,ev);
  if(k==113||k==114){
   ctrlDown=ev.getRepeatCount()==0&&!ev.isShiftPressed()&&!ev.isAltPressed()&&!ev.isMetaPressed()?ev.getEventTime():0;
   return super.onKeyDown(k,ev);
  }
  ctrlDown=lastCtrl=0;
  if(lookup!=null){
   if(k==111||k==4||k==66){dismissLookup();used.add(k);return true;}
   if(k==132||k==133){if(k==132)audio.play(entryWord);else saveEntry();used.add(k);return true;}
   dismissLookup();
  }else queryId++;
  if(k==59||k==60){shift=ev.hasNoModifiers()||ev.isShiftPressed()&&!ev.isCtrlPressed()&&!ev.isAltPressed()&&!ev.isMetaPressed();return super.onKeyDown(k,ev);}
  if(k>=KeyEvent.KEYCODE_F4&&k<=KeyEvent.KEYCODE_F12&&ev.hasNoModifiers()){
   android.content.SharedPreferences settings=getSharedPreferences("settings",0);
   int[] bindings=new int[3];
   for(int i=0;i<3;i++)bindings[i]=settings.getInt(Bindings.keys[i],0);
   int action=Bindings.match(k,bindings);
   if(action>=0){
    used.add(k);if(ev.getRepeatCount()!=0)return true;
    closeMenu();
    if(action==0)query();
    else if(action==1){menu=DeskMenu.symbols();displayMenu();}
    else openShelf();
    return true;
   }
  }
  if(menuKey(k,ev)){used.add(k);return true;}
  if(!english&&!ev.isAltPressed()&&!ev.isMetaPressed()){
   if(ev.isCtrlPressed()){
    String punctuation=DeskMenu.punctuation(keyChar((char)ev.getUnicodeChar(0)));
    if(!punctuation.isEmpty()){finish();getCurrentInputConnection().commitText(punctuation,1);used.add(k);return true;}
   }
   if(k==KeyEvent.KEYCODE_GRAVE&&!ev.isCtrlPressed()){
    menu=DeskMenu.symbols();displayMenu();used.add(k);return true;
   }
  }
  if(english||ev.isCtrlPressed()||ev.isAltPressed()||ev.isMetaPressed()){finish();return super.onKeyDown(k,ev);}
  if(handle(k,ev)){used.add(k);return true;}
  finish();return super.onKeyDown(k,ev);
 }
 char keyChar(char c){
  // 三星實體鍵盤選注音佈局時，按鍵送來的是注音符號（例如 ㄕ、ˋ）而非 ASCII，對應回按鍵碼。
  int i=c>127?Engine.Z.indexOf(c):-1;
  return i>=0?Engine.KEYS.charAt(i):c;
 }
 boolean handle(int k,KeyEvent event){
  String r=e.raw;int n=e.choices.size();
  if(!r.isEmpty()||!e.right.isEmpty()){
   if(k==KeyEvent.KEYCODE_DPAD_RIGHT&&e.right.isEmpty()&&!e.suggest().isEmpty()){
    getCurrentInputConnection().commitText(e.accept(),1);reset();return true;
   }
   if(k==21||k==22){
    e.move(k==21,favorites);paint();return true;
   }
   if(k==112&&!e.right.isEmpty()){
    String keep=e.raw;
    int len=1;
    while(len<e.right.length()&&"6347_".indexOf(e.right.charAt(len-1))<0)len++;
    if(!e.dict.containsKey(e.right.substring(0,len)))len=1;
    String rest=e.right.substring(len);
    e.suffix="";e.parseInner(rest,favorites);e.suffix=e.left();e.right=rest;parse(keep);return true;
   }
   if(k==111){getCurrentInputConnection().setComposingText("",1);reset();return true;}
   if(k==67){if(r.isEmpty())return true;parse(r.substring(0,r.length()-1));return true;}
   if(k==66){finish();return true;}
   if(k==KeyEvent.KEYCODE_DPAD_DOWN){
    if(n>0){menu=new DeskMenu(DeskMenu.Mode.PICK,e.choices,e.index);displayMenu();}
    return true;
   }
   if(k==KeyEvent.KEYCODE_DPAD_UP){
    alternatives=e.alternatives(favorites);
    if(!alternatives.values.isEmpty()){
     menu=new DeskMenu(DeskMenu.Mode.ALTERNATE,alternatives.values,0);displayMenu();
    }
    return true;
   }
   if(k==61&&!e.suggest().isEmpty()){
    getCurrentInputConnection().commitText(e.accept(),1);reset();return true;
   }
  }
  char c=keyChar((char)event.getUnicodeChar());
  if(c==' '){
   if(e.firstTone()){parse(r+"_");return true;}
   if(!e.choices.isEmpty()&&e.pending.isEmpty()){confirmChoice();return true;}
   if(e.shortEnglish()&&!e.tail.equals(e.pending)){
    e.tail=e.pending;paint();
   }
   return false;
  }
  if(Engine.KEYS.indexOf(c)<0&&!(c>='A'&&c<='Z'))return false;
  if(r.isEmpty()&&e.right.isEmpty()&&!Character.isLetter(c)&&!e.prefix.contains(""+c)&&!e.starts(c))return false;
  if(r.length()>=128||(r.length()>=60&&e.right.isEmpty()&&e.pending.isEmpty())){finish();r="";}
  parse(r+c);return true;
 }
}
