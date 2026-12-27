import datetime
import subprocess
import argparse
import json
import re
import secrets
import uuid
from pathlib import Path

import requests


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--commands',action='store_true')
    ap.add_argument("--runtime", type=Path, required=True)
    args = ap.parse_args()
    root = args.runtime
    assert root.resolve() == Path('.local-secrets/qn532').resolve()
    assert not (root/('actors.json' if args.commands else 'sessions.json')).exists()
    base = "https://localhost:18532"
    checks = []

    def session():
        s = requests.Session()
        s.verify = str(root / "https_certificate")
        return s

    def check(name, response, status, predicate=None):
        ok = response.status_code == status and (predicate is None or predicate(response))
        checks.append({"name": name, "actual": response.status_code, "expected": status, "pass": bool(ok)})
        assert ok,(name,response.status_code)
        return response

    def token(html, marker):
        m = re.search(r'name="' + marker + r'" (?:content|value)="([^"]+)"', html)
        if not m:
            raise RuntimeError("Missing CSRF marker: " + marker)
        return m.group(1)

    def login(s, prefix, user, password, realm):
        page = check(realm + " login page", s.get(prefix + "/" + realm + "/login"), 200)
        t = token(page.text, "_csrf")
        return check(realm + " login", s.post(prefix + "/" + realm + "/login",
            data={"username": user, "password": password, "_csrf": t}, allow_redirects=False), 302)

    def post(s, prefix, path, t, body, name, expected=200):
        return check(name, s.post(prefix + path, json=body,
            headers={"X-CSRF-TOKEN": t, "Idempotency-Key": str(uuid.uuid4())}), expected)

    pool=[]
    platform = session()
    login(platform, base, "qn_admin", (root / "platform_bootstrap_password").read_text(), "platform")
    ptoken = token(check("platform home", platform.get(base + "/platform"), 200).text, "platform-csrf")
    for n in range(4):
        suffix = uuid.uuid4().hex[:10]
        slug = "bench-" + suffix
        code = "BEN" + suffix.upper()
        tenant_base = base + "/t/" + slug
        made = post(platform, base, "/platform/api/v1/clients", ptoken,
            {"code": code, "name": "Synthetic benchmark " + suffix, "slug": slug,
             "zone": "UTC", "policy": "FIFO"}, "create DRAFT tenant", 201)
        if made.status_code != 201:
            raise RuntimeError("Tenant setup failed")
        tid = made.json()["id"]
        check("DRAFT catalog denied", session().get(tenant_base + "/api/v1/catalog/services"), 404)
        perms = ["BUSINESS_PROFILE_MANAGE", "STAFF_ACCOUNTS_MANAGE", "OPERATIONAL_REPORTS_VIEW", "TENANT_AUDIT_VIEW"]
        post(platform, base, f"/platform/api/v1/clients/{tid}/ceiling", ptoken,
             {"permissions": perms}, "bounded ceiling")
        temporary = secrets.token_urlsafe(24)
        created = post(platform, base, f"/platform/api/v1/clients/{tid}/admin", ptoken,
            {"username": "benchadmin", "password": temporary, "permissions": perms}, "initial admin", 201)
        admin = session()
        first = login(admin, tenant_base, "benchadmin", temporary, "staff")
        checks.append({"name": "first login requires password change", "actual": first.headers.get("Location", ""),
                       "expected": "account/password", "pass": "password" in first.headers.get("Location", "")})
        change_page = check("password page", admin.get(tenant_base + "/staff/password"), 200)
        stoken = token(change_page.text, "qn-csrf")
        changed_password = secrets.token_urlsafe(26)
        post(admin, tenant_base, "/api/v1/staff/account/password", stoken,
            {"currentPassword": temporary, "newPassword": changed_password,
             "confirmPassword": changed_password}, "initial password change")
        login(admin, tenant_base, "benchadmin", changed_password, "staff")
        stoken = token(check("admin home", admin.get(tenant_base + "/staff"), 200).text, "qn-csrf")
        post(platform, base, f"/platform/api/v1/clients/{tid}/entitlement", ptoken,
             {"state": "ACTIVE"}, "active entitlement")
        post(platform, base, f"/platform/api/v1/clients/{tid}/lifecycle", ptoken,
             {"state": "ACTIVE"}, "active lifecycle")
        sid,cid,iid=[str(uuid.uuid4()) for _ in range(3)]
        date=str(datetime.datetime.now(datetime.timezone.utc).date())
        sql=f"""set time_zone='+00:00';
        set @e=uuid_to_bin('{tid}'),@s=uuid_to_bin('{sid}'),@c=uuid_to_bin('{cid}'),@v=uuid_to_bin(uuid()),@g=uuid_to_bin(uuid()),@i=uuid_to_bin('{iid}'),@o=utc_timestamp()-interval 1 hour,@z=utc_timestamp()+interval 3 hour;
        set @a=(select id from staff_account where est_id=@e);
        insert ignore into staff_role(est_id,staff_id,role) values(@e,@a,'RECEPTIONIST'),(@e,@a,'COUNTER_OPERATOR');
        insert into service(id,est_id,code,label,duration_minutes) values (@v,@e,'QUEUE','Demo',5);
        insert into counter(id,est_id,code,label) values (@c,@e,'C1','Demo');
        insert into staff_counter(est_id,staff_id,counter_id) values(@e,@a,@c);
        insert into counter_service(est_id,counter_id,service_id) values(@e,@c,@v);
        insert into operating_session(id,est_id,business_date,zone,open_at,scheduled_end_at,grace_support_until) values(@s,@e,utc_date(),'UTC',@o,@z,@z);
        insert into staffed_interval(est_id,id,session_id,counter_id,starts_at,ends_at) values(@e,uuid_to_bin(uuid()),@s,@c,@o,@z);
        insert into session_service(est_id,id,session_id,service_id,mode,duration_minutes,arrival_window_minutes) values(@e,@g,@s,@v,'TIME_WINDOW_BASED',5,30);
        insert into booking_inventory(est_id,id,session_service_id,slot_start,slot_end,booking_cutoff,claim_deadline,unit_cap) values(@e,@i,@g,now()+interval 15 minute,now()+interval 45 minute,now()+interval 14 minute,now()+interval 55 minute,48);"""
        execsql=lambda sql:subprocess.run(['docker','exec','-i','qn532-mysql-1','sh','-ec','MYSQL_PWD=$(cat /run/secrets/mysql_db_password) exec mysql -u "$MYSQL_USER" queuenexus'],input=sql,text=True,check=True)

        execsql(sql.replace("15 minute","45 minute").replace("interval 45 minute,now()+interval 45 minute","interval 45 minute,now()+interval 75 minute").replace("14 minute","44 minute").replace("55 minute","85 minute") if args.commands else sql)
        if args.commands:
            for k in ([1,2] if n==0 else []):
                counter=str(uuid.uuid4())
                execsql(f"""set @c=uuid_to_bin('{counter}'),@old=uuid_to_bin('{cid}'),@e=uuid_to_bin('{tid}');
                insert into counter(id,est_id,code,label) values(@c,@e,'C{k+1}','Demo');
                insert into staff_counter(est_id,staff_id,counter_id) select est_id,staff_id,@c from staff_counter where counter_id=@old;
                insert into counter_service(est_id,counter_id,service_id) select est_id,@c,service_id from counter_service where counter_id=@old;
                insert into staffed_interval(est_id,id,session_id,counter_id,starts_at,ends_at) select est_id,uuid_to_bin(uuid()),session_id,@c,starts_at,ends_at from staffed_interval where counter_id=@old;""")
                pool.append(counter)
        extra=pool[-2:] if n==0 and args.commands else []
        if extra: del pool[-2:]
        for k in range(3):
            a=session()
            login(a,tenant_base,'benchadmin',changed_password,'staff')
            t=token(a.get(tenant_base+'/staff').text,'qn-csrf')
            u=session()
            csrf=u.get(tenant_base+'/api/v1/catalog/services').headers['X-CSRF-TOKEN']
            ctx=post(u,tenant_base,'/api/v1/customer/context',csrf,{},'context')
            body=dict(sessionId=sid,businessDate=date,serviceCode='QUEUE')
            res=None if args.commands else post(u,tenant_base,'/api/v1/bookings',csrf,dict(**body,inventoryId=iid),'booking',201).json()
            def cookie(s):
                return '; '.join(c.name+'='+c.value for c in s.cookies if c.value)
            pool.append(dict(url=tenant_base+'/api/v1/',counter=extra[k-1] if k and extra else cid,body=body,inventory=iid,staff=cookie(a),csrf=t,customer=cookie(u),customerToken=csrf,booking=res and res['bookingId']))
        (root/('actors.json' if args.commands else 'sessions.json')).write_text(json.dumps(pool))
        print(n,'ready',flush=True)
main()
