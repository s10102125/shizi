keys='1qaz2wsxedcrfv5tgbyhnujm8ik,9ol.0p;/-6347'
m=dict(zip('ㄅㄆㄇㄈㄉㄊㄋㄌㄍㄎㄏㄐㄑㄒㄓㄔㄕㄖㄗㄘㄙㄧㄨㄩㄚㄛㄜㄝㄞㄟㄠㄡㄢㄣㄤㄥㄦˊˇˋ˙',keys))
freq={a[0]:int(a[1]) for a in map(str.split,open('phrase.occ')) if len(a)==2 and a[1].isdigit()}
d={}
for f in ['BPMFBase.txt','BPMFMappings.txt']:
 for l in open(f):
  a=l.split()
  if len(a)<2: continue
  w=a[0]; sounds=a[1:2] if 'Base' in f else a[1:]
  if len(sounds)>6 or w in m:continue
  try:k=''.join(''.join(m[c] for c in s)+('' if s[-1] in 'ˊˇˋ˙' else '_') for s in sounds)
  except KeyError:continue
  d.setdefault(k,set()).add(w)
with open('src/assets/lex','w') as o:
 for k,v in sorted(d.items()):print(k,*sorted(v,key=lambda w:(-freq.get(w,0),w)),file=o)
print(len(d))
