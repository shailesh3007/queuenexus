"""Historical fixture pilot only. Use only after the read workload on a fresh disposable stack."""
from pathlib import Path
import json,subprocess,uuid
import requests

w=Path('.local-secrets/qn532')
pool=json.loads((w/'sessions.json').read_text())
for i in [1,2]:
    x=pool[i]
    cid=str(uuid.uuid4())
    query=f"""set @c=uuid_to_bin('{cid}'),@old=uuid_to_bin('{x['counter']}');
    set @e=(select est_id from counter where id=@old);
    insert into counter(id,est_id,code,label) values(@c,@e,'C{i+1}','Demo');
    insert into staff_counter(est_id,staff_id,counter_id) select est_id,staff_id,@c from staff_counter where counter_id=@old;
    insert into counter_service(est_id,counter_id,service_id) select est_id,@c,service_id from counter_service where counter_id=@old;
    insert into staffed_interval(est_id,id,session_id,counter_id,starts_at,ends_at) select est_id,uuid_to_bin(uuid()),session_id,@c,starts_at,ends_at from staffed_interval where counter_id=@old;"""
    subprocess.run(['docker','exec','-i','qn532-mysql-1','sh','-ec','MYSQL_PWD=$(cat /run/secrets/mysql_db_password) exec mysql -u "$MYSQL_USER" queuenexus'],input=query,text=True,check=True)
    x['counter']=cid
    (w/'operators.json').write_text(json.dumps(pool))
for i in (0,1,2,3,6,9):
    x=pool[i]
    u=requests.Session()
    u.verify=str(w/'https_certificate')
    token=u.get(x['url']+'catalog/services').headers['X-CSRF-TOKEN']
    r=u.post(x['url']+'customer/context',json={},headers={'X-CSRF-TOKEN':token})
    assert r.status_code==200
    x['customerToken']=token
    x['customer']='; '.join(c.name+'='+c.value for c in u.cookies if c.value)
(w/'actors.json').write_text(json.dumps(pool))
