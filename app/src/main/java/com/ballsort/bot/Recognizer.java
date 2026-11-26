package com.ballsort.bot;
import android.graphics.Bitmap;
import android.graphics.Color;
import java.util.Arrays;
final class Recognizer {
 static final int[] XS={110,265,420,576}; static final int[][] YS={{691,615,539,463},{1139,1063,987,911}};
 static final int[][] COLORS={{0,68,180},{130,130,130},{0,139,0},{246,117,1},{187,0,0},{91,1,175},{27,20,61}};
 static final String SYMBOLS="ACVLRP-";

 static String[] recognize(Bitmap b){int w=b.getWidth(),h=b.getHeight();if(Math.abs(((double)w/h)/(686.0/1536)-1)>.035)return null;String[] out=new String[8];int[] counts=new int[6];for(int i=0;i<8;i++){StringBuilder t=new StringBuilder();boolean empty=false;for(int y:YS[i/4]){int x=XS[i%4];int[][] channels=new int[3][9];int k=0;for(int dx:new int[]{-3,0,3})for(int dy:new int[]{-3,0,3}){int p=b.getPixel(Math.round((x+dx)*w/686f),Math.round((y+dy)*h/1536f));channels[0][k]=Color.red(p);channels[1][k]=Color.green(p);channels[2][k++]=Color.blue(p);}int[] rgb=new int[3];for(int c=0;c<3;c++){Arrays.sort(channels[c]);rgb[c]=channels[c][4];}int best=-1,dist=Integer.MAX_VALUE;for(int c=0;c<COLORS.length;c++){int d=0;for(int j=0;j<3;j++){int v=rgb[j]-COLORS[c][j];d+=v*v;}if(d<dist){dist=d;best=c;}}if(dist>48*48)return null;if(best==6){empty=true;}else{if(empty)return null;counts[best]++;t.append(SYMBOLS.charAt(best));}}out[i]=t.toString();}for(int c:counts)if(c!=4)return null;return out;}

}
