s=open('src/tw/keys/Ime.java').read()
open('Probe.java','w').write('''package tw.keys;
import java.util.*;
public class Probe {
 Engine e; DeskMenu menu; Engine.Alternates alternatives; List<String> shelfValues=new ArrayList<>(); String done="";
 @SuppressWarnings("serial") class Prefs extends HashMap<String,String>{Map<String,String> getAll(){return this;}} Prefs prefs=new Prefs(); Prefs favorites=prefs;
 class KeyEvent {
  static final int KEYCODE_DPAD_UP=19,KEYCODE_DPAD_DOWN=20,KEYCODE_DPAD_LEFT=21,KEYCODE_DPAD_RIGHT=22;
  static final int KEYCODE_ESCAPE=111,KEYCODE_BACK=4,KEYCODE_GRAVE=68,KEYCODE_SPACE=62;
  static final int KEYCODE_0=7,KEYCODE_1=8,KEYCODE_9=16,KEYCODE_NUMPAD_0=144,KEYCODE_NUMPAD_1=145,KEYCODE_NUMPAD_9=153;
  static final int KEYCODE_ENTER=66,KEYCODE_NUMPAD_ENTER=160,KEYCODE_TAB=61,KEYCODE_PAGE_UP=92,KEYCODE_PAGE_DOWN=93;
  char c; int getUnicodeChar(){return c;}
  boolean isShiftPressed(){return false;} boolean isCtrlPressed(){return false;}
  boolean isAltPressed(){return false;} boolean isMetaPressed(){return false;}
 }
 void closeMenu(){menu=null;alternatives=null;shelfValues=new ArrayList<>();}
 void displayMenu(){}
 void openShelf(){shelfValues=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();
  for(Map.Entry<String,?> item:new TreeMap<>(e.book).entrySet()){labels.add(item.getKey());shelfValues.add(item.getValue().toString());}
  menu=new DeskMenu(DeskMenu.Mode.SHELF,labels,0);
 }
 boolean composing; void paint(){}
 void parse(String s){closeMenu();e.parse(s,prefs);}
 void finish(){done+=e.display();reset();}
 void choose(){prefs.put(e.key,e.choices.get(e.index));finish();}
 InputConnection getCurrentInputConnection(){return new InputConnection();}
 class InputConnection {void commitText(String t,int x){done+=t;} void setComposingText(String t,int x){}}
 void commitText(String t,int x){done+=t;}
 void reset(){e.right=e.suffix="";parse("");}
 int count,bad;
 void test(String keys,String want){
  count++;done="";reset();
  for(char c:keys.toCharArray()){
   KeyEvent ev=new KeyEvent();ev.c=c;
   int k=c=='⌦'?112:c=='←'?21:c=='↓'?20:c=='↑'?19:c=='→'?22:c=='↵'?66:c=='⌫'?67:c=='⎋'?111:c=='⇥'?61:c==' '?62:Character.isDigit(c)?7+c-'0':29+Character.toLowerCase(c)-'a';
   if("⌦←↓↑→↵⌫⎋⇥".indexOf(c)>=0)ev.c=0;
   if(menuKey(k,ev))continue;
   if(c==96){menu=DeskMenu.symbols();continue;}
   if(!handle(k,ev)){finish();done+=c;}
  }
  String got=done+e.display();if(!got.equals(want))bad++;
  System.out.println((got.equals(want)?"OK ":"FAIL ")+keys+" ["+got+"] expected ["+want+"]");
 }
 void run()throws Exception{
 e=new Engine(new java.io.FileInputStream("src/assets/lex"));
 test("su3cl3↵","你好");test("rup wu0 ","今天");test("su3cl3Python","你好Python");
 test("Python su3cl3","Python 你好");test("Pythonsu3cl3","Python你好");
 test("su3cl3Pythonji3","你好Python我");test("Pyt⇥","Python");
 test("su3cl3⌫3","你好");test("su3cl3⎋","");test("su3↓→↵","妳");test("su3","妳");test("su3↓2","你");
 test("su3↓→⎋","你");test("hello world ","hello world ");test("I ","I ");test("a ","a ");test("go ","go ");test("AI ","AI ");test("Android Studio ","Android Studio ");test("1234 ","1234 ");test("su3cl3↓2","妳好");test("su3cl3","妳好");
 test("Pythonrup wu0 ","Python今天");test("GitHubji3","GitHub我");test("Javaji3⌫3","Java我");
 prefs.clear();
 test("keyboardsu3cl3","keyboard你好");test("universityji3","university我");test("notebookrup wu0 ","notebook今天");
 test("Pythno⇥","Python");test("Andriod⇥","Android");test("Andriod↵","Andriod");
 test("su3cl3⇥","你好嗎");test("su3cl3←↓2","妳好");prefs.clear();
 test("su3cl3←→↵","你好");test("su3cl3←⎋","");test("su3cl3←⌫3","你好");
 test("su3cl3←←ji3↵","我你好");test("ji3rup wu0 ","我今天");
 e.custom.add("MyProject");test("MyPro⇥","MyProject");test("MyProjectji3","MyProject我");
 test("w8 g4vm,6ao4","她是學妹");test("w8 g4vm,62u4","他是學弟");
 test("au/6tj06⇥","銘傳大學");test("yji4u,6⇥","作業");
 test("abbott ","abbott ");test("sl4b; b; ","鬧嚷嚷");
 test("su3cl3←⌦","你");test("rup wu0 ←⌦","今");test("i l ←6⌦","喔6");test("su3cl3←←⌦","好");test("Python←⌦","Pytho");
 e.personal=Collections.singletonMap("mcu","銘傳大學");test("mcu⇥","銘傳大學");test("mcu↵","mcu");
 e.book=Collections.singletonMap("mail","您好，這是一封測試信。\\n謝謝！");test("//mail⇥","您好，這是一封測試信。\\n謝謝！");test("//mail⎋","");test("//mail⌫l⇥","您好，這是一封測試信。\\n謝謝！");test("//other↵","//other");
 prefs.clear();
 test("su3cl3→","你好嗎");test("su3cl3↑2","su3cl3");test("su3cl3←↑3","你ㄏㄠˇ");
 test("su3cl3←→→","你好嗎");test("su3cl3↓⎋↵","你好");
 test("su3cl3`1","你好，");test("`⇥1","「");test("` 1","您好，這是一封測試信。\\n謝謝！");
 e.book=Collections.emptyMap();test("` ⎋su3cl3","你好");
 prefs.clear();test("g4↓↓↵","事");prefs.clear();test("g4↓↓↑↵","是");prefs.clear();test("g4↓2","事");prefs.clear();test("g4↓⎋↵","是");
 prefs.clear();
 test("su3lc3⇥","你好");test("su3ccl3→","你好");test("su3vl3⇥","你好");
 test("yji4,u4⇥","作業");test("yji4uu,4→","作業");test("rup wu0 su3lc3⇥","今天你好");
 test("su3lc3↵","你lc3");test("su3lc3⎋","");test("su3lc3⌫⌫⌫cl3↵","你好");
 test("su3dl3↵","你考");test("su3xl3↵","你老");
 test("Python3→","Python3");test("Java7→","Java7");test("GitHub4→","GitHub4");
 test("t/6g4d9 z8 ↵","程式開發");test("t/6g4hk4g4↵","程式測試");
 test("t/6g4ej/ t/6g ↵","程式工程師");test("t/6g4ru,4au04↵","程式介面");
 test("t/6g4↵","城市");test("gp 2j4⇥","深度學習");test("vul4m06→","校園大使");
 test("fu6ai41l4⇥","期末報告");test("y xul4w04⇥","資料探勘");test("g6wu3ru04⇥","實體鍵盤");
 test("t/6g4gk4⇥","程式設計");test("su3lc3←→⇥","你好");
 prefs.clear();
 test("Python3su3cl3↵","Python3你好");test("Java17su3↵","Java17你");
 test("Python3.12su3↵","Python3.12你");test("su3Java17cl3↵","你Java17好");
 test("su3cl3su3cl3su3cl3su3cl3su3cl3su3cl3su3cl3su3cl3su3cl3su3cl3su3cl3su3cl3su3cl3↵","你好你好你好你好你好你好你好你好你好你好你好你好你好");
 prefs.clear();
 test("e04↵","幹");test("e04↓2","淦");prefs.clear();
 test("e04↓⎋↵","幹");test("e04⌫4↵","幹");test("e0⌫⎋","");
 test("su3cl3↵","你好");test("e0 ↵","乾");
 System.out.println(count+" cases "+bad+" failed");
 if(bad>0)throw new AssertionError();
 }
 public static void main(String[] args)throws Exception{new Probe().run();}
'''+s[s.index(' void selectMenu('):s.index(' Strip bar,card;')]+s[s.index(' boolean handle('):])
