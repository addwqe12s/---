package org.chessassistant;
import android.app.*;
import android.os.*;
import android.content.*;
import android.media.projection.*;
import android.widget.*;
public class MainActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(32,32,32,32); TextView t=new TextView(this);t.setText("Chess Assistant 0.3 — перед запуском открой начальную позицию партии против бота, белые снизу. Первый найденный кадр используется для калибровки.");t.setTextSize(22);l.addView(t);Button start=new Button(this);start.setText("Начать захват");l.addView(start);start.setOnClickListener(v->startActivityForResult(((MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE)).createScreenCaptureIntent(),1));Button stop=new Button(this);stop.setText("Остановить");l.addView(stop);stop.setOnClickListener(v->stopService(new Intent(this,CaptureService.class)));setContentView(l);}
 protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==1&&result==RESULT_OK&&data!=null){Intent i=new Intent(this,CaptureService.class);i.putExtra("result",result);i.putExtra("data",data);startForegroundService(i);}}
}