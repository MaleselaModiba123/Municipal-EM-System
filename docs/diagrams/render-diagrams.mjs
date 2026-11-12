import fs from 'node:fs/promises';
import path from 'node:path';
import {createRequire} from 'node:module';
const require=createRequire('/Users/malesela/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/sharp/package.json');
const sharp=require('sharp');
const out=path.dirname(new URL(import.meta.url).pathname);
const C={ink:'#173750',muted:'#536e82',blue:'#3e92d0',light:'#eaf5ff',border:'#a7cce8',bg:'#f7faff',white:'#ffffff'};
const esc=s=>String(s).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;');
let a=[];
function start(w,h,title,sub){a=[`<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}" role="img" aria-labelledby="title desc"><title id="title">${esc(title)}</title><desc id="desc">${esc(sub)}</desc><defs><marker id="arrow" markerWidth="10" markerHeight="10" refX="9" refY="5" orient="auto"><path d="M0 1 L9 5 L0 9 Z" fill="${C.blue}"/></marker></defs><rect width="100%" height="100%" fill="${C.bg}"/>`];txt(60,59,[title],34,C.ink,'start',700);txt(60,92,[sub],18,C.muted);}
function rect(x,y,w,h,fill=C.white,stroke=C.border,dash=false,rx=12){a.push(`<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${rx}" fill="${fill}" stroke="${stroke}" stroke-width="1.7" ${dash?'stroke-dasharray="9 7"':''}/>`);}
function txt(x,y,lines,size=19,color=C.ink,anchor='start',weight=400){a.push(`<text x="${x}" y="${y}" font-family="Arial, Helvetica, sans-serif" font-size="${size}" font-weight="${weight}" fill="${color}" text-anchor="${anchor}">`);lines.forEach((s,i)=>a.push(`<tspan x="${x}" dy="${i===0?0:size*1.4}">${esc(s)}</tspan>`));a.push('</text>');}
function line(points,dash=false,arrow=true){a.push(`<polyline points="${points.map(p=>p.join(',')).join(' ')}" fill="none" stroke="${C.blue}" stroke-width="2" ${dash?'stroke-dasharray="7 5"':''} ${arrow?'marker-end="url(#arrow)"':''}/>`);}
function box(x,y,w,h,title,lines,fill=C.white){rect(x,y,w,h,fill);txt(x+w/2,y+30,[title],22,C.ink,'middle',700);txt(x+w/2,y+59,lines,18,C.muted,'middle');}
async function save(name){a.push('</svg>');const svg=a.join('');await fs.writeFile(path.join(out,name+'.svg'),svg);await sharp(Buffer.from(svg),{density:144}).png().toFile(path.join(out,name+'.png'));}
start(1600,1220,'Municipal electricity monitoring system architecture','Implemented React / Spring Boot / MySQL system, with the proposed IoT and AI extension shown separately');
rect(60,130,1480,162,'#eef6fd');txt(83,160,['BROWSER APPLICATION  ·  REACT'],16,C.muted,'start',700);
box(85,176,685,96,'Resident portal',['Consumption, alerts, account and meter-link requests']);
box(830,176,685,96,'Municipal portal  ·  ADMIN',['Overview, inventory, approvals, operations and audit']);
line([[428,292],[428,314],[800,314],[800,337]]);line([[1172,292],[1172,314],[800,314]],false,false);
box(470,340,660,86,'Vite development proxy / Nginx deployment host',['Forwards JSON API requests, session cookies and CSRF headers'],C.light);
rect(60,452,1060,500,C.white);txt(85,480,['SPRING BOOT  ·  :8080'],17,C.muted,'start',700);line([[800,427],[800,498]]);
box(90,500,1000,76,'Spring Security',['Server session authentication  ·  CSRF validation  ·  ADMIN / RESIDENT access'],C.light);
line([[590,577],[590,603]]);
box(90,605,1000,76,'Spring MVC REST controllers',['Auth  ·  /api/resident  ·  /api/municipal  ·  meters / readings / usage / alerts']);
line([[590,682],[590,708]]);
box(90,710,1000,100,'Transactional business services',['Accounts / BCrypt  ·  Meter requests / assignment  ·  Reading validation','Consumption intervals / high-use rules  ·  Municipal reporting / audit']);
line([[590,811],[590,837]]);
box(90,839,1000,76,'Spring Data JPA repositories',['Persistence access  ·  Row locks  ·  Optimistic versions']);
box(1185,500,355,112,'Flyway V1–V5',['Startup schema migrations','Hibernate schema validation'],C.light);
rect(1185,710,355,205,C.light);txt(1362,748,['MySQL  ·  :3306'],25,C.ink,'middle',700);txt(1362,784,['Users / zones / smart meters','Meter readings / usage records','Alerts / meter-link requests','Audit events','Foreign keys / uniqueness / CHECK'],18,C.muted,'middle');
line([[1092,877],[1140,877],[1140,812],[1183,812]]);line([[1362,613],[1362,708]]);
rect(60,997,1480,166,'#f5f7fb','#8ba0b1',true);txt(85,1027,['PROPOSED EXTENSION  ·  NOT IMPLEMENTED'],17,C.muted,'start',700);
txt(90,1065,['IoT / dataset replay','Timestamped telemetry adapter'],21,C.ink);txt(610,1065,['Connected distribution assets','Substations, feeders, cables, transformers'],21,C.ink);txt(1160,1065,['Evaluated AI / maintenance','Patterns, anomalies, asset health'],21,C.ink);
txt(85,1142,['Future adapters and services would extend the existing APIs and domain. No hardware connection or trained AI is active.'],17,C.muted);
txt(60,1195,['Current alerts use consumption thresholds or recorded staff inspections. Grid topology and predictive maintenance remain future work.'],17,C.muted);
await save('system-architecture');

start(1600,2510,'Resident onboarding, activation and usage sequence','Current implementation. Human actions take place through the portals or authorised ADMIN API tooling.');
const xs=[145,465,790,1115,1440],names=[['Resident','portal'],['Municipal portal','/ ADMIN tooling'],['Spring MVC API','+ Spring Security'],['Transactional','services'],['MySQL','database']];
for(let i=0;i<xs.length;i++){rect(xs[i]-130,125,260,78,C.light);txt(xs[i],157,names[i],20,C.ink,'middle',700);line([[xs[i],204],[xs[i],2390]],true,false);}
let y=235,n=0;
function note(t,color=C.light){rect(60,y,1480,48,color);txt(800,y+30,[t],17,C.muted,'middle');y+=88;}
function phase(t){rect(60,y,1480,44,'#dceeff');txt(82,y+29,[t],21,C.ink,'start',700);y+=78;}
function msg(from,to,lines,ret=false){n++;const x1=xs[from],x2=xs[to];txt((x1+x2)/2,y-18,lines,16,C.ink,'middle');line([[x1,y+lines.length*12-10],[x2,y+lines.length*12-10]],ret);txt(Math.min(x1,x2)+8,y+lines.length*12+8,[String(n)],12,C.muted);y+=lines.length>1?68:51;}
note('Precondition: a provisioned INACTIVE meter in the matching area; municipal staff already signed in as ADMIN.');
phase('1  Registration and pending request');
msg(0,2,['GET /auth/csrf']);msg(2,0,['CSRF token + session cookie'],true);
msg(0,2,['POST /users/register?meterNumber=... + CSRF']);msg(2,3,['registerWithMeter()']);
msg(3,4,['Lock meter; validate area,','INACTIVE status and availability']);
msg(3,4,['Save account (BCrypt), PENDING','request and audit; atomic commit']);
msg(3,2,['New RESIDENT account'],true);msg(2,0,['Establish / rotate authenticated session; pending request'],true);
note('The meter stays INACTIVE until staff approves the assignment.');
phase('2  Municipal review and meter activation');
msg(1,2,['GET /api/municipal/requests?status=PENDING']);
msg(2,3,['Query pending requests']);msg(3,4,['Read request / resident / meter']);
msg(4,3,['Pending queue'],true);msg(3,2,['Request views'],true);msg(2,1,['Review queue'],true);
msg(1,2,['POST /api/municipal/requests/{id}/approve','ADMIN session + CSRF + review reason']);
msg(2,3,['review() / assignToUser()']);
msg(3,4,['Lock request + meter; recheck','pending state, area and ownership']);
msg(3,4,['Owner + ACTIVE meter + APPROVED','request + audit; atomic commit']);
msg(3,2,['Approved request'],true);msg(2,1,['Assignment approved'],true);
note('Rejection leaves the meter INACTIVE. FAULTY / RETIRED meters remain blocked.');
phase('3  Reading ingestion and resident monitoring');
msg(1,2,['POST /admin/readings + CSRF (ADMIN)']);msg(2,3,['ReadingService.record()']);
msg(3,4,['Lock ACTIVE meter;','read previous counter and owner']);
msg(4,3,['Previous reading + assignment version'],true);
note('First reading: baseline only. Later readings in the same assignment: interval consumption.');
msg(3,4,['Save reading + counter + usage,','optional HIGH_USAGE alert + audit']);
msg(3,2,['Atomic commit; updated meter'],true);msg(2,1,['Reading accepted'],true);
msg(0,2,['GET /api/resident/dashboard']);msg(2,3,['Fetch session resident history']);
msg(3,4,['Read meter, usage, readings,','requests and alerts for resident']);
msg(4,3,['Scoped records'],true);msg(3,2,['Dashboard data'],true);msg(2,0,['Display consumption and alerts'],true);
note('Invalid or conflicting writes roll back. One reading per meter per day. No live IoT or trained AI yet.');
console.log('Sequence content bottom:',y);
// Fit the canvas to the actual sequence length while preserving its readable scale.
a[0]=a[0].replace('height="2510" viewBox="0 0 1600 2510"',`height="${y+25}" viewBox="0 0 1600 ${y+25}"`);
// Lifelines must extend to the end of the complete sequence.
a=a.map(s=>s.includes('145,204 145,2390')?s.replace('145,2390',`145,${y-70}`):s);
for(const x of xs.slice(1))a=a.map(s=>s.replace(`${x},204 ${x},2390`,`${x},204 ${x},${y-70}`));
await save('resident-meter-sequence');
