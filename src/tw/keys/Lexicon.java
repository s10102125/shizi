package tw.keys;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

// A single UTF-8 buffer. Chinese readings use open addressing; English words
// are sorted in the asset and searched directly without allocating substrings.
final class Lexicon {
 private byte[] bytes;
 private int[] lines=new int[300000], slots=new int[262144], words=new int[120000];
 private int count,used,wordCount;
 final List<String> english=new AbstractList<String>(){
  public int size(){return wordCount;}
  public String get(int i){
   if(i<0||i>=wordCount)throw new IndexOutOfBoundsException();
   return string(words[i],1);
  }
 };
 private int end(int i){
  int last=lines[i+1]-1;
  return last>lines[i]&&bytes[last-1]=='\r'?last-1:last;
 }
 private String string(int i,int skip){
  int from=lines[i]+skip;
  return new String(bytes,from,end(i)-from,StandardCharsets.UTF_8);
 }
 private static int mix(int hash){return hash^(hash>>>16);}
 private boolean equal(int line,String k){
  int pos=lines[line];
  if(pos+k.length()>=end(line)||bytes[pos+k.length()]!=' ')return false;
  for(int j=0;j<k.length();j++)if(bytes[pos+j]!=k.charAt(j))return false;
  return true;
 }
 private int slot(String k){
  int mask=slots.length-1,pos=mix(k.hashCode())&mask;
  while(slots[pos]!=0&&!equal(slots[pos]-1,k))pos=(pos+1)&mask;
  return pos;
 }
 boolean containsKey(String k){return slots[slot(k)]!=0;}
 String get(String k){
  int line=slots[slot(k)]-1;
  return line<0?null:string(line,k.length()+1);
 }
 int size(){return used;}
 private String key(int line)throws IOException{
  int p=lines[line],start=p,stop=end(line);
  while(p<stop&&bytes[p]!=' ')p++;
  if(p==start||p>=stop)throw new IOException("Bad reading at line "+line);
  return new String(bytes,start,p-start,StandardCharsets.US_ASCII);
 }
 Iterable<String> keySet(){
  return ()->new Iterator<String>(){
   int n=0;
   public boolean hasNext(){while(n<slots.length&&slots[n]==0)n++;return n<slots.length;}
   public String next(){
    if(!hasNext())throw new NoSuchElementException();
    try{return key(slots[n++]-1);}catch(IOException e){throw new IllegalStateException(e);}
   }
  };
 }
 int search(String query){
  int lo=0,hi=wordCount-1;
  while(lo<=hi){
   int mid=(lo+hi)>>>1,line=words[mid],p=lines[line]+1,len=end(line)-p;
   int diff=0;
   for(int j=0;j<Math.min(len,query.length());j++){
    diff=bytes[p+j]-query.charAt(j);if(diff!=0)break;
   }
   if(diff==0)diff=len-query.length();
   if(diff==0)return mid;
   if(diff<0)lo=mid+1;else hi=mid-1;
  }
  return -lo-1;
 }
 private void put(int line,String k)throws IOException{
  if(used*3>=slots.length*2){
   int[] previous=slots;slots=new int[previous.length*2];used=0;
   for(int x:previous)if(x!=0)put(x-1,key(x-1));
  }
  int p=slot(k);if(slots[p]==0)used++;slots[p]=line+1;
 }
 Lexicon(InputStream file,Engine engine)throws IOException{
  int size=0;
  try(InputStream in=file){
   bytes=new byte[Math.max(65536,Math.min(in.available()+1,8388608))];
   for(;;){
    if(size==bytes.length)bytes=Arrays.copyOf(bytes,bytes.length*2);
    int n=in.read(bytes,size,bytes.length-size);if(n<0)break;
    if(n==0)throw new IOException("Stopped reading dictionary");
    size+=n;
   }
  }
  if(size==0)throw new IOException("Empty dictionary");
  if(bytes[size-1]!='\n')bytes[size++]='\n';
  if(bytes.length-size>65536)bytes=Arrays.copyOf(bytes,size);
  for(int p=0;p<size;p++){
   if(bytes[p]!='\n')continue;
   if(count+1==lines.length)lines=Arrays.copyOf(lines,lines.length*2);
   int i=count++;lines[count]=p+1;
   byte first=bytes[lines[i]];
   if(first=='!'){
    if(wordCount==words.length)words=Arrays.copyOf(words,words.length*2);
    words[wordCount++]=i;
   }else if(first==':'){
    String s=string(i,1);int split=s.lastIndexOf(' ');
    if(split==2){
     String w=s.substring(0,split);
     engine.pairs.put(w,Integer.parseInt(s.substring(split+1)));
     engine.continuation.putIfAbsent(w.substring(0,1),w.substring(1));
    }
   }else{
    String k=key(i);put(i,k);
    if(k.length()<=4&&Engine.single(k))
     for(int j=1;j<k.length();j++)engine.prefix.add(k.substring(0,j));
   }
  }
 }
}
