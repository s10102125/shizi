package tw.keys;
import java.io.*;
import java.util.*;
public class Test{
 public static void main(String[] args)throws Exception{
 Engine e=new Engine(new FileInputStream("src/assets/lex"));
 for(String pair:new String[]{"su3cl3 你好","ji3 我","su3cl3Python 你好Python","Android Android","GitHub GitHub","rup_wu0_ 今天","su3 你"}){
 String[] p=pair.split(" ");e.parse(p[0],Collections.emptyMap());System.out.println(p[0]+" "+e.display());if(!p[1].equals(e.display()))throw new AssertionError();
 }
 e.parse("su3cl3",Collections.singletonMap("su3cl3","妳好"));if(!e.display().equals("妳好"))throw new AssertionError();
 e.parse("Pyt",Collections.emptyMap());if(!e.suggest().equals("Python"))throw new AssertionError();
 }
}
