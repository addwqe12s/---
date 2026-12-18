package org.chessassistant;
final class PositionTracker {
 static final String START="rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR";
 private String last=START,rights="KQkq",ep="-";private boolean white=true;private int full=1,half=0;
 private char[] expand(String s){char[] a=new char[64];int n=0;for(char c:s.toCharArray()){if(c=='/')continue;if(c>='1'&&c<='8'){for(int i=0;i<c-'0';i++)a[n++]='.';}else a[n++]=c;}if(n!=64)throw new IllegalArgumentException();return a;}
 String accept(String next){if(next.equals(last))return fen();char[] a=expand(last),b=expand(next);int from=-1,to=-1,count=0;for(int i=0;i<64;i++)if(a[i]!=b[i]){count++;if(a[i]!='.'&&Character.isUpperCase(a[i])==white&&b[i]=='.')from=i;if(b[i]!='.'&&Character.isUpperCase(b[i])==white)to=i;}if(count<2||count>4||from<0||to<0)return null;
 char p=a[from];if(count==4){int k=white?60:4;if(a[k]!=(white?'K':'k')||b[k]!='.'||!(b[k-2]==a[k]||b[k+2]==a[k]))return null;from=k;to=b[k-2]==a[k]?k-2:k+2;p=a[from];}else if(Character.toLowerCase(p)!=Character.toLowerCase(b[to])&&!(Character.toLowerCase(p)=='p'&&(to<8||to>=56)))return null;
 if(p=='K')rights=rights.replace("K","").replace("Q","");if(p=='k')rights=rights.replace("k","").replace("q","");int[] corners={63,56,7,0};String[] flags={"K","Q","k","q"};for(int i=0;i<4;i++)if(a[corners[i]]!=b[corners[i]])rights=rights.replace(flags[i],"");
 ep="-";if(Character.toLowerCase(p)=='p'&&Math.abs(from-to)==16){int m=(from+to)/2;ep=""+(char)('a'+m%8)+(char)('8'-m/8);}half=Character.toLowerCase(p)=='p'||a[to]!='.'?0:half+1;if(!white)full++;white=!white;last=next;return fen();}
 private String fen(){return last+(white?" w ":" b ")+(rights.isEmpty()?"-":rights)+" "+ep+" "+half+" "+full;}
}