package com.ballsort.bot;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.*;
import android.hardware.HardwareBuffer;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;

public class BotService extends AccessibilityService {
 static BotService instance;
 final Handler main=new Handler(Looper.getMainLooper()); final ExecutorService worker=Executors.newSingleThreadExecutor();
 boolean running=false; int generation=0, moves=0, width,height; String pkg; View overlay; String[] last; Future<?> task;
 static final int[] XS={110,265,420,576}; static final int[][] YS={{691,615,539,463},{1139,1063,987,911}};
 static final int[][] COLORS={{0,68,180},{130,130,130},{0,139,0},{246,117,1},{187,0,0},{91,1,175},{27,20,61}};
 static final String SYMBOLS="ACVLRP-";
 @Override protected void onServiceConnected(){instance=this;}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){if(running&&pkg!=null&&e.getPackageName()!=null&&!pkg.contentEquals(e.getPackageName())&&!getPackageName().contentEquals(e.getPackageName())){String p=activePackage();if(!pkg.equals(p))stop("Tela mudou");}}
 @Override public void onInterrupt(){stop("Serviço interrompido");}
 @Override public void onDestroy(){stop(null);worker.shutdownNow();instance=null;super.onDestroy();}
 String activePackage(){AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null)return null;CharSequence p=root.getPackageName();return p==null?null:p.toString();}
 boolean valid(int g){return running&&generation==g;}
 void later(int g,long ms,Runnable r){main.postDelayed(()->{if(valid(g))r.run();},ms);}
 public void startSession(){stop(null);running=true;int g=++generation;moves=0;pkg=null;last=null;try{Button b=new Button(this);b.setText("PARAR BOT");b.setOnClickListener(v->stop("Parado pelo usuário"));WindowManager.LayoutParams p=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;((WindowManager)getSystemService(WINDOW_SERVICE)).addView(b,p);overlay=b;}catch(Exception e){stop("Não consegui mostrar o botão de parada");return;}
 later(g,10000,()->{pkg=activePackage();if(pkg==null||pkg.equals(getPackageName())||pkg.equals("com.android.systemui")){stop("Abra o jogo antes de iniciar");return;}stable(g,6,null,(s)->{last=s;play(g,s);});});}
 public void stop(String reason){running=false;generation++;pkg=null;if(task!=null)task.cancel(true);if(overlay!=null){try{((WindowManager)getSystemService(WINDOW_SERVICE)).removeView(overlay);}catch(Exception ignored){}overlay=null;}if(reason!=null)Toast.makeText(this,reason,Toast.LENGTH_LONG).show();}
 interface BoardCallback{void result(String[] s);}
 void capture(int g,BoardCallback cb){if(!valid(g))return;if(!Objects.equals(pkg,activePackage())){stop("Tela mudou");return;}try{takeScreenshot(Display.DEFAULT_DISPLAY,getMainExecutor(),new TakeScreenshotCallback(){public void onFailure(int error){if(valid(g))cb.result(null);}public void onSuccess(ScreenshotResult result){String[] state=null;HardwareBuffer buffer=result.getHardwareBuffer();Bitmap bmp=null,copy=null;try{if(valid(g)){bmp=Bitmap.wrapHardwareBuffer(buffer,result.getColorSpace());if(bmp!=null){copy=bmp.copy(Bitmap.Config.ARGB_8888,false);if(copy!=null){width=copy.getWidth();height=copy.getHeight();state=recognize(copy);}}}}catch(Exception ignored){}finally{if(copy!=null)copy.recycle();if(bmp!=null)bmp.recycle();buffer.close();}if(valid(g))cb.result(state);}});}catch(Exception e){stop("Captura não disponível");}}
 void stable(int g,int tries,String[] prev,BoardCallback cb){if(tries<=0){stop("Tabuleiro não reconhecido ou em movimento");return;}capture(g,s->{if(s!=null&&Arrays.equals(s,prev))cb.result(s);else later(g,450,()->stable(g,tries-1,s,cb));});}
 static String[] recognize(Bitmap b){int w=b.getWidth(),h=b.getHeight();if(Math.abs(((double)w/h)/(686.0/1536)-1)>.035)return null;String[] out=new String[8];int[] counts=new int[6];for(int i=0;i<8;i++){StringBuilder t=new StringBuilder();boolean empty=false;for(int y:YS[i/4]){int x=XS[i%4];int[][] channels=new int[3][9];int k=0;for(int dx:new int[]{-3,0,3})for(int dy:new int[]{-3,0,3}){int p=b.getPixel(Math.round((x+dx)*w/686f),Math.round((y+dy)*h/1536f));channels[0][k]=Color.red(p);channels[1][k]=Color.green(p);channels[2][k++]=Color.blue(p);}int[] rgb=new int[3];for(int c=0;c<3;c++){Arrays.sort(channels[c]);rgb[c]=channels[c][4];}int best=-1,dist=Integer.MAX_VALUE;for(int c=0;c<COLORS.length;c++){int d=0;for(int j=0;j<3;j++){int v=rgb[j]-COLORS[c][j];d+=v*v;}if(d<dist){dist=d;best=c;}}if(dist>48*48)return null;if(best==6){empty=true;}else{if(empty)return null;counts[best]++;t.append(SYMBOLS.charAt(best));}}out[i]=t.toString();}for(int c:counts)if(c!=4)return null;return out;}
 void play(int g,String[] state){if(!valid(g))return;if(Solver.done(state)){stop("Fase resolvida! Abra a próxima manualmente.");return;}if(moves++>=120){stop("Limite de jogadas atingido");return;}task=worker.submit(()->{try{List<int[]> path=Solver.solve(state);int[] m=path.get(0);main.post(()->{if(valid(g)){stable(g,5,null,current->{if(!Arrays.equals(current,state)){stop("Tabuleiro mudou antes da jogada");return;}execute(g,state,m[0],m[1]);});}});}catch(Exception e){main.post(()->{if(valid(g))stop("Não consegui calcular a solução");});}});}
 void tap(int g,int i,Runnable done){if(!valid(g))return;if(!Objects.equals(pkg,activePackage())){stop("Tela mudou");return;}Path p=new Path();p.moveTo(XS[i%4]*width/686f,(i<4?575:1020)*height/1536f);GestureDescription gd=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,70)).build();boolean sent=dispatchGesture(gd,new GestureResultCallback(){@Override public void onCompleted(GestureDescription d){if(valid(g))done.run();}@Override public void onCancelled(GestureDescription d){if(valid(g))stop("Toque cancelado");}},main);if(!sent)stop("Toque não aceito");}
 void execute(int g,String[] s,int i,int j){tap(g,i,()->later(g,350,()->tap(g,j,()->later(g,900,()->confirm(g,s,i,j,10)))));}
 void confirm(int g,String[] s,int i,int j,int tries){if(tries<=0){stop("Jogada não confirmada ou fase concluída. Confira o jogo.");return;}capture(g,next->{if(next!=null&&!Arrays.equals(s,next)){int n=Solver.maxMove(s,i,j);for(int k=1;k<=n;k++)if(Arrays.equals(Solver.move(s,i,j,k),next)){stable(g,5,next,confirmed->{if(!Arrays.equals(next,confirmed)){stop("Tabuleiro mudou inesperadamente");return;}play(g,confirmed);});return;}stop("Movimento inesperado");return;}later(g,500,()->confirm(g,s,i,j,tries-1));});}
}
