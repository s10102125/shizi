# Run from parent of src after builddict.py. Inputs phrase.occ and cmudict.dict.
from collections import Counter,defaultdict
import re,math
freq={a[0]:int(a[1]) for a in map(str.split,open('phrase.occ')) if len(a)==2 and a[1].isdigit()}
en=sorted({s.split()[0] for s in open('cmudict.dict') if re.fullmatch('[a-z]{3,22}',s.split()[0])})
pairs=Counter()
for w,n in freq.items():
 if len(w)>1 and n>0:
  for i in range(1,len(w)):pairs[w[i-1:i+1]]+=n
lex=open('src/assets/lex').readlines()
with open('src/assets/lex','w') as f:
 for line in lex:
  k,*ws=line.split()
  print(k,*ws,sep=' ',end='\t',file=f)
  print(round(math.log1p(freq.get(ws[0],0))*10),file=f)
 print("b;_ 嚷\t0",file=f)
 for w in en: print('!'+w,file=f)
 for w,n in pairs.most_common(32000):print(':'+w,n,file=f)
print(len(en))
