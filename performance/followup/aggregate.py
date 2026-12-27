"""Export safe aggregate metrics from private k6 and Docker samples."""
from pathlib import Path
import csv
import json
import sys
from statistics import mean

folder = Path('.local-secrets/qn532/aware')
output = csv.writer(sys.stdout,lineterminator='\n')
output.writerow('stage,target,seconds,requests,rps,tracker,dashboard,verified,limited,other,drops,success50,success95,success99,tracker95,dashboard95,rejected95,other95,samples,app_avg,mysql_avg,ingress_avg,app_peak,mysql_peak,ingress_peak,app_mem,mysql_mem,ingress_mem,client_cpu,client_rss,connected_start,connected_end,running_end,conn_highwater,waits,wait_ms'.split(','))
for stage in ['25','50','100','200','stable']:
    def read(suffix):
        return (folder/(stage+'.'+suffix)).read_text()
    if not (folder/(stage+'.summary')).is_file():
        continue
    m=json.loads(read('summary'))['metrics']
    def count(k):
        return int(m.get(k,{}).get('count',0))
    def duration(k,percentile='p(95)'):
        return round(m[k][percentile],3) if m.get(k,{}).get(percentile) is not None and (k!='rejected' or count('limited')) and (k!='other' or count('bad')) else ''
    requests=count('http_reqs')
    assert requests==count('verified')+count('limited')+count('bad')
    assert count('verified')==m['checks']['passes']
    parts=[s.split() for s in read('stats').splitlines()]
    cpu=[]
    memory=[]
    for service in ['app','mysql','ingress']:
        rows=[r for r in parts if '-'+service+'-' in r[0]]
        cpu.append([float(r[1][:-1]) for r in rows])
        memory.append(max(float(r[2][:-3])*{'MiB':1,'GiB':1024,'KiB':1/1024}[r[2][-3:]] for r in rows))
    client=[list(map(float,line.split())) for line in read('gen').splitlines()]
    first,last=[dict((s.split()[0],int(s.split()[1])) for s in read(n).splitlines()) for n in ['before','after']]
    elapsed=round(requests/m['http_reqs']['rate'],3) if stage=='stable' else 30
    if stage=='stable':
        rate=int((folder/"hold-rate").read_text())
    else:
        rate=int(stage)
    output.writerow([stage,rate,elapsed,requests,round(m['http_reqs']['rate'],3),count('customer_reads'),requests-count('customer_reads'),count('verified'),count('limited'),count('bad'),count('dropped_iterations'),duration('good','med'),duration('good'),duration('good','p(99)'),duration('tracker'),duration('dashboard'),duration('rejected'),duration('other'),len(cpu[0]),*[round(mean(r),2) for r in cpu],*[max(r) for r in cpu],*memory,max(r[0] for r in client),round(max(r[1] for r in client)/1024,1),first['Threads_connected'],last['Threads_connected'],last['Threads_running'],last['Max_used_connections'],last['Innodb_row_lock_waits']-first['Innodb_row_lock_waits'],last['Innodb_row_lock_time']-first['Innodb_row_lock_time']])
