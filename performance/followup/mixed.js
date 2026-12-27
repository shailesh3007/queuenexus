import http from 'k6/http';
import exec from 'k6/execution';
import {Counter,Trend} from 'k6/metrics';
import {check} from 'k6';

const clients = JSON.parse(open(__ENV.FILE));
const rate = Number(__ENV.RATE);
const seconds = Number(__ENV.DURATION);
const good = new Trend('good', true);
const reject = new Trend('rejected', true);
const other = new Trend('other', true);
const tracker = new Trend('tracker',true);
const dashboard = new Trend('dashboard',true);
const limited = new Counter('limited');
const bad = new Counter('bad');
const completed = new Counter('verified');
const num = new Counter('customer_reads');
if (clients.length!==18 || ![25,50,100,200].includes(rate) || ![30,300].includes(seconds)) throw Error('fixture or stage');
export const options = {
  scenarios:{read:{executor:'constant-arrival-rate',rate,timeUnit:'1s',duration:seconds+'s',
                   preAllocatedVUs:40,maxVUs:80,gracefulStop:'8s'}},
  summaryTrendStats:['med','p(95)','p(99)','max'],
  thresholds:{good:['p(95)<=500','p(99)<=2000'],checks:['rate==1'],http_req_failed:['rate<0.01'],dropped_iterations:['count==0']}
};
export default function(){
  const n=exec.scenario.iterationInTest;
  const stride=rate/5;
  const isCustomer=n%stride===0;
  const index=isCustomer?n/stride:n-1-Math.floor(n/stride);
  const x=clients[index%clients.length];
  const path=isCustomer?'bookings/'+x.booking:'staff/dashboard?counter='+x.counter;
  const r=http.get(x.url+path,{headers:{Cookie:isCustomer?x.customer:x.staff},
    tags:{name:isCustomer?'tracker':'dashboard'},redirects:0,timeout:'5s'});
  const ms=r.timings.duration;
  if(isCustomer)num.add(1);
  const ok=check(r,{scoped:res=>res.status===200 && (isCustomer?res.json('id')===x.booking:res.json('counters.0.id')===x.counter)});
  if(ok){
    good.add(ms);
    (isCustomer?tracker:dashboard).add(ms);
    completed.add(1);
  }else if(r.status===429){
    limited.add(1);
    reject.add(ms);
  }else{
    other.add(ms);
    bad.add(1);
  }
}
