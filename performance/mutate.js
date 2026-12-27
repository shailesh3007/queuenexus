import http from 'k6/http';
import {sleep} from 'k6';
import {Counter,Trend} from 'k6/metrics';
const actors=JSON.parse(open(__ENV.FILE));
const unexpected=new Counter('unexpected');
const rejected=new Counter('business_rejected');
const success=new Counter('effects');
const replay=new Counter('replays');
const latency=new Trend('end_to_end',true);
export const options={scenarios:{flow:{executor:'per-vu-iterations',vus:3,iterations:1,maxDuration:'20s'}},summaryTrendStats:['med','p(95)','p(99)','max']};
function uuid(){
 return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g,c=>(c==='x'?Math.floor(Math.random()*16):8+Math.floor(Math.random()*4)).toString(16));
}
export default function(){
 const x=actors[__ENV.MODE==='single'?__VU-1:__VU*3];
 function send(path,body,status,customer=false,key=uuid(),again=false){
  const start=Date.now();
  const r=http.post(x.url+path,JSON.stringify(body),{headers:{Cookie:customer?x.customer:x.staff,'X-CSRF-TOKEN':customer?x.customerToken:x.csrf,'Content-Type':'application/json','Idempotency-Key':key},timeout:'5s',redirects:0,tags:{name:path.split('/').pop()}});
  latency.add(Date.now()-start);
  const reply=r.json();
  console.log(JSON.stringify([__VU,path.split('/').pop(),r.status,reply.code||reply.status||reply.outcome,reply.bookingId,reply.ticketId,reply.assignment,key]));
  if(r.status!==status){
   if([409,429,403].includes(r.status))rejected.add(1);else unexpected.add(1);
   throw Error('command rejected');
  }
  if(again)replay.add(1);else success.add(1);
  return reply;
 }
 const body={...x.body,inventoryId:x.inventory};
 const key=uuid();
 const b=send('bookings',body,201,true,key);
 if(send('bookings',body,201,true,key,true).bookingId!==b.bookingId)throw Error('replay changed');
 const path='staff/bookings/'+b.bookingId;
 send(path+'/verify-early',{...x.body,verifiedPresent:true},200);
 send(path+'/convert-early',{...x.body,verifiedPresent:true,consent:true},201);
 sleep(0.25);
 const a=send('staff/counters/'+x.counter+'/call-next',{},200).assignment;
 const target='staff/assignments/'+a.assignmentId;
 send(target+'/start',{expectedState:'CALLED'},200);
 const done=send(target+'/complete',{expectedState:'IN_SERVICE'},200);
 if(done.status!=='COMPLETED') throw Error('completion mismatch');
}
