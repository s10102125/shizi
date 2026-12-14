package tw.keys;

import java.util.*;

final class DeskMenu {
 enum Mode { PICK, ALTERNATE, SYMBOL, SHELF }
 static final int PAGE=9, COLS=3;
 static final String[] GROUPS={"中文標點","括號引號","數學單位","方向符號"};
 static final String[][] SYMBOLS={
  {"，","。","、","；","：","？","！","…","—","～","．","·"},
  {"「","」","『","』","（","）","《","》","【","】","〔","〕","〈","〉","“","”"},
  {"＋","－","×","÷","＝","％","°","℃","±","≠","≤","≥","√","π","∞","㎡"},
  {"←","↑","→","↓","↔","↕","✓","★","◆","○","●","※","◎","☆","□"}
 };
 final Mode mode;
 List<String> values;
 int index,group;
 int capacity=PAGE;
 DeskMenu(Mode mode,List<String> values,int index){
  this.mode=mode;
  this.values=new ArrayList<>(values);
  this.index=Math.max(0,Math.min(index,values.size()-1));
 }
 static DeskMenu symbols(){return new DeskMenu(Mode.SYMBOL,Arrays.asList(SYMBOLS[0]),0);}
 int stride(){return mode==Mode.PICK||mode==Mode.SHELF?1:COLS;}
 int base(){return index/capacity*capacity;}
 int pages(){return Math.max(1,(values.size()+capacity-1)/capacity);}
 int page(){return index/capacity+1;}
 int number(int digit){int next=base()+digit-1;return digit>=1&&digit<=capacity&&next<values.size()?next:-1;}
 void next(int delta){if(!values.isEmpty())index=Math.floorMod(index+delta,values.size());}
 void flip(int delta){
  if(values.isEmpty())return;
  int p=Math.floorMod(page()-1+delta,pages());
  index=Math.min(p*capacity+index%capacity,values.size()-1);
 }
 void category(int delta){
  group=Math.floorMod(group+delta,GROUPS.length);
  values=new ArrayList<>(Arrays.asList(SYMBOLS[group]));index=0;
 }
 static String punctuation(char c){
  switch(c){
   case ',':return "，";case '.':return "。";case '/':return "？";
   case ';':return "；";case '\'':return "、";case '[':return "「";case ']':return "」";
   case '-':return "－";case '=':return "＝";case '\\':return "、";
   default:return "";
  }
 }
 static String preview(String s,int max){
  s=s.replaceAll("\\s+"," ").trim();
  int count=s.codePointCount(0,s.length());
  return count>max?s.substring(0,s.offsetByCodePoints(0,max))+"…":s;
 }
}
