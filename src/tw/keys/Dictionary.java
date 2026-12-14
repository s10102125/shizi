package tw.keys;
import android.content.*;
import android.speech.tts.*;
import android.widget.Toast;
import java.io.*;
import java.util.*;
final class Dictionary {
 static String word(String raw){
  String w=raw.trim().replace('’','\'').replaceAll("^[^a-zA-Z]+|[^a-zA-Z]+$","").toLowerCase(Locale.ROOT);
  return w.matches("[a-z][a-z'-]{0,39}")?w:"";
 }
 static String phrase(String raw){
  String p=raw.trim().replace('’','\'').replaceAll("\\s+"," ")
   .replaceAll("^[^a-zA-Z]+|[^a-zA-Z]+$","").toLowerCase(Locale.ROOT);
  String[] parts=p.split(" ");
  if(parts.length<2||parts.length>6||p.length()>60)return "";
  for(String part:parts)if(!part.matches("[a-z][a-z'-]{0,39}"))return "";
  return p;
 }
 static String[] readPhrase(Context ctx,String p){
  String[] exact=read(ctx,p);
  if(exact!=null)return exact;
  StringBuilder body=new StringBuilder();
  for(String part:p.split(" ")){
   String[] data=read(ctx,part);
   if(body.length()>0)body.append("\n\n");
   body.append(part);
   if(data==null)body.append("　（查無此字）");
   else{
    if(!data[1].isEmpty())body.append(" [").append(data[1]).append("]");
    body.append("\n").append(data[2].split("\n")[0]);
   }
  }
  return new String[]{p,"",body.toString()};
 }
 static String[] read(Context ctx,String w){
  if(w.isEmpty())return null;
  try(BufferedReader in=new BufferedReader(new InputStreamReader(ctx.getAssets().open("dict/"+w.substring(0,Math.min(2,w.length()))+".txt"),"UTF-8"))){
   String line;while((line=in.readLine())!=null){
    if(line.startsWith(w+"\t")){
     String[] f=line.split("\t",3);
     if(f.length==3){f[2]=f[2].replace('|','\n');return f;}
    }
   }
  }catch(IOException ignored){}
  return null;
 }
 static class Audio {
  Context app;TextToSpeech engine;String pending;boolean ready;
  Audio(Context c){app=c.getApplicationContext();}
  void unavailable(){Toast.makeText(app,"無法播放，請先安裝系統英文離線語音包",Toast.LENGTH_LONG).show();}
  void play(String word){
   pending=word;
   if(engine==null){
    engine=new TextToSpeech(app,status->new android.os.Handler(app.getMainLooper()).post(()->{
     if(engine==null)return;
     if(status==TextToSpeech.SUCCESS&&engine.getVoices()!=null){
      Voice pick=null;
      for(Voice v:engine.getVoices())if(!v.isNetworkConnectionRequired()&&"en".equals(v.getLocale().getLanguage())&&(v.getFeatures()==null||!v.getFeatures().contains("notInstalled"))){
       pick=v;if("US".equals(v.getLocale().getCountry()))break;
      }
      ready=pick!=null&&engine.setVoice(pick)==TextToSpeech.SUCCESS;
     }
     speak();
    }));
   }else speak();
  }
  void speak(){if(!ready||engine.speak(pending,TextToSpeech.QUEUE_FLUSH,null,"word")==TextToSpeech.ERROR)unavailable();}
  void close(){if(engine!=null){engine.stop();engine.shutdown();engine=null;}}
 }
}
