package tw.keys;
public class PickKeyboard extends android.app.Activity {
 boolean shown;
 public void onWindowFocusChanged(boolean focus){
  super.onWindowFocusChanged(focus);
  if(!focus)return;
  if(shown){finish();return;}
  shown=true;
  getSystemService(android.view.inputmethod.InputMethodManager.class).showInputMethodPicker();
  getWindow().getDecorView().postDelayed(()->{if(hasWindowFocus())finish();},1500);
 }
 protected void onStop(){super.onStop();finish();}
}
