package tw.keys;
final class Appearance {
 static final String[] keys={"glassPercent","glassBlur","pickFont","pickWidth","pickRadius","pickTint"};
 static final int[] min={0,0,14,84,4,0},max={50,40,22,160,24,3},initial={30,26,16,100,17,0};
 static int limit(int i,int v){return Math.max(min[i],Math.min(max[i],v));}
 static int alpha(int percent,boolean blurred){
  int a=Math.round(255*(100-limit(0,percent))/100f);
  return blurred?a:Math.max(a,Math.round(255*(100-limit(0,percent)*.42f)/100f));
 }
}
