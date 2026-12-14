package tw.keys;
import java.io.*;
import java.util.*;
public class Bench {
 static volatile Engine live;
 static long heap()throws Exception{
  System.gc();Thread.sleep(120);System.gc();Thread.sleep(120);
  return Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory();
 }
 public static void main(String[] args)throws Exception{
  long start=heap(),t=System.nanoTime();
  live=new Engine(new FileInputStream("src/assets/lex"));
  long elapsed=System.nanoTime()-t,mem=heap()-start;
  String[] lines={"su3cl3","Pythonji3","rup_wu0_su3cl3","yji4u,4vu4wj/3","su3lc3","au/6tj06284vm,6","t/6g4gk4ru4","Pythno","su3cl3su3cl3su3cl3su3cl3su3cl3"};
  long[] samples=new long[6000];int n=0;
  for(int cycle=0;cycle<80;cycle++)for(String line:lines)for(int i=1;i<=line.length();i++){
   String key=line.substring(0,i);long begin=System.nanoTime();
   live.parse(key,Collections.emptyMap());live.suggest();
   long duration=System.nanoTime()-begin;
   if(cycle>=30)samples[n++]=duration;
  }
  Arrays.sort(samples,0,n);
  System.out.printf(Locale.ROOT,"%.2f MiB %.1f ms load %.1f us p95 (%d) %n",mem/1048576.,elapsed/1e6,samples[n*95/100]/1e3,n);
 }
}
