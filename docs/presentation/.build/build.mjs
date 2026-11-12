import fs from 'node:fs/promises';
import path from 'node:path';
import {FileBlob,PresentationFile} from '@oai/artifact-tool';
const dir='/Users/malesela/Capstone/Municipal-EM-System/docs/presentation';
const p=await PresentationFile.importPptx(await FileBlob.load('/Users/malesela/Capstone/Capstone presenation.pptx'));
const original=[...p.slides.items];
function text(slide,id,value){const shape=slide.shapes.items.find(s=>s.id===String(id));if(!shape)throw Error('Missing shape '+id);shape.text.replace(String(shape.text),value);return shape;}
function replace(slide,old,value){const s=slide.shapes.items.find(s=>String(s.text)===old);if(!s)throw Error('Missing text '+old);s.text.replace(old,value);return s;}
function addText(slide,name,value,frame,size=20,color='#1B1D20',font='Arial',bold=false){const s=slide.shapes.add({name,geometry:'textbox',position:frame,fill:'none',line:{fill:'none',width:0}});s.text=value;s.text.style={fontFamily:font,fontSize:size,color,bold};s.text.insets=0;return s;}
text(original[0],5,'Presented by Malesela Modiba (222140275)\nSupervisor: Prof Tiko Iyamu');
// Preserve the original problem layout and the study-specific nature of its statistic.
text(original[1],6,'average daily revenue loss reported for SMEs in Collins Chabane during loadshedding (Mabunda et al., 2023)');
// The existing output slide becomes evidence of the working prototype.
text(original[6],3,'CURRENT PROTOTYPE');
text(original[6],4,'Separate resident and municipal portals backed by MySQL');
for(const [name,file,x] of [['Resident portal','resident-preview.png',100],['Municipal portal','blue-municipal-desktop.png',660]]){
 const filePath=file==='resident-preview.png'?path.join(dir,'.build',file):path.join('/Users/malesela/Capstone/Municipal-EM-System/docs/screenshots',file);
 const b=await fs.readFile(filePath);
 original[6].images.add({blob:b.buffer.slice(b.byteOffset,b.byteOffset+b.byteLength),contentType:'image/png',alt:`Implemented ${name.toLowerCase()} using demonstration data`,fit:'contain',position:{left:x,top:280,width:520,height:366}});
 addText(original[6],name,name,{left:x,top:650,width:520,height:28},20);
}
const limits=original[5].duplicate();limits.moveTo(7);
text(limits,3,'CURRENT SCOPE AND LIMITATIONS');
text(limits,5,'IMPLEMENTED');text(limits,6,'Meter monitoring');
replace(limits,'Semi-structured interviews with municipal employees, from IT specialists to executives\nDocument analysis using purposive sampling','Separate resident and municipal portals\nStored consumption, alerts and assignment approval');
text(limits,8,'React, Spring Boot and MySQL');
text(limits,10,'STILL REQUIRED');text(limits,11,'IoT and evaluated AI');
replace(limits,'Questionnaires and structured observations\nHouseholds (high- and low-income) and municipal employees','Timestamped telemetry and data integration\nTrained models with measured performance');
text(limits,13,'No hardware connection or trained AI yet');
text(limits,14,'Proposal scope: a functional prototype. Full grid monitoring and equipment maintenance are future extensions.');
const future=original[4].duplicate();future.moveTo(8);
text(future,3,'FUTURE IMPLEMENTATION');
for(const [label,heading,body,ids] of [
 ['01  GRID MODEL','Connected assets','Substations, feeders, cables and transformers with downstream impact tracing',[5,6,7]],
 ['02  TELEMETRY','Simulated IoT first','Timestamped readings, data quality checks and later authorised sensor integration',[9,10,11]],
 ['03  AI EVALUATION','Patterns and asset health','Anomaly and demand models first. Equipment risk requires condition and failure history',[13,14,15]],
 ['04  MAINTENANCE','Actionable work orders','Inspection priorities, technician findings and repair history. Wider scope needs approval',[17,18,19]]
]){text(future,ids[0],label);text(future,ids[1],heading);text(future,ids[2],body);}
const learning=original[4].duplicate();learning.moveTo(9);
text(learning,3,'LEARNINGS');
for(const [label,heading,body,ids] of [
 ['WORKFLOWS','Different users, different needs','Residents track household use. Staff need approvals, inventory and operational oversight',[5,6,7]],
 ['DATA QUALITY','Measurement meaning matters','Keep cumulative counters, interval usage and missing readings distinct',[9,10,11]],
 ['RELIABILITY','Rules belong in the backend','Database constraints protect assignment and status across every access path',[13,14,15]],
 ['AI READINESS','Evidence before prediction','Threshold alerts are rules. Useful models need representative data and evaluation',[17,18,19]]
]){text(learning,ids[0],label);text(learning,ids[1],heading);text(learning,ids[2],body);}
const close=original[6].duplicate();close.moveTo(10);
for(const image of [...close.images.items])image.delete();
for(const s of [...close.shapes.items])if(['Resident portal','Municipal portal'].includes(s.name))s.delete();
text(close,3,'CONTRIBUTION AND NEXT STEP');
text(close,4,'A working foundation for municipal electricity monitoring');
addText(close,'next-step','Next: telemetry integration and evaluated AI',{left:100,top:320,width:1080,height:60},32);
addText(close,'future-vision','Longer-term vision: grid visibility and predictive maintenance',{left:100,top:400,width:1080,height:70},28);
addText(close,'thanks','Thank you',{left:100,top:565,width:1080,height:65},40,'#0070C0','Impact');
const content=JSON.parse(await fs.readFile(path.join(dir,'.build/content.json'),'utf8'));
let start=0;
function stamp(t){return `${Math.floor(t/60)}:${String(t%60).padStart(2,'0')}`;}
let guide='# Seven-minute presentation script\n\nTarget delivery: 7:00, including short pauses and slide transitions. Rehearse with a timer and use the end-time cues. Research methods are proposed unless independently completed. Demonstration data does not constitute fieldwork.\n\n';
for(let i=0;i<p.slides.items.length;i++){
 const c=content[i],end=start+c.seconds;
 const timing=`${stamp(start)}–${stamp(end)} (${c.seconds} seconds)`;
 p.slides.items[i].speakerNotes.text=`${timing}\n\n${c.script}\n\nSources and status (not spoken): ${c.source}`;
 p.slides.items[i].speakerNotes.setVisible(true);
 guide+=`## ${i+1}. ${c.title} — ${timing}\n\n${c.script}\n\n`;
 start=end;
}
console.log('Slides',p.slides.items.length,'Seconds',start,'Spoken words',content.reduce((n,c)=>n+c.script.split(/\s+/).length,0));
await fs.writeFile(path.join(dir,'output/Seven-minute speaker script.md'),guide);
await fs.writeFile(path.join(dir,'.build/edited-inspection.ndjson'),(await p.inspect({kind:'slide,textbox,notes',maxChars:100000})).ndjson);
await (await PresentationFile.exportPptx(p)).save(path.join(dir,'.build/candidate.pptx'));
await fs.mkdir(path.join(dir,'.build/final-previews'),{recursive:true});
for(const [i,slide] of p.slides.items.entries())await fs.writeFile(path.join(dir,`.build/final-previews/slide-${i+1}.png`),new Uint8Array(await (await p.export({slide,format:'png',scale:1})).arrayBuffer()));
