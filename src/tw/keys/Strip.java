package tw.keys;
import android.graphics.*;

import android.text.*;
import android.text.style.ReplacementSpan;
import android.widget.TextView;
import android.content.Context;
final class Strip extends TextView {
 boolean night; Finish surface;
 android.graphics.drawable.Drawable lens;
 int ink,muted,accent,selected,edge,base;
 final float d;
 Strip(Context ctx,boolean popup){
  super(ctx);
  d=getResources().getDisplayMetrics().density;
  theme(popup);
  setTextSize(17);setIncludeFontPadding(false);
  setPadding(dp(7),dp(6),dp(7),dp(6));setGravity(android.view.Gravity.CENTER_VERTICAL);
  setBreakStrategy(Layout.BREAK_STRATEGY_SIMPLE);setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE);
  if(popup)setElevation(5*d);
 }
 void theme(boolean popup){
  night=Glass.dark(getContext());
  base=night?0xff272727:0xfffafafa;
  ink=night?0xfff6f6f6:0xff2a2a2a;
  muted=night?0xffd1d1d1:0xff595959;
  edge=night?0xff515151:0xffe9e9e9;
  accent=night?0xffe4e4e4:0xff474747;
  selected=night?0xff545454:0xffe5e5e5;
  if(popup){
   surface=Finish.read(getContext());ink=surface.ink;accent=ink;muted=surface.small;
   lens=surface.highlight(d);selected=surface.focus;edge=surface.edge;setBackground(surface.surface(d));
  }else setBackground(new Glass(getContext(),0,3));
  setTextColor(ink);
 }
 int dp(int n){return Math.round(n*d);}
 class Part extends ReplacementSpan{
  String label,value;int style;
  Part(String label,String value,int style){this.label=label;this.value=value;this.style=style;}
  Paint pen(Paint p,boolean small){
   Paint q=new Paint(p);q.setTypeface(Typeface.create("sans-serif-medium",0));
   q.setTextSize(p.getTextSize()*(small?.72f:1));q.setColor(style==1&&surface!=null?surface.active:style<=1?accent:small?muted:ink);return q;
  }
  float labelWidth(Paint p){return label.isEmpty()?0:pen(p,true).measureText(label)+dp(style==3?18:7);}
  public int getSize(Paint p,CharSequence text,int start,int end,Paint.FontMetricsInt fm){
   if(fm!=null){p.getFontMetricsInt(fm);fm.top=fm.ascent-=dp(7);fm.bottom=fm.descent+=dp(7);}
   return Math.round(labelWidth(p)+pen(p,style==0).measureText(value)+dp(20));
  }
  void write(Canvas c,Paint p,String v,float x,float mid){c.drawText(v,x,mid-(p.ascent()+p.descent())/2,p);}
  public void draw(Canvas c,CharSequence s,int a,int b,float x,int top,int y,int bottom,Paint p){
   float mid=(top+bottom)/2f,w=getSize(p,s,a,b,null);Paint fill=new Paint(1);
   if(style==1&&lens!=null){lens.setBounds(Math.round(x),top,Math.round(x+w),bottom);lens.draw(c);}else if(style==1){fill.setColor(selected);c.drawRoundRect(x,top+d,x+w,bottom-d,9*d,9*d,fill);}
   if(style==0||style==3){fill.setColor(edge);float line=style==0?x+w-2*d:x+2*d;c.drawRect(line,mid-8*d,line+d,mid+8*d,fill);}
   if(style==3){fill.setColor(edge);c.drawRoundRect(x+10*d,mid-10*d,x+labelWidth(p)+2*d,mid+10*d,5*d,5*d,fill);}
   if(!label.isEmpty())write(c,pen(p,true),label,x+dp(style==3?15:10),mid);
   write(c,pen(p,style==0),value,x+dp(10)+labelWidth(p),mid);
  }
 }
 void add(SpannableStringBuilder s,String k,String v,int style){
  if(s.length()>0)s.append(" ");
  int at=s.length();s.append(k).append(v);s.setSpan(new Part(k,v,style),at,s.length(),33);
 }
 void render(Engine e,boolean picking){
  if(!picking&&e.phoneticPreview()){
   setPadding(dp(13),dp(8),dp(13),dp(8));
   setText(e.tail);return;
  }
  setPadding(dp(7),dp(6),dp(7),dp(6));
  SpannableStringBuilder s=new SpannableStringBuilder();
  if(!e.right.isEmpty())s.append(e.left()).append("│").append(e.suffix).append("\n");
  add(s,"",picking?"選字":"中英",0);
  if(picking){
  int start=e.index/9*9;
  for(int i=start;i<Math.min(start+9,e.choices.size());i++)
   add(s,Integer.toString(i-start+1),e.choices.get(i),i==e.index?1:2);
  }
  String hint=e.suggest();
  if(!hint.isEmpty()&&hint.length()<=24)add(s,"→ / Tab",hint,3);
  if(e.choices.isEmpty()&&hint.isEmpty())s.append("  ").append(e.tail);
  setText(s);
 }
}
