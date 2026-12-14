class RouteTest{ static boolean returnNow(boolean before,boolean after,boolean enabled){return before&&!after&&enabled;}
 static boolean samsung(String pkg){
  return "com.samsung.android.honeyboard".equals(pkg)||"com.sec.android.inputmethod".equals(pkg);
 }

 public static void main(String[] args){
  for(int i=0;i<8;i++)if(returnNow((i&4)>0,(i&2)>0,(i&1)>0)!=(i==5))throw new AssertionError();
  if(!samsung("com.samsung.android.honeyboard")||!samsung("com.sec.android.inputmethod")||samsung("tw.keys.shizi.compact"))throw new AssertionError();
  System.out.println("11 route checks passed");
 }
}