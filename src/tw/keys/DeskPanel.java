package tw.keys;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.*;

final class DeskPanel extends LinearLayout {
 final int ink,muted,accent,selected,soft;
 int listWidth;
 static int capacity(Context ctx,DeskMenu menu,int room){
  float d=ctx.getResources().getDisplayMetrics().density;
  if(menu.mode==DeskMenu.Mode.SHELF)return PopupBounds.rows(room,Math.round(70*d),Math.round(24*d)+2*Math.round(2*d));
  if(menu.mode==DeskMenu.Mode.ALTERNATE)return 7;
  if(menu.mode!=DeskMenu.Mode.PICK)return DeskMenu.PAGE;
  TextView word=new TextView(ctx);word.setTextSize(Finish.read(ctx).font);
  word.setTypeface(Typeface.DEFAULT_BOLD);word.setIncludeFontPadding(false);
  TextView footer=new TextView(ctx);footer.setTextSize(10);
  int row=Math.max(Math.round(24*d),word.getLineHeight()+Math.round(3*d));
  int fixed=Math.round(7*d)+Math.round(6*d)+Math.max(Math.round(20*d),footer.getLineHeight()+Math.round(2*d));
  return PopupBounds.rows(room,fixed,row);
 }
 void buildList(Context ctx,DeskMenu menu){
  Finish f=Finish.read(ctx);
  setPadding(dp(6),dp(7),dp(6),dp(6));
  setBackground(f.surface(getResources().getDisplayMetrics().density));setElevation(dp(5));
  TextView foot=label(menu.page()+" / "+menu.pages(),10,f.small);
  foot.setGravity(Gravity.CENTER);
  listWidth=Math.max(dp(f.width),dp(23)+(int)foot.getPaint().measureText(foot.getText().toString()));
  int end=Math.min(menu.values.size(),menu.base()+menu.capacity);
  for(int i=menu.base();i<end;i++){
   boolean active=menu.index==i;
   LinearLayout row=new LinearLayout(ctx);
   if(active){
    row.setBackground(f.highlight(getResources().getDisplayMetrics().density));
   }
   TextView key=label(String.valueOf(i-menu.base()+1),Math.max(11,f.font-5),active?f.active:f.small);
   key.setGravity(Gravity.CENTER);
   TextView word=label(menu.values.get(i),f.font,active?f.active:f.ink);
   word.setIncludeFontPadding(false);
   if(active)word.setTypeface(Typeface.DEFAULT_BOLD);
   listWidth=Math.max(listWidth,dp(48)+(int)word.getPaint().measureText(menu.values.get(i)));
   row.addView(key,new LayoutParams(dp(26),-1));
   row.addView(word,new LayoutParams(0,-1,1));
   addView(row,new LayoutParams(-1,Math.max(dp(24),word.getLineHeight()+dp(3))));
  }
  listWidth=Math.min(listWidth,dp(340));
  if(menu.pages()>1)addView(foot,new LayoutParams(-1,Math.max(dp(20),foot.getLineHeight()+dp(2))));
 }
 DeskPanel(Context ctx,Strip colors,DeskMenu menu) {
  super(ctx);
  ink=colors.ink;muted=colors.muted;accent=colors.accent;selected=colors.selected;
  soft=colors.night?0x55313131:0x66ffffff;
  setOrientation(VERTICAL);setPadding(dp(10),dp(8),dp(10),dp(8));
  setBackground(new Glass(ctx,18,3));setElevation(dp(7));
  if(menu.mode==DeskMenu.Mode.PICK){buildList(ctx,menu);return;}
  if(menu.mode!=DeskMenu.Mode.ALTERNATE){
   LinearLayout head=new LinearLayout(ctx);head.setGravity(Gravity.CENTER_VERTICAL);
   String title=menu.mode==DeskMenu.Mode.SYMBOL?"符號  ·  "+DeskMenu.GROUPS[menu.group]:"快捷文字本";
   TextView name=label(title,14,accent);name.setTypeface(Typeface.DEFAULT_BOLD);
   head.addView(name,new LayoutParams(0,dp(28),1));
   head.addView(label(menu.page()+" / "+menu.pages(),11,muted));addView(head);
  }
  if(menu.values.isEmpty()){
   TextView empty=label(menu.mode==DeskMenu.Mode.SHELF?"還沒有收藏，請到「快捷文字本」新增。":"目前沒有可用的替代文字。",13,muted);
   addView(empty,new LayoutParams(-1,dp(39)));
  } else {
   int cols=menu.mode==DeskMenu.Mode.SHELF?1:menu.mode==DeskMenu.Mode.ALTERNATE?Math.max(1,Math.min(menu.values.size(),menu.base()+menu.capacity)-menu.base()):DeskMenu.COLS;
   int last=Math.min(menu.values.size(),menu.base()+menu.capacity);
   for(int k=menu.base();k<last;k+=cols){
    LinearLayout row=new LinearLayout(ctx);
    for(int c=0;c<cols;c++){
     int i=k+c; boolean has=i<last;
     LayoutParams layout=new LayoutParams(0,dp(menu.mode==DeskMenu.Mode.ALTERNATE?38:cols==1?24:34),1);
     layout.setMargins(dp(2),dp(2),dp(2),dp(2));
     TextView cell=label(has?(menu.mode==DeskMenu.Mode.ALTERNATE?menu.values.get(i):(i-menu.base()+1)+"  "+menu.values.get(i)):"",menu.mode==DeskMenu.Mode.ALTERNATE?16:cols==1?12:15,ink);
     cell.setPadding(dp(7),0,dp(5),0);
     cell.setGravity((cols==1?Gravity.START:Gravity.CENTER_HORIZONTAL)|Gravity.CENTER_VERTICAL);
     if(has){
      boolean active=i==menu.index;
      GradientDrawable g=new GradientDrawable();
      g.setColor(active?selected:soft);g.setCornerRadius(dp(8));cell.setBackground(g);
      if(active){cell.setTypeface(Typeface.DEFAULT_BOLD);cell.setTextColor(accent);}
     }
     row.addView(cell,layout);
    }
    addView(row);
   }
  }
  String hint=menu.mode==DeskMenu.Mode.SYMBOL?"Tab / PgUp / PgDn 換類  ·  Space 文字本":menu.mode==DeskMenu.Mode.ALTERNATE?"←→ 移動  ·  Enter 確認  ·  Esc 返回":"方向鍵移動  ·  1–9 選擇  ·  Esc 返回";
  TextView foot=label(hint,10,muted);
  LayoutParams footer=new LayoutParams(-1,dp(22));footer.topMargin=dp(3);addView(foot,footer);
 }
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView label(String s,int size,int color){
  TextView out=new TextView(getContext());out.setText(s);out.setTextSize(size);out.setTextColor(color);
  out.setGravity(Gravity.CENTER_VERTICAL);out.setSingleLine(true);out.setEllipsize(TextUtils.TruncateAt.END);return out;
 }
}
