import re, sys
from pathlib import Path
src = Path('forge/build/src8')
pat = re.compile(r'\bswitch\s*\(')
def match(s, i):
    d=0
    n=len(s)
    while i<n:
        c=s[i]
        if c=='"':
            i+=1
            while i<n:
                if s[i]=='\\': i+=2; continue
                if s[i]=='"': i+=1; break
                i+=1
            continue
        if c=="'":
            i+=1
            while i<n:
                if s[i]=='\\': i+=2; continue
                if s[i]=="'": i+=1; break
                i+=1
            continue
        if c in '({[': d+=1
        elif c in ')}]':
            d-=1
            if d==0: return i
        i+=1
    return -1
kinds={}
rows=[]
for p in sorted(src.rglob('*.java')):
    s=p.read_text(encoding='utf-8')
    for m in pat.finditer(s):
        par=match(s, m.end()-1)
        if par<0: continue
        rest=s[par+1:]
        bm=re.search(r'\{', rest)
        if not bm: continue
        br=par+1+bm.start()
        end=match(s, br)
        if end<0: continue
        body=s[br+1:end]
        arrow='->' in body
        before=s[max(0,m.start()-40):m.start()].strip()
        kind='unknown'
        if before.endswith('return'): kind='return-switch'
        elif before.endswith('='): kind='assign-switch'
        elif before.endswith('(') or before.endswith(','): kind='arg-switch'
        elif before.endswith('->'): kind='lambda-switch'
        elif before.endswith(':'): kind='label-switch'
        elif re.search(r'\byield$', before): kind='yield-switch'
        else: kind='stmt/other'
        kinds[kind]=kinds.get(kind,0)+1
        rows.append((str(p.relative_to(src)), s[:m.start()].count('\n')+1, kind, 'arrow' if arrow else 'colon'))
print('total switches:', len(rows))
for k,v in sorted(kinds.items(), key=lambda x:-x[1]): print(' ', k, v)
print('--- arrow switches ---')
for r in rows:
    if r[3]=='arrow': print(r[0], r[1], r[2])
