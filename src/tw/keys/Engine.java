package tw.keys;
import java.io.*;
import java.util.*;
public class Engine {
 static final String KEYS="1qaz2wsxedcrfv5tgbyhnujm8ik,9ol.0p;/-6347";
 static final String Z="ㄅㄆㄇㄈㄉㄊㄋㄌㄍㄎㄏㄐㄑㄒㄓㄔㄕㄖㄗㄘㄙㄧㄨㄩㄚㄛㄜㄝㄞㄟㄠㄡㄢㄣㄤㄥㄦˊˇˋ˙";
 final Lexicon dict;
 final Set<String> prefix=new HashSet<>();
 final List<String> english;
 final Map<String,Integer> pairs=new HashMap<>();
 final Map<String,String> continuation=new HashMap<>();
 final LinkedHashSet<String> custom=new LinkedHashSet<>();
 public Engine(InputStream file)throws IOException{
  dict=new Lexicon(file,this);english=dict.english;
 }
 static boolean single(String k){
  for(int i=0;i<k.length()-1;i++)if("6347_".indexOf(k.charAt(i))>=0)return false;
  return true;
 }
 boolean known(String w){
  if(w.length()<2)return false;
  for(String t:terms)if(t.equalsIgnoreCase(w))return true;
  for(String t:custom)if(t.equalsIgnoreCase(w))return true;
  return dict.search(w.toLowerCase(Locale.ROOT))>=0;
 }
 boolean firstTone(){
  if(dict.containsKey(pending+"_"))return true;
  if(known(pending))return false;
  for(int i=Math.max(2,pending.length()-3);i<pending.length();i++)
   if(dict.containsKey(pending.substring(i)+"_")&&known(pending.substring(0,i)))return true;
  return false;
 }
 String raw="",before="",key="",tail="";
 List<String> choices=new ArrayList<>();
 int index=0;
 String right="",suffix="";
 String lockedKeys="",lockedText="";
 String left(){return before+(choices.isEmpty()?"":choices.get(index))+tail;}
 String display(){return left()+suffix;}
 void move(boolean back,Map<String,?> prefs){
  String all=raw+right;int at=raw.length();
  if(back){
   if(at==0)return;
   at--;
   if(!pending.isEmpty()&&"6347_".indexOf(all.charAt(at))>=0){
    right=all.substring(at);suffix=renderIsolated(right,prefs);parse(all.substring(0,at),prefs);return;
   }
   if("6347_".indexOf(all.charAt(at))>=0){
    while(at>0&&"6347_".indexOf(all.charAt(at-1))<0){
     int prior=at-1;
     while(prior>0&&"6347_".indexOf(all.charAt(prior-1))<0)prior--;
     if(known(all.substring(prior,at))&&dict.containsKey(all.substring(at,raw.length())))break;
     at--;
    }
   }
  }else{
   if(at==all.length())return;
   int stop=at;
   while(stop<all.length()&&"6347_".indexOf(all.charAt(stop))<0)stop++;
   if(stop<all.length()&&dict.containsKey(all.substring(at,stop+1)))at=stop+1;else at++;
  }
  right=all.substring(at);suffix="";
  parseInner(right,prefs);String shown=left();
  parse(all.substring(0,at),prefs);suffix=shown;
 }
 void parse(String input,Map<String,?> prefs){
  if(input.isEmpty())lockedKeys=lockedText="";
  if(!lockedKeys.isEmpty()){
   if(input.startsWith(lockedKeys)){
    parseInner(input.substring(lockedKeys.length()),prefs);
    before=lockedText+before;raw=input;return;
   }
   // Cursor or backspace inside the confirmed part: show it unlocked but keep
   // the lock, so returning to the end restores the confirmed choices.
   if(lockedKeys.startsWith(input)){parseInner(input,prefs);return;}
   lockedKeys=lockedText="";
  }
  parseInner(input,prefs);
 }
 // Confirm the current segment (space / candidate pick) without sending the
 // composition, like ASUS Smart Input: the confirmed text stays underlined
 // and editable until Enter, and later segments cannot change it.
 boolean confirmSegment(Map<String,?> prefs){
  if(!right.isEmpty()||choices.isEmpty()||!pending.isEmpty())return false;
  lockedKeys=raw;lockedText=left();parse(raw,prefs);return true;
 }
 void parseInner(String input,Map<String,?> prefs){
  raw=input;before=key=tail="";choices.clear();index=0;
  if(input.startsWith("//")){pending=tail=input;return;}
  String pending="";List<String> parts=new ArrayList<>();
  for(int pos=0;pos<input.length();pos++){
   char c=input.charAt(pos);
   if(pending.isEmpty()){
    // Keep a product version intact when the next syllable is complete.
    if(Character.isUpperCase(c)){
     int v=pos;
     while(v<input.length()&&Character.isLetter(input.charAt(v)))v++;
     if(v-pos>=3&&v<input.length()&&Character.isDigit(input.charAt(v))){
      for(String term:terms)if(term.equalsIgnoreCase(input.substring(pos,v))){
       do{
        while(v<input.length()&&Character.isDigit(input.charAt(v)))v++;
        if(v+1>=input.length()||input.charAt(v)!='.'||!Character.isDigit(input.charAt(v+1)))break;
        v++;
       }while(true);
       if(v<input.length()&&Character.isLetter(input.charAt(v))){
        for(int end=v+2;end<=Math.min(input.length(),v+4);end++){
         if(!dict.containsKey(input.substring(v,end)))continue;
         parseInner(input.substring(0,pos),prefs);
         String prefixText=left()+input.substring(pos,v);
         parseInner(input.substring(v),prefs);before=prefixText+before;raw=input;return;
        }
       }
       break;
      }
     }
    }
    int stop=pos;
    while(stop<input.length()&&"6347_".indexOf(input.charAt(stop))<0)stop++;
    for(int next=Math.max(pos+2,stop-3);stop<input.length()&&next<stop;next++){
     if(!known(input.substring(pos,next)))continue;
     String rest=input.substring(next);
     int j=stop-next;
     if(j==rest.length()||!dict.containsKey(rest.substring(0,j+1)))continue;
     parseInner(input.substring(0,pos),prefs);
     String left=left()+input.substring(pos,next);
     parseInner(rest,prefs);before=left+before;raw=input;return;
    }
   }
   pending+=c;
   if(dict.containsKey(pending)){parts.add(pending);pending="";}
  }
  // Dynamic programming over syllable boundaries. Penalize unnecessary word breaks.
  int size=parts.size();
  int[] path=new int[size];double[] score=new double[size+1];
  for(int i=size-1;i>=0;i--){
   score[i]=Double.NEGATIVE_INFINITY;
   String k="";
   for(int j=i;j<Math.min(i+6,size);j++){
    k+=parts.get(j);String entry=dict.get(k);if(entry==null)continue;
    double v=score[j+1]+Integer.parseInt(entry.substring(entry.lastIndexOf('\t')+1))*0.065-12+3*(j-i);
    if(prefs.containsKey(k))v+=1;
    if(v>score[i]){score[i]=v;path[i]=j+1;}
   }
  }
  for(int i=0;i<size;i=path[i]){
   String best=String.join("",parts.subList(i,path[i]));
   String entry=dict.get(best);
   ArrayList<String> words=new ArrayList<>(Arrays.asList(entry.substring(0,entry.indexOf('\t')).split(" ")));
   String fav=(String)prefs.get(best);
   if(!before.isEmpty()&&words.size()>1){
    String prev=before.substring(before.length()-1);
    double max=-1;int pick=0;
    for(int j=0;j<Math.min(8,words.size());j++){
     double rank=Math.log1p(pairs.getOrDefault(prev+words.get(j).charAt(0),0))-2.2*j;
     if(rank>max){pick=j;max=rank;}
    }
    if(pick>0)words.add(0,words.remove(pick));
   }
   if(best.equals("t/6g4")&&words.contains("程式")&&path[i]<size){
    String next=String.join("",parts.subList(path[i],Math.min(size,path[i]+2)));
    if(next.equals("gk4")||next.equals("d9_z8_")||next.equals("hk4g4")||next.equals("ej/_t/6")||next.equals("ru,4au04")){
     words.remove("程式");words.add(0,"程式");
    }
   }
   if(path[i]==size){
    String preferred="";
    if(best.equals("ru04")&&before.endsWith("實體"))preferred="鍵";
    if(best.equals("gk4")&&before.endsWith("程式"))preferred="設";
    if(!preferred.isEmpty()&&words.remove(preferred))words.add(0,preferred);
   }
   if(fav!=null&&words.remove(fav))words.add(0,fav);
   if(path[i]==size){key=best;choices.addAll(words);}
   else before+=words.get(0);
  }
  // Prefer an explicit personal choice over the optional pronoun heuristic.
  if(before.startsWith("他是")&&!prefs.containsKey("w8_g4")&&!prefs.containsKey("w8_")){
   String line=left();
   if(line.matches("他是(我的|我|一位|一個)?(學妹|學姊|妹妹|姊姊|姐姐|女生).*"))before="她"+before.substring(1);
   if(line.matches("他是(我的|我|一隻)?(小狗|小貓|狗狗|貓咪).*"))before="牠"+before.substring(1);
  }
  this.pending=pending;
  tail=pending;
  if(prefix.contains(pending)){
   tail="";for(char c:pending.toCharArray())tail+=Z.charAt(KEYS.indexOf(c));
  }
 }
 static final class Alternates {
  final String prefix,suffix,learnKeys,rawValue,phoneticValue;
  final List<String> values;
  Alternates(String prefix,String suffix,List<String> values,String learnKeys,String rawValue,String phoneticValue){
   this.prefix=prefix;this.suffix=suffix;this.values=values;
   this.learnKeys=learnKeys;this.rawValue=rawValue;this.phoneticValue=phoneticValue;
  }
  String replace(int i){return prefix+values.get(i)+suffix;}
 }
 String renderIsolated(String input,Map<String,?> prefs){
  String a=raw,b=before,k=key,t=tail,p=pending,r=right,s=suffix;
  int selected=index;List<String> previous=new ArrayList<>(choices);
  try {right=suffix="";parseInner(input,prefs);return left();}
  finally {raw=a;before=b;key=k;tail=t;pending=p;right=r;suffix=s;index=selected;choices.clear();choices.addAll(previous);}
 }
 Alternates alternatives(Map<String,?> prefs){
  String keys,value,prefix,suffixText;
  LinkedHashSet<String> entries=new LinkedHashSet<>();
  if(!right.isEmpty()){
   int end=0;
   while(end<right.length()&&"6347_".indexOf(right.charAt(end))<0)end++;
   if(end<right.length()&&dict.containsKey(right.substring(0,end+1)))end++;
   else {
    end=0;while(end<right.length()&&Character.isLetter(right.charAt(end)))end++;
    if(end==0)end=1;
   }
   keys=right.substring(0,end);prefix=left();suffixText=renderIsolated(right.substring(end),prefs);
   value=renderIsolated(keys,prefs);
   String matches=dict.get(keys);
   if(matches!=null)entries.addAll(Arrays.asList(matches.substring(0,matches.indexOf('\t')).split(" ")));
  }else if(!pending.isEmpty()){
   keys=pending;value=tail;prefix=before+(choices.isEmpty()?"":choices.get(index));suffixText=suffix;
   String matches=dict.get(keys+"_");
   if(matches!=null)entries.addAll(Arrays.asList(matches.substring(0,matches.indexOf('\t')).split(" ")));
  }else if(!choices.isEmpty()){
   keys=key;value=choices.get(index);prefix=before;suffixText=suffix;entries.addAll(choices);
  }else return new Alternates("","",Collections.emptyList(),"","","");
  LinkedHashSet<String> options=new LinkedHashSet<>();
  String rawValue="",phoneticValue="";
  if(!value.isEmpty())options.add(value);
  if(!keys.isEmpty()){
   rawValue=keys.replace('_',' ');
   options.add(rawValue);
   StringBuilder phonetic=new StringBuilder();
   for(char c:keys.toCharArray()){
    int n=KEYS.indexOf(c);
    if(n>=0)phonetic.append(Z.charAt(n));
    else if(c!='_')phonetic.append(c);
   }
   phoneticValue=phonetic.toString();
   if(phonetic.length()>0)options.add(phoneticValue);
  }
  options.addAll(entries);
  String learnKeys=dict.containsKey(keys)?keys:"";
  return new Alternates(prefix,suffixText,new ArrayList<>(options),learnKeys,rawValue,phoneticValue);
 }
 static final String[] terms="Android Studio|Android|APP|Python|Firebase|GitHub|Samsung|Java|Canva|Moodle|PowerPoint|UNIGENT|ChatGPT|Google|Kotlin|Windows|DeX|Notion|Instagram|LINE|Threads|OpenAI|TypeScript|JavaScript|Bluetooth|Crosswalk|Logitech|NUVA|E-BOND|Excel|Spotify|Android|Photoshop|Illustrator|Figma|Discord|Telegram|Taiwan".split("[|]");
 String pending="";
 boolean shortEnglish(){return pending.matches("[a-zA-Z]+")&& !dict.containsKey(pending+"_");}
 // Suggest a repair only for a malformed final syllable in a known two-syllable word.
 // Never change the composition on Enter, or discard a valid word or selected prefix.
 String repair(){
  if(!right.isEmpty()||!suffix.isEmpty()||pending.isEmpty()||pending.length()>10||
     raw.startsWith("//")||index!=0)return "";
  String tones="6347_";
  int end=pending.length()-1;
  if(tones.indexOf(pending.charAt(end))<0)return "";
  int split=-1;
  for(int i=0;i<end;i++)if(tones.indexOf(pending.charAt(i))>=0){
   if(split!=-1)return "";
   split=i;
  }
  String good,bad,lead;
  boolean first=split>=0;
  if(first){
   bad=pending.substring(0,split);good=pending.substring(split+1);
   if(!single(good)||!dict.containsKey(good))return "";
   lead=before+(choices.isEmpty()?"":choices.get(index));
  }else{
   if(key.isEmpty()||!single(key)||!raw.endsWith(key+pending))return "";
   bad=pending.substring(0,end);good=key;lead=before;
  }
  if(bad.length()<1||bad.length()>4||known(bad)||!bad.matches("[a-z0-9,.;/-]+"))return "";
  String tone=pending.substring(first?split:end,(first?split:end)+1);
  Set<String> edits=new LinkedHashSet<>();
  String[] rows={"1234567890-","qwertyuiop","asdfghjkl;","zxcvbnm,./"};
  for(int i=0;i<bad.length();i++){
   String a=bad.substring(0,i),b=bad.substring(i+1);
   char ch=bad.charAt(i);
   if(!b.isEmpty()){
    if(ch==b.charAt(0))edits.add(a+b);
    else edits.add(a+b.charAt(0)+ch+b.substring(1));
   }
   for(String row:rows){
    int pos=row.indexOf(ch);if(pos<0)continue;
    if(pos>0)edits.add(a+row.charAt(pos-1)+b);
    if(pos+1<row.length())edits.add(a+row.charAt(pos+1)+b);
   }
  }
  int best=34;String result="";
  for(String edit:edits){
   String part=edit+tone;
   if(!single(part)||!dict.containsKey(part))continue;
   String entry=dict.get(first?part+good:good+part);
   if(entry==null)continue;
   int score=Integer.parseInt(entry.substring(entry.lastIndexOf('\t')+1));
   if(score==best){result="";continue;}
   if(score>best){best=score;result=entry.split("[ \\t]",2)[0];}
  }
  return result.isEmpty()?"":lead+result;
 }
 boolean typo(String a,String b){
  if(a.equals(b)||Math.abs(a.length()-b.length())>1)return false;
  if(a.length()>b.length())return typo(b,a);
  int i=0;while(i<a.length()&&a.charAt(i)==b.charAt(i))i++;
  if(a.length()<b.length())return a.substring(i).equals(b.substring(i+1));
  if(a.substring(i+1).equals(b.substring(i+1)))return true;
  return i+1<a.length()&&a.charAt(i)==b.charAt(i+1)&&a.charAt(i+1)==b.charAt(i)&&a.substring(i+2).equals(b.substring(i+2));
 }
 String correction(){
  if(!pending.isEmpty())return repair();
  if(!pending.isEmpty()||!suffix.isEmpty())return "";
  int end=raw.length();if(end<4)return "";
  int count=0,start=end-1;
  while(start>=0){
   if("6347_".indexOf(raw.charAt(start))>=0&&++count==3)break;
   start--;
  }
  String last=raw.substring(start+1);
  if(last.matches(".*[A-Z].*")||count<2||!single(key)||!last.endsWith(key)||dict.containsKey(last))return "";
  int best=54;String suggestion="";
  for(int i=0;i<last.length();i++){
   if("6347_".indexOf(last.charAt(i))<0)continue;
   for(char tone:"6347_".toCharArray()){
    String alt=last.substring(0,i)+tone+last.substring(i+1);
    String match=dict.get(alt);if(match==null)continue;
    int score=Integer.parseInt(match.substring(match.lastIndexOf('\t')+1));
    if(score>best){best=score;suggestion=match.split("[ \t]")[0];}
   }
  }
  if(suggestion.isEmpty()||left().codePointCount(0,left().length())<2)return "";
  return left().substring(0,left().offsetByCodePoints(left().length(),-2))+suggestion;
 }
 Map<String,?> personal=Collections.emptyMap(),book=Collections.emptyMap();
 boolean starts(char c){for(String k:personal.keySet())if(k.startsWith(""+c))return true;return c=='/';}
 String expansion(){
  if(!right.isEmpty())return "";
  String code=raw.toLowerCase(Locale.ROOT);
  Object value=code.startsWith("//")?book.get(code.substring(2)):personal.get(code);
  return value==null?"":value.toString();
 }
 String accept(){
  String value=expansion();if(!value.isEmpty())return value;
  String fix=correction();
  return fix.isEmpty()?before+(choices.isEmpty()?"":choices.get(index))+suggest()+suffix:fix;
 }
 String suggest(){
  if(!right.isEmpty())return "";
  String value=expansion();
  if(!value.isEmpty()){
   String preview=value.replace('\n',' ').replace('\r',' ');
   return preview.length()>18?preview.substring(0,preview.offsetByCodePoints(0,Math.min(16,preview.codePointCount(0,preview.length()))))+"…":preview;
  }
  if(raw.startsWith("//"))return "";
  String fix=correction();if(!fix.isEmpty())return fix;
  if(pending.isEmpty()){
   String d=left();
   if(d.isEmpty())return "";
   if(d.endsWith("深度"))return "學習";
   if(d.endsWith("資料探"))return "勘";
   if(d.endsWith("校園"))return "大使";
   if(d.endsWith("實體鍵"))return "盤";
   if(d.endsWith("期末報"))return "告";
   if(d.endsWith("程式設"))return "計";
   if(d.endsWith("銘傳"))return "大學";
   if(d.endsWith("人工"))return "智慧";
   if(d.endsWith("你好"))return "嗎";
   return continuation.getOrDefault(d.substring(d.length()-1),"");
  }
  if(pending.length()<2)return "";
  String q=pending.toLowerCase(Locale.ROOT);
  for(String w:custom)if(w.length()>q.length()&&w.regionMatches(true,0,q,0,q.length()))return w;
  for(String w:terms)if(w.length()>q.length()&&w.regionMatches(true,0,q,0,q.length()))return w;
  if(known(q))return "";
  if(q.length()>=4&&q.matches("[a-z]+")){
   for(String w:terms)if(typo(q,w.toLowerCase(Locale.ROOT)))return w;
   for(String w:custom)if(typo(q,w.toLowerCase(Locale.ROOT)))return w;
  }
  if(q.length()<3)return "";
  int start=-dict.search(q)-1;
  String best="";
  for(int i=Math.max(0,start);i<english.size()&&i<start+80;i++){
   String w=english.get(i);if(!w.startsWith(q))break;
   if(best.isEmpty()||w.length()<best.length())best=w;
  }
  return best.isEmpty()?"":pending+best.substring(q.length());
 }
}
