package org.chessassistant;
import android.graphics.Rect;
import android.media.Image;
import java.nio.ByteBuffer;
final class BoardDetector {
 static int color(ByteBuffer b,int k){if(k<0||k+2>=b.limit())return 0;int r=b.get(k)&255,g=b.get(k+1)&255,v=b.get(k+2)&255;if(r>g+15&&g>v+12&&r>125&&r<205&&g>85&&g<165)return 1;if(g>r+12&&g>v+20&&g>85&&g<200)return 1;if(r>190&&g>180&&v>145&&Math.abs(r-g)<40)return 2;return 0;}
 static boolean matches(Image image,Rect r){if(r==null||r.right>image.getWidth()||r.bottom>image.getHeight())return false;Image.Plane p=image.getPlanes()[0];ByteBuffer b=p.getBuffer();float cell=r.width()/8f;int score=0;for(int y=0;y<8;y++)for(int x=0;x<8;x++){int xx=r.left+(int)((x+.12)*cell),yy=r.top+(int)((y+.12)*cell);if(color(b,yy*p.getRowStride()+xx*p.getPixelStride())==((x+y)%2==0?2:1))score++;}return score>=48;}
 static Rect detect(Image image){Image.Plane p=image.getPlanes()[0];ByteBuffer b=p.getBuffer();int w=image.getWidth(),h=image.getHeight(),rs=p.getRowStride(),ps=p.getPixelStride();int best=0;Rect result=null;
 for(int size=w;size>=w*0.65;size-=Math.max(4,w/40)){float cell=size/8f;for(int x=0;x+size<=w;x+=Math.max(4,w/40))for(int y=0;y+size<=h;y+=Math.max(3,(int)(cell/12))){int score=0;for(int row=0;row<8;row++)for(int col=0;col<8;col++){int xx=x+(int)((col+.12)*cell),yy=y+(int)((row+.12)*cell);int c=color(b,yy*rs+xx*ps);if(c==((row+col)%2==0?2:1))score++;}if(score>best){best=score;result=new Rect(x,y,x+size,y+size);}}if(best>=60)break;}return best>=56?result:null;}
}