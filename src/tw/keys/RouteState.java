package tw.keys;
final class RouteState {
 static final long WAIT=1200;
 boolean connected,waiting;
 RouteState(boolean initial){connected=initial;}
 boolean schedule(boolean now){
  if(now){connected=true;waiting=false;return false;}
  if(!connected||waiting)return false;
  waiting=true;return true;
 }
 boolean expire(boolean now,boolean enabled){
  boolean send=waiting&&connected&&!now&&enabled;
  waiting=false;connected=now;return send;
 }
 static boolean samsung(String pkg){
  return "com.samsung.android.honeyboard".equals(pkg)||"com.sec.android.inputmethod".equals(pkg);
 }
}
