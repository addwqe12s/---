package org.chessassistant;
import android.app.*;
import android.os.*;
import android.content.*;
import android.media.projection.*;
import android.widget.*;
public class MainActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(32,32,32,32); TextView t=new TextView(this);t.setText("Chess Assistant 1.0 — разреши наложение и захват экрана, затем вернись к начальной позиции партии против бота, белые снизу. Не двигай фигуры до калибровки. Для новой партии останови и запусти захват заново.");t.setTextSize(22);l.addView(t);Button start=new Button(this);start.setText("Начать захват");l.addView(start);start.setOnClickListener(v->{if(!android.provider.Settings.canDrawOverlays(this)){startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));return;}startActivityForResult(((MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE)).createScreenCaptureIntent(),1);});Button stop=new Button(this);stop.setText("Остановить");l.addView(stop);stop.setOnClickListener(v->stopService(new Intent(this,CaptureService.class)));setContentView(l);}
 protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==1&&result==RESULT_OK&&data!=null){Intent i=new Intent(this,CaptureService.class);i.putExtra("result",result);i.putExtra("data",data);startForegroundService(i);}}
}