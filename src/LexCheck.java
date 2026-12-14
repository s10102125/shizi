package tw.keys;
import java.io.*;
import java.util.*;
import java.security.*;
public class LexCheck {
 public static void main(String[] args)throws Exception{
  Engine e=new Engine(new FileInputStream("src/assets/lex"));
  MessageDigest digest=MessageDigest.getInstance("SHA-256");
  int n=0,i=0;
  try(BufferedReader in=new BufferedReader(new InputStreamReader(new FileInputStream("src/assets/lex"),"UTF-8"))){
   String line;
   while((line=in.readLine())!=null){
    if(line.startsWith(":"))continue;
    if(line.startsWith("!")){
     String w=line.substring(1);
     if(!w.equals(e.english.get(i))||!e.known(w))throw new AssertionError(w);
     i++;continue;
    }
    int sep=line.indexOf(' ');
    String k=line.substring(0,sep);
    if(!line.substring(sep+1).equals(e.dict.get(k)))throw new AssertionError(k);
    e.parse(k,Collections.emptyMap());
    digest.update((e.left()+"|"+e.choices+"\n").getBytes("UTF-8"));n++;
   }
  }
  if(n!=e.dict.size()||i!=e.english.size())throw new AssertionError();
  System.out.println(n+" readings, "+i+" words, candidate SHA256 "+Base64.getEncoder().encodeToString(digest.digest()));
 }
}
