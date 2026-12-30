package com.jarvis.assistant;

import android.Manifest;
import android.app.Activity;
import android.provider.AlarmClock;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {
    private static final int REQ_SPEECH = 41;
    private TextToSpeech tts;
    private LinearLayout messages;
    private EditText input;
    private TextView status;
    private final ExecutorService network = Executors.newSingleThreadExecutor();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(7,17,31));
        getWindow().setNavigationBarColor(Color.rgb(7,17,31));
        tts = new TextToSpeech(this, this);
        buildUi();
    }

    private GradientDrawable bg(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius);
        if (stroke != 0) d.setStroke(2, stroke); return d;
    }
    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private Button button(String s) {
        Button b = new Button(this); b.setText(s); b.setTextColor(Color.WHITE);
        b.setAllCaps(false); b.setBackground(bg(Color.rgb(18,43,65), 24, Color.rgb(45,180,220))); return b;
    }
    private void buildUi() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 24, 22, 18); root.setBackgroundColor(Color.rgb(7,17,31));
        TextView title = text("J.A.R.V.I.S.", 27, Color.rgb(70,220,255)); title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER); root.addView(title);
        TextView subtitle = text("ASSISTENTE PESSOAL", 11, Color.LTGRAY); subtitle.setGravity(Gravity.CENTER); root.addView(subtitle);
        TextView orb = text("◉", 86, Color.rgb(62,215,255)); orb.setGravity(Gravity.CENTER); orb.setPadding(0,14,0,0); root.addView(orb);
        status = text("SISTEMA INICIADO • PRONTO", 12, Color.rgb(120,220,240)); status.setGravity(Gravity.CENTER); root.addView(status);
        Button floatBtn = button("Ativar esfera flutuante");
        floatBtn.setOnClickListener(v -> enableOrb()); root.addView(floatBtn);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(false);
        messages = new LinearLayout(this); messages.setOrientation(LinearLayout.VERTICAL); messages.setPadding(4,12,4,12);
        scroll.addView(messages); LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,0,1); sp.topMargin=12; root.addView(scroll,sp);
        addMessage("JARVIS", "Olá. A interface está pronta. A conexão com uma IA externa será configurada depois.");
        input = new EditText(this); input.setSingleLine(true); input.setHint("Digite um comando..."); input.setHintTextColor(Color.GRAY); input.setTextColor(Color.WHITE); input.setBackground(bg(Color.rgb(15,32,49), 22, Color.rgb(35,110,145))); root.addView(input);
        LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
        Button send = button("Enviar"); Button mic = button("Falar");
        actions.addView(send,new LinearLayout.LayoutParams(0, -2, 1)); actions.addView(mic,new LinearLayout.LayoutParams(0,-2,1)); root.addView(actions);
        send.setOnClickListener(v -> { String s=input.getText().toString().trim(); if(!s.isEmpty()){ input.setText(""); handleCommand(s); }});
        mic.setOnClickListener(v -> startSpeech());
        LinearLayout grid = new LinearLayout(this); grid.setOrientation(LinearLayout.HORIZONTAL);
        Button apps=button("Aplicativos"), alarm=button("Alarme"), weather=button("Clima");
        grid.addView(apps,new LinearLayout.LayoutParams(0,-2,1)); grid.addView(alarm,new LinearLayout.LayoutParams(0,-2,1)); grid.addView(weather,new LinearLayout.LayoutParams(0,-2,1)); root.addView(grid);
        apps.setOnClickListener(v -> showApps()); alarm.setOnClickListener(v -> setAlarm()); weather.setOnClickListener(v -> openWeather());
        setContentView(root);
    }
    private void addMessage(String who, String body) {
        TextView t=text(who+"\n"+body,14,Color.WHITE); t.setPadding(14,12,14,12); t.setBackground(bg(Color.rgb(15,35,53),18,Color.rgb(25,85,115)));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=9; messages.addView(t,p);
    }
    private void reply(String s) { addMessage("JARVIS",s); if(tts!=null) tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"jarvis-reply"); }
    private void handleCommand(String s) {
        addMessage("VOCÊ",s); String q=s.toLowerCase(Locale.ROOT);
        if(q.startsWith("abrir ")) { launchByName(q.substring(6).trim()); return; }
        if(q.contains("whatsapp") || q.contains("mensagem")) { openWhatsApp(); return; }
        if(q.contains("ligar") || q.contains("ligação") || q.contains("ligacao")) { reply("Vou abrir o discador para você confirmar a chamada."); startActivity(new Intent(Intent.ACTION_DIAL)); return; }
        if(q.contains("alarme")) { setAlarm(); return; }
        if(q.contains("clima") || q.contains("tempo")) { openWeather(); return; }
        reply("Recebi seu comando. Para responder perguntas e interpretar pedidos livremente, ainda falta conectar um provedor de inteligência artificial.");
    }
    private void startSpeech() {
        try { Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH); i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"pt-BR"); i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Fale com o JARVIS"); startActivityForResult(i,REQ_SPEECH); }
        catch(ActivityNotFoundException e){ reply("O reconhecimento de voz não está disponível neste aparelho."); }
    }
    @Override protected void onActivityResult(int req,int result,Intent data){ super.onActivityResult(req,result,data); if(req==REQ_SPEECH && result==RESULT_OK && data!=null){ ArrayList<String> r=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS); if(r!=null&&!r.isEmpty()) handleCommand(r.get(0)); }}
    private void enableOrb(){
        if(!Settings.canDrawOverlays(this)){ Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName())); startActivity(i); Toast.makeText(this,"Autorize 'Exibir sobre outros apps' e toque novamente.",Toast.LENGTH_LONG).show(); return; }
        Intent i=new Intent(this,OrbService.class); if(Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i); Toast.makeText(this,"Esfera flutuante ativada.",Toast.LENGTH_SHORT).show();
    }
    private void launchByName(String name){
        PackageManager pm=getPackageManager();
        for(android.content.pm.ApplicationInfo ai:pm.getInstalledApplications(0)){
            String label=pm.getApplicationLabel(ai).toString().toLowerCase(Locale.ROOT);
            if(label.contains(name)){ Intent launch=pm.getLaunchIntentForPackage(ai.packageName); if(launch!=null){ reply("Abrindo "+pm.getApplicationLabel(ai)+"."); startActivity(launch); return; }}
        }
        reply("Não encontrei um aplicativo com esse nome.");
    }
    private void showApps(){
        PackageManager pm=getPackageManager(); ArrayList<String> labels=new ArrayList<>(); ArrayList<Intent> intents=new ArrayList<>();
        for(android.content.pm.ApplicationInfo ai:pm.getInstalledApplications(0)){ Intent it=pm.getLaunchIntentForPackage(ai.packageName); if(it!=null){ labels.add(pm.getApplicationLabel(ai).toString()); intents.add(it); }}
        String[] a=labels.toArray(new String[0]); new AlertDialog.Builder(this).setTitle("Aplicativos instalados").setItems(a,(d,w)->startActivity(intents.get(w))).setNegativeButton("Fechar",null).show();
    }
    private void setAlarm(){
        try { TimePickerDialog dialog=new TimePickerDialog(this,(v,h,m)->{ Intent i=new Intent(AlarmClock.ACTION_SET_ALARM); i.putExtra(AlarmClock.EXTRA_HOUR,h); i.putExtra(AlarmClock.EXTRA_MINUTES,m); i.putExtra(AlarmClock.EXTRA_MESSAGE,"Alarme do JARVIS"); if(i.resolveActivity(getPackageManager())!=null) startActivity(i); else reply("Não há aplicativo de relógio compatível."); },8,0,true); dialog.setTitle("Definir alarme"); dialog.show(); }
        catch(Exception e){ reply("Não consegui abrir a configuração de alarme."); }
    }
    private void openWeather(){
        EditText city=new EditText(this); city.setSingleLine(true); city.setHint("Ex.: Jardinópolis, SP");
        new AlertDialog.Builder(this).setTitle("Consultar clima").setMessage("Digite a cidade para consultar a previsão atual.").setView(city)
            .setNegativeButton("Cancelar",null).setPositiveButton("Consultar",(d,w)->{
                String place=city.getText().toString().trim();
                if(place.isEmpty()){ reply("Digite o nome de uma cidade para consultar o clima."); return; }
                status.setText("CONSULTANDO CLIMA..."); network.execute(()->fetchWeather(place));
            }).show();
    }
    private String httpGet(String address) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(address).openConnection(); c.setRequestMethod("GET"); c.setConnectTimeout(10000); c.setReadTimeout(10000);
        try { int code=c.getResponseCode(); if(code<200||code>=300) throw new Exception("Resposta HTTP "+code);
            BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8")); StringBuilder out=new StringBuilder(); String line;
            while((line=r.readLine())!=null) out.append(line); r.close(); return out.toString();
        } finally { c.disconnect(); }
    }
    private void fetchWeather(String place){
        try {
            String q=URLEncoder.encode(place,"UTF-8");
            JSONObject geo=new JSONObject(httpGet("https://geocoding-api.open-meteo.com/v1/search?name="+q+"&count=1&language=pt&format=json"));
            JSONArray results=geo.optJSONArray("results"); if(results==null||results.length()==0) throw new Exception("Cidade não encontrada.");
            JSONObject loc=results.getJSONObject(0); double lat=loc.getDouble("latitude"),lon=loc.getDouble("longitude");
            JSONObject data=new JSONObject(httpGet("https://api.open-meteo.com/v1/forecast?latitude="+lat+"&longitude="+lon+"&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m&timezone=auto"));
            JSONObject cur=data.getJSONObject("current"); String name=loc.optString("name",place),admin=loc.optString("admin1","");
            String result=String.format(Locale.getDefault(),"Clima em %s%s\n%s\nTemperatura: %.1f °C (sensação %.1f °C)\nUmidade: %d%%\nVento: %.1f km/h",name,admin.isEmpty()?"":", "+admin,weatherDescription(cur.optInt("weather_code")),cur.optDouble("temperature_2m"),cur.optDouble("apparent_temperature"),cur.optInt("relative_humidity_2m"),cur.optDouble("wind_speed_10m"));
            runOnUiThread(()->{status.setText("CLIMA ATUALIZADO");reply(result);});
        } catch(Exception e){ runOnUiThread(()->{status.setText("PRONTO");reply("Não consegui consultar o clima: "+e.getMessage());}); }
    }
    private String weatherDescription(int c){
        if(c==0)return "Céu limpo"; if(c<=3)return "Parcialmente nublado"; if(c==45||c==48)return "Neblina";
        if(c>=51&&c<=67)return "Garoa ou chuva"; if(c>=71&&c<=77)return "Neve"; if(c>=80&&c<=82)return "Pancadas de chuva";
        if(c>=85&&c<=86)return "Pancadas de neve"; if(c>=95)return "Trovoadas"; return "Condição variável";
    }
    private void openWhatsApp(){
        EditText phone=new EditText(this); phone.setSingleLine(true); phone.setInputType(android.text.InputType.TYPE_CLASS_PHONE); phone.setHint("Código do país + DDD + número");
        EditText msg=new EditText(this); msg.setHint("Digite sua mensagem"); msg.setMinLines(2); msg.setGravity(Gravity.TOP);
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL); form.setPadding(28,8,28,0); form.addView(phone); form.addView(msg);
        new AlertDialog.Builder(this).setTitle("Mensagem pelo WhatsApp").setMessage("Informe o número com código do país e escreva a mensagem.").setView(form)
            .setNegativeButton("Cancelar",null).setPositiveButton("Continuar",(d,w)->{
                String number=phone.getText().toString().replaceAll("[^0-9]",""); String body=msg.getText().toString().trim();
                if(number.length()<10||body.isEmpty()){reply("Informe um número válido e escreva a mensagem.");return;}
                try { String link="https://wa.me/"+number+"?text="+URLEncoder.encode(body,"UTF-8");
                    reply("Abrindo o WhatsApp com a mensagem preenchida. Confira o destinatário e toque em enviar."); startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(link)));
                } catch(Exception e){reply("Não consegui abrir o WhatsApp neste aparelho.");}
            }).show();
    }
    @Override public void onInit(int statusCode){ if(statusCode==TextToSpeech.SUCCESS) tts.setLanguage(new Locale("pt","BR")); }
    @Override protected void onDestroy(){ network.shutdownNow(); if(tts!=null){tts.stop();tts.shutdown();} super.onDestroy(); }
}
