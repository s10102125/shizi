package tw.keys;
import java.util.*;
class Chaos{
 public static void main(String[] args)throws Exception{
  Probe p=new Probe();p.e=new Engine(new java.io.FileInputStream("src/assets/lex"));
  Random rng=new Random(1234);
  String alphabet="su3cl3ji3Pythonrup_wu0_vu,6_.-6347";
  StringBuilder last=new StringBuilder();
  int[] codes={21,22,20,19,111,67,112,61,66,8};
  int n=0;
  try{
   for(int i=0;i<100000;i++){
    Probe.KeyEvent ev=p.new KeyEvent(); int k=29;
    if(rng.nextInt(4)==0)k=codes[rng.nextInt(codes.length)];
    else{ev.c=alphabet.charAt(rng.nextInt(alphabet.length()));if(ev.c=='_')ev.c=' ';}
    last.append(k==29?String.valueOf(ev.c):"["+k+"]");
    if(!p.handle(k,ev)){p.finish();}
    if(p.e.display().contains("_")){n++;System.out.println(last+" => "+p.e.display());}
    if(i%100==99){p.reset();last.setLength(0);p.done="";}
   }
  }catch(Exception ex){System.out.println(last);throw ex;}
  System.out.println("100000 actions completed. underscore artifacts: "+n);
 }
}
