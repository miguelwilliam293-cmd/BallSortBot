package com.ballsort.bot;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.*;
import android.net.Uri;
import android.widget.*;
import android.view.*;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
 final ExecutorService worker=Executors.newSingleThreadExecutor();
 final android.os.Handler animation=new android.os.Handler(android.os.Looper.getMainLooper());
 Button auto; boolean playing;
 final Runnable tick=new Runnable(){ public void run(){if(!playing||plan==null||index>=plan.size()){pause();return;}index++;render();if(index<plan.size())animation.postDelayed(this,650);else pause();}};
 void pause(){playing=false;animation.removeCallbacks(tick);if(auto!=null)auto.setText("Simular automaticamente");}
 TextView status, steps; Board board; Switch group; Button next, prev, pick; String[] initial, current; List<int[]> plan; int index, generation; boolean grouped; Future<?> task;
 @Override public void onCreate(Bundle state){
  super.onCreate(state); ScrollView scroll=new ScrollView(this); LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(28,32,28,32);scroll.addView(l);setContentView(scroll);
  TextView title=new TextView(this);title.setText("Ball Sort Assistente V3");title.setTextSize(26);l.addView(title);
  status=new TextView(this);status.setText("Selecione um print do jogo. A imagem fica no aparelho; não há acesso à tela de outros aplicativos. Compatível com o layout de referência: oito tubos e seis cores.");status.setTextSize(16);l.addView(status);TextView privacy=new TextView(this);privacy.setText("Privacidade: sem internet, acessibilidade, captura de tela automática ou controle de outros apps. A simulação ocorre somente neste aplicativo.");l.addView(privacy);
  group=new Switch(this);group.setText("Mover grupo de bolas iguais de uma vez");l.addView(group);group.setOnCheckedChangeListener((b,c)->{if(initial!=null)calculate(initial);});
  pick=new Button(this);pick.setText("Escolher print");l.addView(pick);pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,42);});
  board=new Board();l.addView(board,new LinearLayout.LayoutParams(-1,(int)(300*getResources().getDisplayMetrics().density)));
  LinearLayout nav=new LinearLayout(this);prev=new Button(this);prev.setText("Anterior");next=new Button(this);next.setText("Próximo");nav.addView(prev,new LinearLayout.LayoutParams(0,-2,1));nav.addView(next,new LinearLayout.LayoutParams(0,-2,1));l.addView(nav);prev.setEnabled(false);next.setEnabled(false);
  prev.setOnClickListener(v->{pause();if(index>0){index--;render();}});next.setOnClickListener(v->{pause();if(plan!=null&&index<plan.size()){index++;render();}});
  auto=new Button(this);auto.setText("Simular automaticamente");auto.setEnabled(false);l.addView(auto);auto.setOnClickListener(v->{if(playing){pause();return;}if(plan==null||plan.isEmpty())return;if(index>=plan.size()){index=0;render();}playing=true;auto.setText("Pausar simulação");animation.postDelayed(tick,650);}); Button demo=new Button(this);demo.setText("Testar com tabuleiro de exemplo");l.addView(demo);demo.setOnClickListener(v->calculate(new String[]{"AAAC","CCCA","VVVV","LLLL","RRRR","PPPP","",""}));steps=new TextView(this);steps.setTextSize(16);l.addView(steps);
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);if(request!=42||result!=RESULT_OK||data==null||data.getData()==null)return;
  pause();auto.setEnabled(false);Uri uri=data.getData();initial=null;current=null;plan=null;index=0;board.invalidate();steps.setText("");status.setText("Lendo imagem...");prev.setEnabled(false);next.setEnabled(false);if(task!=null)task.cancel(true);int g=++generation;
  task=worker.submit(()->{try{Bitmap b=ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(),uri),(decoder,info,source)->{decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);int w=info.getSize().getWidth(),h=info.getSize().getHeight();if(Math.max(w,h)>2200){float scale=2200f/Math.max(w,h);decoder.setTargetSize(Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)));}});String[] s;try{s=Recognizer.recognize(b);}finally{b.recycle();}runOnUiThread(()->{if(g!=generation||isFinishing())return;if(s==null)status.setText("Não reconheci o layout. Use um print inteiro, com oito tubos e seis cores, sem menus sobre o jogo.");else calculate(s);});}catch(Exception ex){runOnUiThread(()->{if(g==generation&&!isFinishing())status.setText("Não foi possível abrir a imagem.");});}});
 }
 void calculate(String[] s){pause();auto.setEnabled(false);
  if(task!=null)task.cancel(true);int g=++generation;initial=s.clone();current=initial.clone();plan=null;index=0;grouped=group.isChecked();boolean mode=grouped;board.invalidate();steps.setText("");prev.setEnabled(false);next.setEnabled(false);status.setText("Calculando solução...");
  task=worker.submit(()->{try{List<int[]> p=Solver.solve(s,mode);runOnUiThread(()->{if(g!=generation||isFinishing())return;plan=p;render();});}catch(Exception ex){runOnUiThread(()->{if(g==generation&&!isFinishing())status.setText("Não consegui encontrar solução para este tabuleiro.");});}});
 }
 void render(){if(plan==null)return;current=initial.clone();StringBuilder text=new StringBuilder("Sequência completa (tubos 1–4 em cima; 5–8 embaixo):\n\n");String[] simulated=initial.clone();
  for(int k=0;k<plan.size();k++){int[] m=plan.get(k);int n=grouped?Solver.maxMove(simulated,m[0],m[1]):1;text.append(k+1).append(". Tubo ").append(m[0]+1).append(" → ").append(m[1]+1).append(" (").append(n).append(n==1?" bola)":" bolas)").append("\n");simulated=Solver.move(simulated,m[0],m[1],n);if(k<index)current=simulated.clone();}
  auto.setEnabled(!plan.isEmpty());steps.setText(text.toString());if(index==plan.size())status.setText("Solução concluída na simulação: "+plan.size()+" jogadas.");else{int[] m=plan.get(index);status.setText("Jogada "+(index+1)+" de "+plan.size()+": toque no tubo "+(m[0]+1)+" e depois no "+(m[1]+1)+". Faça isso no jogo e avance aqui.");}prev.setEnabled(index>0);next.setEnabled(index<plan.size());board.invalidate();
 }
 @Override protected void onStop(){pause();super.onStop();}
 @Override protected void onDestroy(){pause();generation++;if(task!=null)task.cancel(true);worker.shutdownNow();super.onDestroy();}
 class Board extends View {
  Paint p=new Paint(3);Board(){super(MainActivity.this);}
  @Override protected void onDraw(Canvas c){super.onDraw(c);c.drawColor(0xff201838);if(current==null)return;float cellW=getWidth()/4f,cellH=getHeight()/2f;float radius=Math.min(cellW*.22f,cellH*.085f);int[] m=plan!=null&&index<plan.size()?plan.get(index):null;for(int i=0;i<current.length;i++){float x=(i%4+.5f)*cellW,y=(i/4)*cellH;float bottom=y+cellH*.87f;p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(m!=null&&i==m[0]?0xff35e5f4:m!=null&&i==m[1]?0xffffdb61:0xffa3a1b3);c.drawRoundRect(x-radius*1.4f,y+cellH*.15f,x+radius*1.4f,bottom+radius*.25f,12,12,p);p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);p.setTextSize(cellH*.1f);p.setTextAlign(Paint.Align.CENTER);c.drawText(""+(i+1),x,y+cellH*.11f,p);for(int j=0;j<current[i].length();j++){char ch=current[i].charAt(j);int k="ACVLRP".indexOf(ch);int[] colors={0xff008cff,0xffb0b0b0,0xff00d000,0xffff9900,0xffed1010,0xff8700dc};p.setColor(colors[k]);c.drawCircle(x,bottom-radius-j*radius*2.05f,radius,p);}}}
 }
}
