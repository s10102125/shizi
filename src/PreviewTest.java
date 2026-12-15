package tw.keys;
import java.io.*;
import java.util.*;
public class PreviewTest{
 static Engine e;
 static void check(String keys,String preview,String body,boolean hidden){
  e.parse(keys,Collections.emptyMap());
  String actual=e.phoneticPreview()?e.tail:"";
  if(!actual.equals(preview)||!e.editorText().equals(body)||hidden!=e.quiet())
   throw new AssertionError(keys+" ["+actual+"] ["+e.editorText()+"] "+e.quiet());
  System.out.println("OK "+keys+" preview=["+actual+"] body=["+body+"] quiet="+hidden);
 }
 public static void main(String[] args)throws Exception{
  e=new Engine(new FileInputStream("src/assets/lex"));
  check("e","ㄍ","",false);check("e0","ㄍㄢ","",false);check("e04","","幹",true);
  check("e0","ㄍㄢ","",false);check("e0_","","乾",true);
  check("su3c","ㄏ","你",false);check("su3cl","ㄏㄠ","你",false);check("su3cl3","","你好",true);
  check("Python","","Python",false);
  int n=0;
  for(String k:e.dict.keySet()){
   if(!Engine.single(k))continue;
   e.parse(k,Collections.emptyMap());
   if(!e.quiet()||e.editorText().isEmpty())throw new AssertionError(k);
   n++;
  }
  System.out.println(n+" completed single readings hidden");
 }
}
