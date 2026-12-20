const fs=require('fs'),pw=require(process.env.PLAYWRIGHT_DIR||'playwright-core')
const dest='src/main/resources/icons/'
const langs=['java','python','javascript','cplusplus','csharp']
const gradient=(id,stops,attr='x1="0" y1="0" x2="1" y2="1"')=>`<linearGradient id="${id}" ${attr}>${stops.map((s,i)=>`<stop offset="${i/(stops.length-1)}" stop-color="${s}"/>`).join('')}</linearGradient>`
const svg=(w,h,body)=>`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}">${body}</svg>`

function swift(index){
 const color=[['#597cff','#294edb','#172677'],['#ac67ed','#6a42d2','#351079'],['#19a9bf','#006683','#022b4b']][index]
 return svg(128,128,`<defs>${gradient('sky'+index,color)}</defs>
 <rect width="128" height="128" rx="31" fill="url(#sky${index})"/>
 <path fill="#8bcaff" d="M53 61L74 27L94 17L79 56Z"/>
 <path fill="#d4e9ff" d="M15 105L48 68L72 68Z"/>
 <path fill="#fff" d="M13 26L53 39L77 57L92 47L116 49L97 56L76 80L27 98L52 75Z"/>
 <path fill="#80bfff" d="M52 75L77 57L66 74L27 98Z"/>
 <path fill="#e4f3ff" d="M13 26L77 57L52 75Z"/>`)
}
const brands=[swift(0),swift(1),swift(2)]
// A deterministic landscape drawn at high resolution for the two JavaFX layouts.
function landscape(wide){
 const canvas=document.createElement('canvas'),w=wide?1200:900,h=wide?500:1080,s=1.6
 canvas.width=w*s;canvas.height=h*s
 const c=canvas.getContext('2d');c.scale(s,s)
 let seed=741
 const rnd=()=>((seed=Math.imul(seed,1664525)+1013904223>>>0)/4294967296)
 const sky=c.createLinearGradient(0,0,0,h*.66)
 for(const [at,color] of [[0,'#0b1644'],[.34,'#2448a0'],[.57,'#607eed'],[.79,'#b3adff'],[.93,'#ffd3b2'],[1,'#ffd7af']])sky.addColorStop(at,color)
 c.fillStyle=sky;c.fillRect(0,0,w,h)
 const sx=w*(wide?.68:.64),sy=h*(wide?.43:.523),sr=wide?55:74
 const haze=c.createRadialGradient(sx,sy,0,sx,sy,sr*3.6)
 haze.addColorStop(0,'#ffbe76');haze.addColorStop(.36,'#ffb5a699');haze.addColorStop(1,'#ff9f8700')
 c.fillStyle=haze;c.fillRect(0,0,w,h)
 c.fillStyle='#fff1cf';c.beginPath();c.arc(sx,sy,sr,0,Math.PI*2);c.fill()
 for(let i=0;i<44;i++){
   let x=rnd()*w,y=h*(.39+rnd()*.22),l=20+rnd()*200
   c.fillStyle='rgba(255,228,204,'+rnd()*.27+')';c.beginPath();c.ellipse(x,y,l,1+rnd()*2,-.025,0,Math.PI*2);c.fill()
 }
 function bird(x,y,r,angle){
  c.save();c.translate(x,y);c.rotate(angle);c.scale(r,r);c.fillStyle='#111e4f'
  c.beginPath();c.moveTo(-1,-.32);c.quadraticCurveTo(-.48,-.34,0,0);c.quadraticCurveTo(.45,-.43,1,-.34);c.quadraticCurveTo(.4,-.24,0,.18);c.quadraticCurveTo(-.6,-.28,-1,-.32);c.fill();c.restore()
 }
 for(let [x,y,r,a] of [[.36,.45,14,-.21],[.47,.41,10,.15],[.41,.39,19,.12],[.29,.42,8,-.13],[.52,.46,7,-.2]])bird(w*x,h*(y-(wide?.13:0)),r,a)
 function tree(x,y,size){
  c.beginPath();c.moveTo(x,y-size)
  for(let i=1;i<=19;i++)c.lineTo(x-size*(i%2?.006:.009)*i,y-size+i*size/19)
  for(let i=19;i>=1;i--)c.lineTo(x+size*(i%2?.006:.009)*i,y-size+i*size/19)
  c.fill()
 }
 const levels=[
 ['#887ec9','#ffbbba',[.54,.48,.58,.53,.57,.51,.57,.52,.45,.53,.48]],
 ['#5968c5','#c8adff',[.44,.52,.47,.58,.50,.61,.64,.6,.55,.46,.51]],
 ['#264bad','#848ef4',[.46,.53,.58,.64,.61,.67,.7,.63,.65,.58,.52]],
 ['#21368e','#6b79e8',[.54,.59,.62,.69,.74,.71,.66,.64,.57,.6,.48]],
 ['#13296e','#4261bf',[.57,.62,.69,.73,.79,.8,.77,.74,.67,.61,.6]],
 ['#10204d','#30418a',[.7,.76,.78,.86,.84,.78,.75,.69,.67,.61,.56]],
 ['#071231','#101b45',[.69,.72,.8,.83,.87,.91,.88,.83,.81,.74,.69]]]
 for(let j=0;j<levels.length;j++){
  const [top,base,p]=levels[j],grad=c.createLinearGradient(0,h*(.48+j*.04),0,h*(.68+j*.055))
  grad.addColorStop(0,top);grad.addColorStop(1,base);c.fillStyle=grad
  function split(a,b,amplitude,depth){
   if(!depth)return [a]
   const mid=(a+b)/2+(rnd()-.5)*amplitude
   return [...split(a,mid,amplitude*.57,depth-1),...split(mid,b,amplitude*.57,depth-1)]
  }
  const points=p.slice(1).flatMap((v,i)=>split(p[i],v,.066,7))
  c.beginPath();c.moveTo(0,h)
  for(let i=0;i<points.length;i++)c.lineTo(i*w/(points.length-1),points[i]*h)
  c.lineTo(w,h);c.fill()
  if(j>=3)for(let i=0;i<points.length;i+=2){
   let x=i*w/points.length,y=points[i]*h
   tree(x,y+2,(.12+rnd())*h*(j===6?.063:.003*j)*(1.15-.65*Math.sin(x/w*3.14)))
  }
 }
 const pixels=c.getImageData(0,0,canvas.width,canvas.height)
 for(let i=0;i<pixels.data.length;i+=4){
   const grain=(rnd()+rnd()-1)*13
   for(let j=0;j<3;j++)pixels.data[i+j]+=grain
 }
 c.putImageData(pixels,0,0)
 if(wide){
  c.globalCompositeOperation='destination-in'
  const fade=c.createLinearGradient(0,0,w,0)
  fade.addColorStop(0,'#0000');fade.addColorStop(.19,'#0000');fade.addColorStop(.68,'#000')
  c.fillStyle=fade;c.fillRect(0,0,w,h)
 }
 return canvas.toDataURL().split(',')[1]
}
;(async()=>{
const b=await pw.chromium.launch({channel:'msedge'}),p=await b.newPage()
async function render(name,source,w,h=w){
 const png=await p.evaluate(async({source,w,h})=>{
 const img=new Image();img.src='data:image/svg+xml;charset=utf-8,'+encodeURIComponent(source)
 await img.decode()
 let canvas=document.createElement('canvas');canvas.width=w;canvas.height=h
 canvas.getContext('2d').drawImage(img,0,0,w,h)
 return canvas.toDataURL().split(',')[1]
 },{source,w,h})
 const bytes=Buffer.from(png,'base64');if(name!=='choices')fs.writeFileSync(dest+name+'.png',bytes);return bytes
}
try{
 for(let i=0;i<3;i++)await render('concept-'+i,brands[i],256)
 const sheet=svg(1130,475, `<rect width="1130" height="475" fill="#08090b"/>`+brands.map((source,i)=>{
 const icon=(x,y,w)=>swift(i).replace('<svg ',`<svg x="${x}" y="${y}" width="${w}" height="${w}" `)
 return `<g transform="translate(${28+365*i} 24)"><rect width="344" height="424" rx="18" fill="#141519" stroke="#2a2d35"/><text x="24" y="38" font-size="15" font-family="Segoe UI" letter-spacing="1.5" fill="#c2c6d2">0${i+1}　 /　 ${['BLUE','IRIS','TEAL'][i]}</text>${icon(91,76,162)}${icon(77,273,39)}<text x="129" y="303" font-size="27" font-weight="bold" font-family="Segoe UI" fill="white">AstraCode</text><rect x="0" y="351" width="344" height="73" rx="17" fill="#eef0f7"/>${icon(112,371,34)}${icon(165,376,24)}${icon(210,380,16)}</g>`}).join(''))
 fs.writeFileSync('docs/marks.png',await render('choices',sheet,1130,475))
 for(let n of langs)await render(n,fs.readFileSync('tools/devicon/'+n+'.svg','utf8'),160)
 for(let size of [16,24,32,48,64,128,256,512])await render('brand-'+size,swift(0),size)
 for(const wide of [true,false]){
   const image=await p.evaluate(landscape,wide)
   fs.writeFileSync(dest+(wide?'range':'dawn')+'.png',Buffer.from(image,'base64'))
 }
}finally{await b.close()}
})()
