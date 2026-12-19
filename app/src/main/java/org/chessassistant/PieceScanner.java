package org.chessassistant;
import android.graphics.Rect;
import android.media.Image;
import java.nio.ByteBuffer;
final class PieceScanner {
 boolean flipped; PieceScanner(){} PieceScanner(boolean flipped){this.flipped=flipped;} private final float[][] templates=new float[26][];
 private static final String labels=".PNBRQKpnbrqk";
 private float[] sample(Image im,Rect board,int row,int col){
 if(flipped){row=7-row;col=7-col;} Image.Plane p=im.getPlanes()[0];ByteBuffer b=p.getBuffer();float[] a=new float[16*16*2];float s=board.width()/8f;
 for(int y=0;y<16;y++)for(int x=0;x<16;x++){int xx=board.left+(int)((col+(x+.5)/16)*s),yy=board.top+(int)((row+(y+.5)/16)*s);int k=yy*p.getRowStride()+xx*p.getPixelStride();if(k+2>=b.limit())continue;int r=b.get(k)&255,g=b.get(k+1)&255,v=b.get(k+2)&255;int j=(y*16+x)*2;boolean neutral=Math.max(r,Math.max(g,v))-Math.min(r,Math.min(g,v))<35;a[j]=neutral&&r<110?1:0;a[j+1]=neutral&&r>220&&g>220&&v>220?1:0;}
 return a;}
 void calibrate(Image im,Rect board){String[] rows={"rnbqkbnr","pppppppp","........","........","........","........","PPPPPPPP","RNBQKBNR"};int[] counts=new int[26];for(int i=0;i<26;i++)templates[i]=new float[512];for(int r=0;r<8;r++)for(int c=0;c<8;c++){int n=labels.indexOf(rows[r].charAt(c))+13*((r+c)%2);float[] a=sample(im,board,r,c);counts[n]++;for(int j=0;j<a.length;j++)templates[n][j]+=a[j];}for(int i=0;i<26;i++)if(counts[i]>0)for(int j=0;j<512;j++)templates[i][j]/=counts[i];for(int i=0;i<26;i++)if(counts[i]==0)templates[i]=templates[(i+13)%26].clone();}
 boolean ready(){return templates[0]!=null;}
 String scan(Image im,Rect board){if(!ready())return null;StringBuilder fen=new StringBuilder();int white=0,black=0;for(int r=0;r<8;r++){int empty=0;for(int c=0;c<8;c++){float[] a=sample(im,board,r,c);int best=0;float min=Float.MAX_VALUE;for(int i=0;i<13;i++){float d=0;for(int j=0;j<a.length;j++){float e=a[j]-templates[i+13*((r+c)%2)][j];d+=e*e;}if(d<min){min=d;best=i;}}char ch=labels.charAt(best);if(ch=='K')white++;if(ch=='k')black++;if(ch=='.')empty++;else{if(empty>0)fen.append(empty);empty=0;fen.append(ch);}}if(empty>0)fen.append(empty);if(r<7)fen.append('/');}return white==1&&black==1?fen.toString():null;}
}