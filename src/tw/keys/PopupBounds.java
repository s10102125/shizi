package tw.keys;
final class PopupBounds {
 final int x,y,w,h;
 static int limit(int value,int lo,int hi){return Math.max(lo,Math.min(hi,value));}
 static int margin(int width,int height,int gap){
  return Math.min(gap,Math.max(0,(Math.min(width,height)-1)/2));
 }
 static int room(int height,int top,int bottom,int gap,int min){
  int full=height-2*gap;
  if(top<0||bottom<top||bottom>height)return full;
  int side=Math.max(top,height-bottom)-2*gap;
  return side>=min?side:full;
 }
 static int rows(int room,int fixed,int row){
  return limit((room-fixed)/Math.max(1,row),1,9);
 }
 PopupBounds(int width,int height,int gap,int desiredW,int desiredH,int caret,int top,int bottom){
  int g=margin(height,height,gap),gx=margin(width,width,gap);
  w=limit(desiredW,1,width-2*gx);h=limit(desiredH,1,height-2*g);
  boolean usable=caret>=0&&caret<=width&&bottom>=0&&bottom<=height&&top>=0&&top<=bottom;
  if(!usable){x=(width-w)/2;y=height-h-g;return;}
  int left=caret,up=bottom+g;
  if(up+h+g>height){
   up=top-g-h;
   if(up<g){
    if(caret+w+2*gx<=width)left=caret+gx;
    else if(caret-w-2*gx>=0)left=caret-w-gx;
    up=top>height-bottom?g:height-h-g;
   }
  }
  x=limit(left,gx,width-w-gx);y=limit(up,g,height-h-g);
 }
}
