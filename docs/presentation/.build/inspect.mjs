import fs from 'node:fs/promises';
import {FileBlob,PresentationFile} from '@oai/artifact-tool';
const p=await PresentationFile.importPptx(await FileBlob.load('/Users/malesela/Capstone/Capstone presenation.pptx'));
console.log((await p.inspect({kind:'slide,textbox,shape,layout',maxChars:28000})).ndjson);
console.log('SLIDE METHODS', Object.getOwnPropertyNames(Object.getPrototypeOf(p.slides.items[0])));
console.log('SHAPE',p.slides.items[2].shapes.items.map(s=>({id:s.id,name:s.name,text:String(s.text),pos:s.position,style:s.text.style})));
