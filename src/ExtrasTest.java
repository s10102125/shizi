package tw.keys;
import java.io.*;
import java.util.*;
public class ExtrasTest{
 static int n;
 static void ok(boolean b){if(!b)throw new AssertionError("check "+n);n++;}
 interface Task{void run()throws IOException;}
 static void reject(Task task)throws IOException{try{task.run();throw new AssertionError("unexpected success");}catch(IOException e){n++;}}
 public static void main(String[] args)throws Exception{
  Archive a=new Archive();a.collect(Collections.singletonMap("mcu","銘傳大學"),Collections.singletonMap("mail","您好！\n會議時間\t下午三點 📝"),"Python,Java，Python");
  Archive b=Archive.read(new ByteArrayInputStream(a.encode()));
  ok(a.count()==4);ok(a.book.equals(b.book));ok(a.personal.equals(b.personal));ok(a.words.equals(b.words));
  Archive c=new Archive();c.add("P","mcu","保留我");ok(c.merge(b)==1);ok(c.personal.get("mcu").equals("保留我"));ok(c.count()==4);
  ok(c.merge(b)==1&&c.count()==4);
  byte[] corrupt=a.encode();corrupt[12]^=1;
  reject(()->Archive.read(new ByteArrayInputStream(corrupt)));
  reject(()->Archive.read(new ByteArrayInputStream(new byte[Archive.MAX+1])));
  reject(()->Archive.read(new ByteArrayInputStream(new byte[0])));
  reject(()->a.add("P","//bad","test"));reject(()->a.add("B","1","text"));reject(()->a.add("P","mcu","duplicate"));
  reject(()->a.add("E","123","-"));reject(()->a.add("B","bad"," "));
  reject(()->a.add("P","long",new String(new char[81]).replace((char)0,'a')));
  Archive full=new Archive();for(int i=0;i<200;i++)full.add("E","X"+(char)('a'+i/26)+(char)('a'+i%26),"-");
  reject(()->full.merge(a));ok(full.words.size()==200);
  ok(Archive.read(new ByteArrayInputStream(new Archive().encode())).count()==0);
  int[] keys={1,5,9};ok(Bindings.match(134,keys)==0);ok(Bindings.match(138,keys)==1);ok(Bindings.match(142,keys)==2);
  ok(Bindings.match(133,keys)==-1);ok(Bindings.match(143,keys)==-1);ok(Bindings.match(134,new int[3])==-1);
  ok(!Bindings.allowed(1,1,keys));ok(Bindings.allowed(1,0,keys));ok(Bindings.allowed(1,5,keys));ok(!Bindings.allowed(0,10,keys));ok(Bindings.allowed(0,3,keys));
  System.out.println(n+" backup and key binding checks passed");
 }
}
