"""Render measured aggregate data. Dependencies: ReportLab, Python 3."""
import csv
from pathlib import Path
from reportlab.lib.colors import HexColor
from reportlab.lib.utils import simpleSplit
from reportlab.pdfgen.canvas import Canvas

folder=Path('evidence/04-test/performance')
with (folder/'measurements.csv').open() as f:
    rows={row['stage']:row for row in csv.DictReader(f)}
pdf=Canvas(str(folder/'QueueNexus-load.pdf'),pagesize=(595,842))
pdf.setTitle('QueueNexus | CI32 capacity rehearsal')
ink='#132C46'
green='#006C67'
amber='#AD4619'
pale='#E4F2EF'
def rect(x,y,w,h,color):
    pdf.setFillColor(HexColor(color))
    pdf.rect(x,y,w,h,fill=1,stroke=0)

def label(x,y,s,size=11,color=ink,bold=False):
    face='Helvetica-Bold' if bold else 'Helvetica'
    assert pdf.stringWidth(s,face,size)+x<574,s
    pdf.setFillColor(HexColor(color))
    pdf.setFont(face,size)
    pdf.drawString(x,y,s)

def paragraph(y,s):
    for line in simpleSplit(s,'Helvetica',11.5,502):
        label(43,y,line,11.5)
        y-=16
    return y

def page(n,title):
    rect(0,783,595,59,ink)
    label(42,807,'QUEUENEXUS    /    PERFORMANCE SUPPLEMENT     +     SYNTHETIC DATA',10,'#ffffff',True)
    label(510,807,n,10,'#ffffff')
    label(41,741,title,24,ink,True)

def footer():
    label(42,31,'PRIVATE REHEARSAL    /    CI 32    /    LINUX AMD64',9,green,True)
    label(426,31,'Open release manifest',10,green,True)
    pdf.linkURL('https://github.com/shailesh3007/queuenexus/blob/4bde6fd576c93343ddbea0a2bfd9de4149debe33/evidence/07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json',(424,28,550,44))
    pdf.showPage()

def table(top,ns,labels):
    for j,(n,l) in enumerate(zip(['']+ns,['Stage']+labels)):
        y=top-j*24
        rect(41,y-6,512,24,ink if j==0 else pale if j%2 else '#ffffff')
        v=[l,'Req/s','OK / sent','p50','p95','p99','Rejected'] if not n else [l,'%.2f'%float(rows[n]['rps']),rows[n]['successful']+' / '+rows[n]['requests'],*[str(round(float(rows[n][k+'_ms']),1)) for k in ('p50','p95','p99')],rows[n]['failed']]
        for x,value in zip([49,146,210,303,362,420,490],v):
            label(x,y,value,10,ink if j else '#ffffff',True)
    return y

page('01 / 02','Four tenants served 10 reads per second')
paragraph(708,'At the 10/s target all 601 requests returned the expected booking or counter. At 25/s, 208 requests were rate limited. We stopped escalation and measured recovery.')
names=['warm','base','normal','immediate','recovery']
labels=['Warm','Baseline','25/s test','Immediate','Later repeat']
label(42,650,'Successful reads per second',15,green,True)
for i,n in enumerate(names):
    r=rows[n]
    y=615-i*33
    rate=float(r['rps'])
    good=rate*int(r['successful'])/int(r['requests'])
    label(42,y,labels[i])
    rect(145,y-3,rate*13,16,amber)
    rect(145,y-3,good*13,16,green)
    label(482,y,f'{good:.2f}',11,green,True)
label(42,448,'Teal = scoped success     /     Rust = rejected     /     Response time in milliseconds below',10)
table(414,names,labels)
paragraph(256,'The four businesses shared a loopback source, with 12 customer contexts and 12 staff sessions. One request per iteration alternated equally between booking status and staff dashboard. Authentication was outside the timed stages. Warm-up ran 30 seconds, other stages ran 60 seconds. No dropped arrivals.')
paragraph(167,'The 25/s stage failed the under-1% error goal despite fast HTTP responses. Customer tracking allows 30 checks per context per minute. Rejections continued into immediate recovery. A later 600-request repeat passed. Example demand at 10/s is 24 active sessions polling every 2.4 seconds.')
label(43,75,'Highest passing tested read target for this mix. Longer sustained traffic remains unmeasured.',10,green,True)
footer()
page('02 / 02','How tenant contention changed dispatch')
paragraph(706,'Three concurrent operators processed one visit each. In the first burst all three shared a business. In the second they worked in three independent businesses. Both completed three visits, with 18 new actions and three verified replays each.')
table(620,['single','multi'],['One tenant','Three tenants'])
label(42,534,'InnoDB row-lock waiting time   /   cumulative milliseconds',15,green,True)
for y,n,title in [(498,'single','Shared'),(469,'multi','Independent')]:
    r=rows[n]
    label(42,y,title)
    rect(129,y-3,int(r['wait_ms_delta'])*.79,15,green)
    label(435,y,r['wait_ms_delta']+' ms / '+r['lock_wait_delta']+' waits',10,ink,True)
paragraph(428,'Assisted intake used synthetic customer sessions for booking and replay, followed by verified early arrival, consented conversion, Call Next, start and completion. HTTP times above are milliseconds. The two short bursts suggest greater contention within one business. Their rates cannot establish sustained throughput.')
label(42,337,'Correctness and scope',15,green,True)
paragraph(312,'Database checks found six distinct completed tickets and no invalid lifecycle, overlapping assignment, inventory or audit mismatch. Twelve foreign-context checks were denied. FIFO produced zero bypass events. Six pilot conflicts were recorded separately before matching the fixtures.')
label(42,225,'Local conditions',15,green,True)
paragraph(200,'Docker Desktop provided eight logical CPUs and 3.67 GiB. The three services shared caps totaling two CPUs and 2,976 MiB. Grafana k6 ran on the host. Trusted HTTPS stayed on loopback. Subsecond write samples and a small queue make this a local demonstration only. Cloud behavior remains untested.')
label(42,91,'Acceptance targets   /   p95 reads 500 ms, commands 1,000 ms, p99 2,000 ms, zero drops.',10,green,True)
footer()
pdf.save()
