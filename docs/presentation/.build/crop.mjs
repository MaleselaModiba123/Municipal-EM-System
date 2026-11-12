import sharp from 'sharp';
const f='/Users/malesela/Capstone/Municipal-EM-System/docs/screenshots/blue-resident-desktop.png';
const m=await sharp(f).metadata();console.log(m.width,m.height);
await sharp(f).extract({left:0,top:0,width:m.width,height:Math.min(900,m.height)}).png().toFile('/Users/malesela/Capstone/Municipal-EM-System/docs/presentation/.build/resident-preview.png');
