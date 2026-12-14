package tw.keys;
import java.io.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

final class Archive {
 static final int MAX=4*1024*1024;
 static final String HEAD="SHIZI-1\n";
 final Map<String,String> personal=new TreeMap<>(),book=new TreeMap<>();
 final Set<String> words=new LinkedHashSet<>();
 static void require(boolean ok)throws IOException{if(!ok)throw new IOException("Invalid archive");}
 static String sum(byte[] bytes)throws IOException{
  try{return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(bytes));}
  catch(java.security.NoSuchAlgorithmException e){throw new IOException(e);}
 }
 void add(String tag,String key,String value)throws IOException{
  if(tag.equals("E")){
   require(key.matches("[a-zA-Z-]{2,32}")&&value.equals("-"));
   words.add(key);require(words.size()<=200);return;
  }
  boolean b=tag.equals("B");
  require(b||tag.equals("P"));
  require(!key.startsWith("//")&&key.matches(b?"[a-z][a-z0-9-]{0,39}":"[a-z0-9,.;_/-]{1,40}"));
  require(!value.trim().isEmpty()&&value.length()<=(b?4000:80)&&value.indexOf(0)<0);
  Map<String,String> target=b?book:personal;
  require(target.size()<10000&&!target.containsKey(key));target.put(key,value);
 }
 void collect(Map<String,?> p,Map<String,?> b,String english)throws IOException{
  for(Map.Entry<String,?> it:p.entrySet())add("P",it.getKey(),(String)it.getValue());
  for(Map.Entry<String,?> it:b.entrySet())add("B",it.getKey(),(String)it.getValue());
  for(String w:english.split("[,，\\s]+"))if(!w.isEmpty())add("E",w,"-");
 }
 byte[] encode()throws IOException{
  StringBuilder s=new StringBuilder(HEAD);
  for(String w:words)s.append("E\t").append(w).append("\t-\n");
  for(Map<String,String> group:Arrays.asList(personal,book)){
   for(Map.Entry<String,String> it:group.entrySet()){
    s.append(group==personal?"P\t":"B\t").append(it.getKey()).append('\t');
    s.append(Base64.getEncoder().encodeToString(it.getValue().getBytes(StandardCharsets.UTF_8))).append('\n');
    require(s.length()<MAX);
   }
  }
  String hash=sum(s.toString().getBytes(StandardCharsets.UTF_8));
  byte[] out=s.append("#").append(hash).toString().getBytes(StandardCharsets.UTF_8);
  require(out.length<=MAX);return out;
 }
 static Archive read(InputStream input)throws IOException{
  ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] chunk=new byte[8192];
  for(int n;(n=input.read(chunk))!=-1;){require(n>0&&out.size()+n<=MAX);out.write(chunk,0,n);}
  String text=new String(out.toByteArray(),StandardCharsets.UTF_8);
  int cut=text.lastIndexOf('#');require(text.startsWith(HEAD)&&cut>=HEAD.length());
  String payload=text.substring(0,cut);
  require(payload.endsWith("\n")&&sum(payload.getBytes(StandardCharsets.UTF_8)).equals(text.substring(cut+1)));
  Archive data=new Archive();
  try(BufferedReader r=new BufferedReader(new StringReader(payload))){
   r.readLine();
   for(String line;(line=r.readLine())!=null;){
    require(line.length()<17000);String[] cols=line.split("\t",-1);require(cols.length==3);
    String value=cols[2];
    if(!cols[0].equals("E"))value=StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(Base64.getDecoder().decode(value))).toString();
    data.add(cols[0],cols[1],value);
   }
  }catch(IllegalArgumentException e){throw new IOException(e);}
  return data;
 }
 int count(){return personal.size()+book.size()+words.size();}
 int merge(Archive incoming)throws IOException{
  Set<String> combined=new LinkedHashSet<>(words);combined.addAll(incoming.words);
  require(combined.size()<=200);
  int conflicts=0;
  for(int i=0;i<2;i++){
   Map<String,String> dst=i==0?personal:book,src=i==0?incoming.personal:incoming.book;
   for(Map.Entry<String,String> item:src.entrySet()){
    String old=dst.putIfAbsent(item.getKey(),item.getValue());
    if(old!=null&&!old.equals(item.getValue()))conflicts++;
   }
   require(dst.size()<=10000);
  }
  words.addAll(incoming.words);return conflicts;
 }
}
