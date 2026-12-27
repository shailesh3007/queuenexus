"""Aggregate protected k6 summaries into a credential-free stage table."""
import csv
import json
import pathlib
import sys

root = pathlib.Path('.local-secrets/qn532')
names = ['warm','base','normal','immediate','recovery','pilot-single','pilot-multi','single','multi']
output = csv.writer(sys.stdout, lineterminator='\n')
output.writerow('stage,target,requests,rps,successful,failed,p50_ms,p95_ms,p99_ms,drops,samples,app_cpu,mysql_cpu,ingress_cpu,app_MiB,mysql_MiB,ingress_MiB,k6_CPU,k6_RSS_MiB,connections_end,lock_wait_delta,wait_ms_delta'.split(','))
for name, target in zip(names, [5,10,25,10,10,None,None,None,None]):
    if not (root/(name+'.summary')).exists():
        continue
    m = json.loads((root/(name+'.summary')).read_text())['metrics']
    req = m['http_reqs']
    errors = m['http_req_failed']['passes']
    d = m['http_req_duration']
    if target:
        assert m['checks']['fails']==errors
    stats = (root/(name+'.stats')).read_text().splitlines()
    parts = [[r.split() for r in stats if '-'+svc+'-' in r] for svc in ['app','mysql','ingress']]
    cpu = [max(float(r[1].strip('%')) for r in a) for a in parts]
    mib = [max(float(r[2][:-3]) for r in a if r[2].endswith('MiB')) for a in parts]
    gen = [list(map(float,s.split())) for s in (root/(name+'.generator')).read_text().splitlines()]
    def snapshot(ext):
        return {r.split()[0]:int(r.split()[1]) for r in (root/(name+'.'+ext)).read_text().splitlines()}
    delta=['','','']
    if name not in ('immediate','recovery'):
        before,after=snapshot('before'),snapshot('after')
        delta=[after['Threads_connected']]+[after[k]-before[k] for k in ['Innodb_row_lock_waits','Innodb_row_lock_time']]
    output.writerow([name,target,req['count'],round(req['rate'],4),req['count']-errors,errors,
                     *[round(d[q],3) for q in ['med','p(95)','p(99)']],m.get('dropped_iterations',{}).get('count',0),
                     len(parts[0]),*cpu,*mib,max(r[0] for r in gen),round(max(r[1] for r in gen)/1024,2),*delta])
