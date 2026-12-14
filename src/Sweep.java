package tw.keys;
import java.io.*;
import java.util.*;
public class Sweep{
 public static void main(String[] args)throws Exception{
 Engine e=new Engine(new FileInputStream("src/assets/lex"));int n=0,miss=0;
 for(String k:e.dict.keySet()){
  e.parse(k,Collections.emptyMap());
  if(e.display().isEmpty()||!e.pending.isEmpty()) {if(miss++<8)System.out.println("Incomplete "+k+" "+e.display());}
  n++;
 }
 System.out.println("Readings "+n+" incomplete "+miss);
 int bad=0;
 for(String w:e.english){
  e.parse(w,Collections.emptyMap());
  if(e.firstTone()){if(bad++<8)System.out.println("space ambiguous "+w);}
 }
 System.out.println("English space conflicts "+bad+" / "+e.english.size());
 }
}
