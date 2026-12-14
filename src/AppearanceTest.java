package tw.keys;
class AppearanceTest {
 static int checks;
 static void check(boolean condition){if(!condition)throw new AssertionError("check "+checks);checks++;}
 public static void main(String[] args){
  for(int i=0;i<6;i++){
   check(Appearance.limit(i,-100)==Appearance.min[i]);
   check(Appearance.limit(i,500)==Appearance.max[i]);
   check(Appearance.limit(i,Appearance.initial[i])==Appearance.initial[i]);
  }
  for(int v=0;v<=50;v++){
   int a=Appearance.alpha(v,true),b=Appearance.alpha(v,false);
   check(a>=127&&a<=255&&b>=a&&b<=255&&a<=Appearance.alpha(v-1,true)&&b<=Appearance.alpha(v-1,false));
  }
  check(Appearance.alpha(0,true)==255&&Appearance.alpha(0,false)==255);
  System.out.println(checks+" appearance parameter checks passed");
 }
}
