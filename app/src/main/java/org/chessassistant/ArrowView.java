package org.chessassistant;
import android.content.Context;import android.graphics.*;import android.view.*;
final class ArrowView extends View {
 private Rect board;private String move;private final Paint paint=new Paint(3);
 ArrowView(Context c){super(c);}
 void show(Rect b,String m){board=b;move=m;invalidate();}
 protected void onDraw(Canvas c){super.onDraw(c);if(board==null||move==null||!move.matches("[a-h][1-8][a-h][1-8][qrbn]?"))return;int[] loc=new int[2];getLocationOnScreen(loc);float s=board.width()/8f,x=board.left-loc[0]+(move.charAt(0)-'a'+.5f)*s,y=board.top-loc[1]+('8'-move.charAt(1)+.5f)*s,X=board.left-loc[0]+(move.charAt(2)-'a'+.5f)*s,Y=board.top-loc[1]+('8'-move.charAt(3)+.5f)*s;float dx=X-x,dy=Y-y,len=(float)Math.hypot(dx,dy);if(len<1)return;dx/=len;dy/=len;float h=s*.28f;paint.setColor(0xDDFF9800);paint.setStrokeWidth(s*.13f);paint.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,X-dx*h,Y-dy*h,paint);Path p=new Path();p.moveTo(X,Y);p.lineTo(X-dx*h-dy*h*.65f,Y-dy*h+dx*h*.65f);p.lineTo(X-dx*h+dy*h*.65f,Y-dy*h-dx*h*.65f);p.close();c.drawPath(p,paint);}
}