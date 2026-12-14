package tw.keys;
final class Bindings {
 static final String[] keys={"lookupKey","symbolKey","bookKey"};
 static final String[] names={"查單字","符號選單","快捷文字本"};
 static String label(int i){return i==0?"未指定":"F"+(i+3);}
 static int match(int code,int[] values){
  int n=code-133;
  if(n<1||n>9)return -1;
  for(int i=0;i<values.length;i++)if(values[i]==n)return i;
  return -1;
 }
 static boolean allowed(int action,int value,int[] values){
  return value>=0&&value<=9&&(value==0||match(value+133,values)<0||values[action]==value);
 }
}
