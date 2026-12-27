import sys,json
from pathlib import Path
prefix,rate,sec=sys.argv[1:]
def read(ext):
    return Path(prefix+'.'+ext).read_text()
m=json.loads(read('summary'))['metrics']
print(rate, m['http_reqs']['count'],m.get('verified',{}).get('count'),m.get('limited',{}).get('count',0),flush=True)
safe=True
samples=read('stats').splitlines()
for key,cap in [('app',90),('mysql',90),('ingress',20)]:
    rows=[r.split() for r in samples if '-'+key+'-' in r]
    if len(rows)<3:raise ValueError('insufficient monitoring')
    for i in range(2,len(rows)):
        if min(float(r[1][:-1]) for r in rows[i-2:i+1])>=cap*.95:
            safe=False
    def mib(s):
        return float(s[:-3])*{'MiB':1,'GiB':1024,'KiB':1/1024}[s[-3:]]
    if any(mib(r[2])>mib(r[4])*.9 for r in rows):safe=False
if not (safe and m['http_reqs']['count']>=int(rate)*int(sec)*.99 and m['checks']['fails']==0 and m['good']['p(95)']<=500 and m['good']['p(99)']<=2000 and m.get('dropped_iterations',{}).get('count',0)==0):
    sys.exit(1)
