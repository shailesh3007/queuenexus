import http from 'k6/http';
import exec from 'k6/execution';
import {check} from 'k6';
const users=JSON.parse(open(__ENV.FILE));
const rate=Number(__ENV.RATE);
export const options={scenarios:{read:{executor:'constant-arrival-rate',rate,timeUnit:'1s',duration:__ENV.DURATION+'s',preAllocatedVUs:40,maxVUs:80,gracefulStop:'8s'}},summaryTrendStats:['med','p(95)','p(99)','max'],thresholds:{http_req_duration:['p(95)<=500','p(99)<=2000'],http_req_failed:['rate<0.01'],checks:['rate==1'],dropped_iterations:['count==0']}};
export default function(){
 const n=exec.scenario.iterationInTest;
 const staff=n%2===1;
 const x=users[Math.floor(n/2)%users.length];
 const r=http.get(x.url+(staff?'staff/dashboard?counter='+x.counter:'bookings/'+x.booking),{headers:{Cookie:staff?x.staff:x.customer},tags:{name:staff?'dashboard':'tracker'},redirects:0,timeout:'5s'});
 check(r,{scoped:res=>res.status===200 && (staff?res.json('counters.0.id')===x.counter:res.json('id')===x.booking)});
}
