package tw.keys;
import java.util.*;
public class WindowTest {
 static int n;
 static void ok(boolean b){if(!b)throw new AssertionError("window "+n);n++;}
 public static void main(String[] args){
  for(int w:new int[]{1,12,96,160,320,740,1280,1920})
   for(int h:new int[]{1,14,100,160,220,440,720,1200})
    for(int[] size:new int[][]{{100,258},{160,331},{368,244},{390,321}})
     for(int x:new int[]{-1,0,w/2,w,w+1})
      for(int y:new int[]{-1,0,h/2,h,h+1}){
       PopupBounds p=new PopupBounds(w,h,8,size[0],size[1],x,Math.max(0,y-24),y);
       ok(p.x>=0&&p.y>=0&&p.w>=1&&p.h>=1&&p.x+p.w<=w&&p.y+p.h<=h);
       if(x>=0&&x<=w&&y>=0&&y<=h&&h-y>=size[1]+16)ok(p.y>=y+8);
       else if(x>=0&&x<=w&&y>=0&&y<=h&&y-24>=size[1]+16)ok(p.y+p.h<=y-32);
      }
  ArrayList<String> a=new ArrayList<>();for(int i=0;i<111;i++)a.add(""+i);
  DeskMenu m=new DeskMenu(DeskMenu.Mode.PICK,a,0);
  for(int cap=1;cap<=9;cap++){
   m.capacity=cap;
   for(int i=0;i<111;i++){
    m.index=i;ok(m.number(1+i%cap)==i);ok(m.number(cap+1)==-1);
    int page=m.page();m.flip(1);ok(m.page()==page%m.pages()+1&&m.index<111);
   }
  }
  ok(PopupBounds.rows(320,33,25)==9);
  ok(PopupBounds.rows(160,33,25)==5);
  ok(PopupBounds.room(400,160,190,8,132)==194);
  ok(PopupBounds.room(200,-1,-1,8,132)==184);
  System.out.println(n+" layout and pagination assertions passed");
 }
}
