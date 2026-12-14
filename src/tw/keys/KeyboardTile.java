package tw.keys;
import android.app.PendingIntent;
import android.content.Intent;
import android.service.quicksettings.TileService;
public class KeyboardTile extends TileService {
 public void onClick(){
  super.onClick();
  unlockAndRun(()->{
   Intent i=new Intent(this,PickKeyboard.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
   if(android.os.Build.VERSION.SDK_INT>=34)startActivityAndCollapse(PendingIntent.getActivity(this,0,i,PendingIntent.FLAG_IMMUTABLE));
   else startActivityAndCollapse(i);
  });
 }
}
