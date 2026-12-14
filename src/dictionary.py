from opencc import OpenCC
import csv,re,collections,pathlib
cc=OpenCC('s2twp')
groups=collections.defaultdict(dict)
for row in csv.DictReader(open('dict.csv',encoding='utf-8')):
 w=' '.join(row['word'].lower().split())
 if not re.fullmatch("[a-z][a-z'-]{0,39}( [a-z][a-z'-]{0,39}){0,5}",w) or len(w)>60 or not row['translation'].strip():continue
 def clean(s):return ' '.join(s.split()).replace('\\n','|')
 groups[w[:2]][w]=clean(row['phonetic'])+'\t'+clean(row['translation'])[:500]
out=pathlib.Path('src/assets/dict');out.mkdir(exist_ok=True)
for prefix,g in groups.items():
 lines=['\t'.join([k,v]) for k,v in sorted(g.items())]
 (out/(prefix+'.txt')).write_text(cc.convert('\n'.join(lines)),encoding='utf8')
print(len(groups),sum(map(len,groups.values())))
