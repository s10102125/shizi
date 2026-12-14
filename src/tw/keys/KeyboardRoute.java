package tw.keys;
import android.hardware.input.InputManager;
import android.os.Handler;
import android.view.InputDevice;
import android.view.inputmethod.*;
import android.content.SharedPreferences;
final class KeyboardRoute implements InputManager.InputDeviceListener {
 final Ime ime;
 final InputManager devices;
 final Handler main;
 final SharedPreferences prefs;
 final Runnable delayed=this::check;
 boolean connected;
 KeyboardRoute(Ime service){
  ime=service;main=new Handler(ime.getMainLooper());
  prefs=ime.getSharedPreferences("settings",0);
  devices=ime.getSystemService(InputManager.class);
  devices.registerInputDeviceListener(this,main);
  connected=hasKeys();
 }
 boolean hasKeys(){
  for(int id:devices.getInputDeviceIds()){
   InputDevice d=devices.getInputDevice(id);
   if(d!=null&&!d.isVirtual()&&d.isEnabled()&&d.supportsSource(InputDevice.SOURCE_KEYBOARD)&&d.getKeyboardType()==InputDevice.KEYBOARD_TYPE_ALPHABETIC)return true;
  }
  return false;
 }
 static boolean returnNow(boolean before,boolean after,boolean enabled){return before&&!after&&enabled;}
 static boolean samsung(String pkg){
  return "com.samsung.android.honeyboard".equals(pkg)||"com.sec.android.inputmethod".equals(pkg);
 }
 void check(){
  boolean now=hasKeys();
  boolean send=returnNow(connected,now,prefs.getBoolean("returnSamsung",true));
  connected=now;
  if(!send)return;
  InputMethodManager imm=ime.getSystemService(InputMethodManager.class);
  String active=android.provider.Settings.Secure.getString(ime.getContentResolver(),"default_input_method");
  if(active==null||!active.startsWith(ime.getPackageName()+"/"))return;
  for(InputMethodInfo info:imm.getEnabledInputMethodList()){
   if(samsung(info.getPackageName())){
    try{
     if(ime.e!=null)ime.finish();
     ime.switchInputMethod(info.getId());return;
    }catch(RuntimeException denied){break;}
   }
  }
  android.widget.Toast.makeText(ime,"請從「切換鍵盤」選擇已啟用的三星鍵盤",0).show();
 }
 void update(){
  main.removeCallbacks(delayed);
  if(hasKeys())connected=true;
  else if(connected)main.postDelayed(delayed,1200);
 }
 public void onInputDeviceAdded(int id){update();}
 public void onInputDeviceRemoved(int id){update();}
 public void onInputDeviceChanged(int id){update();}
 void stop(){devices.unregisterInputDeviceListener(this);main.removeCallbacks(delayed);}
}
