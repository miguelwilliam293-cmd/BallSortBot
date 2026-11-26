package com.ballsort.bot;
import android.app.Activity;
import android.os.Bundle;
import android.provider.Settings;
import android.content.Intent;
import android.widget.*;
import android.view.ViewGroup;

public class MainActivity extends Activity {
 @Override public void onCreate(Bundle state){super.onCreate(state);LinearLayout layout=new LinearLayout(this);layout.setOrientation(1);layout.setPadding(40,60,40,40);setContentView(layout);TextView title=new TextView(this);title.setText("Ball Sort Bot");title.setTextSize(30);layout.addView(title);TextView info=new TextView(this);info.setText("Protótipo para o tabuleiro de 8 tubos e 6 cores da imagem de referência.\n\n1. Ative o serviço de acessibilidade.\n2. Toque em Iniciar e volte ao jogo em até 10 segundos.\n3. Use PARAR no topo da tela a qualquer momento.\n\nO bot para se o layout mudar, se uma jogada não for confirmada ou se o jogo terminar. Abra a próxima fase manualmente. Use apenas se o jogo permitir automação, sem anúncios ou recompensas.");info.setTextSize(16);layout.addView(info);button(layout,"1. Abrir acessibilidade",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));button(layout,"2. Iniciar (10 segundos)",()->{if(BotService.instance==null){Toast.makeText(this,"Ative o serviço primeiro",Toast.LENGTH_LONG).show();return;}BotService.instance.startSession();moveTaskToBack(true);});button(layout,"Parar",()->{if(BotService.instance!=null)BotService.instance.stop("Parado pelo usuário");});}
 void button(LinearLayout l,String name,Runnable action){Button b=new Button(this);b.setText(name);b.setOnClickListener(v->action.run());l.addView(b,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));}
}
