package tw.keys;

import java.io.*;
import java.util.*;

public class DeskTest {
 static int count;
 static void check(String label,boolean good){if(!good)throw new AssertionError(label);count++;System.out.println("PASS "+label);}
 public static void main(String[] argv)throws Exception{
  Engine e=new Engine(new FileInputStream("src/assets/lex"));
  Map<String,String> prefs=new HashMap<>();
  e.parse("su3cl3",prefs);
  check("注音組字",e.display().equals("你好"));
  DeskMenu pick=new DeskMenu(DeskMenu.Mode.PICK,e.choices,e.index);
  check("下鍵選單首選",pick.values.get(pick.number(1)).equals("你好"));
  List<String> filler=new ArrayList<>();
  for(int i=0;i<22;i++)filler.add(""+i);
  DeskMenu grid=new DeskMenu(DeskMenu.Mode.PICK,filler,0);
  grid.next(grid.stride());check("直式選單向下一列",grid.index==1);grid.next(-grid.stride());check("直式選單向上一列",grid.index==0);
  check("符號保留三欄",DeskMenu.symbols().stride()==3);
  grid.flip(1);
  check("下一頁數字 2",grid.number(2)==10);
  grid.flip(1);
  check("末頁停在有效欄位",grid.page()==3&&grid.number(5)==-1);
  grid.flip(1);
  check("翻頁循環",grid.page()==1);
  grid.next(-1);
  check("向左循環",grid.index==21);
  check("游標尾端接受預測",e.suggest().equals("嗎")&&e.accept().equals("你好嗎"));
  e.move(true,prefs);
  check("游標中間不接受預測",e.suggest().isEmpty()&&!e.right.isEmpty());
  Engine.Alternates a=e.alternatives(prefs);
  check("上鍵保留已組好的前文",a.prefix.equals("你")&&a.replace(0).equals("你好"));
  check("上鍵列出原始按鍵",a.values.contains("cl3"));
  check("上鍵列出注音",a.values.contains("ㄏㄠˇ"));
  check("上鍵不改動未選的組字",e.display().equals("你好")&&e.right.equals("cl3"));
  e.right=e.suffix="";
  e.parse("su3cl3ji3",prefs);e.move(true,prefs);e.move(true,prefs);
  a=e.alternatives(prefs);
  check("替代文字保留右側剩餘組字",a.prefix.equals("你")&&a.suffix.equals("我")&&a.replace(0).equals("你好我"));
  e.right=e.suffix="";e.parse("Pythno",prefs);
  check("英文糾錯仍正常",e.accept().equals("Python"));
  e.book=Collections.singletonMap("mail","你好\n明天見");e.parse("//mail",prefs);
  check("保留多行快捷方式",e.accept().equals("你好\n明天見"));
  DeskMenu sym=DeskMenu.symbols();
  check("重音符號選單索引",sym.values.get(sym.number(1)).equals("，"));
  sym.category(1);
  check("切換類別更新候選",sym.values.get(sym.number(1)).equals("「"));
  sym.category(-1);
  check("往回切換類別",sym.group==0);
  check("Ctrl 標點映射",DeskMenu.punctuation('.').equals("。")&&DeskMenu.punctuation('c').isEmpty());
  DeskMenu empty=new DeskMenu(DeskMenu.Mode.SHELF,Collections.emptyList(),0);empty.next(3);empty.flip(1);
  check("空文字本方向鍵安全",empty.number(1)==-1&&empty.index==0);
  check("文字本縮圖不剪壞表情字元",DeskMenu.preview("甲🙂乙\n下一行",2).equals("甲🙂…"));
  System.out.println(count+" new engine/menu cases passed");
 }
}
