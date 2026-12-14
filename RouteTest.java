package tw.keys;
public class RouteTest {
 static int n;
 static void ok(boolean b){if(!b)throw new AssertionError("route "+n);n++;}
 public static void main(String[] args){
  for(int i=0;i<8;i++){
   RouteState s=new RouteState((i&4)!=0);s.schedule(false);
   ok(s.expire((i&2)!=0,(i&1)!=0)==(i==5));
  }
  ok(RouteState.samsung("com.samsung.android.honeyboard"));
  ok(RouteState.samsung("com.sec.android.inputmethod"));
  ok(!RouteState.samsung("tw.keys.shizi.compact"));
  RouteState s=new RouteState(false);
  ok(!s.schedule(false));ok(!s.schedule(true));ok(!s.schedule(true));
  ok(s.schedule(false));ok(!s.schedule(false));ok(s.waiting);
  ok(!s.schedule(true));ok(!s.waiting);ok(!s.expire(true,true));
  ok(s.schedule(false));ok(s.expire(false,true));ok(!s.expire(false,true));
  ok(!s.schedule(false));ok(!s.schedule(true));ok(s.schedule(false));
  ok(!s.expire(false,false));ok(!s.schedule(false));ok(!RouteState.samsung("com.samsung.android.honeyboard.fake"));
  System.out.println(n+" route checks passed");
 }
}
