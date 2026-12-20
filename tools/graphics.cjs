const fs=require('fs'),pw=require(process.env.PLAYWRIGHT_DIR||'playwright-core')
const dest='src/main/resources/icons/'
const langs=['java','python','javascript','cplusplus','csharp']
const gradient=(id,stops,attr='x1="0" y1="0" x2="1" y2="1"')=>`<linearGradient id="${id}" ${attr}>${stops.map((s,i)=>`<stop offset="${i/(stops.length-1)}" stop-color="${s}"/>`).join('')}</linearGradient>`
const svg=(w,h,body)=>`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}">${body}</svg>`
// Two joined facets form each petal. At taskbar size use fewer, wider petals.
function aster(index,size=256){
 const compact=size<=24
 const count=compact?7:9
 const palette=[
   [['#182958','#0b1230','#191337'],['#c4faff','#73bcff','#8d71ff'],'#ffffff'],
   [['#ffffff','#f2f2ff','#e9e4ff'],['#37238e','#7040dd','#bc51c6'],'#432286'],
   [['#5147e9','#354dce','#222689'],['#ffffff','#f4faff','#b2dcff'],'#ffffff']
 ][index]
 const [bg,petal,center]=palette
 const id='aster'+index
 const petals=Array.from({length:count},(_,i)=>{
   const outline=compact?'M63 46Q39 27 66 10Q81 36 63 46':'M63 49Q45 29 66 12Q78 36 63 49'
   const facet=compact?'':'<path d="M63 49Q64 25 66 12Q78 36 63 49" fill="#ffffff" opacity=".26"/>'
   return `<g transform="rotate(${360*i/count} 64 64)"><path d="${outline}" fill="url(#${id}Petal)"/>${facet}</g>`
 }).join('')
 return svg(128,128,`<defs>${gradient(id,bg)}${gradient(id+'Petal',petal,'x1="0" y1="0" x2="0.35" y2="1"')}</defs>
 <rect width="128" height="128" rx="30" fill="url(#${id})"/>${petals}
 <path d="M58 55L69 64L58 73" fill="none" stroke="${center}" stroke-width="${compact?8:5.5}" stroke-linecap="round" stroke-linejoin="round"/>`)
}
const brands=[aster(0),aster(1),aster(2)]
function sculpture(){
 const paths=['M159 56L80 112L159 168L181 140L141 112L181 84Z','M245 28H285L211 199H171Z','M299 56L378 112L299 168L277 140L317 112L277 84Z']
 const defs=gradient('edge',['#18268a','#4f56ec','#84b6ff','#384ae9','#202176','#858dff'])+gradient('facet',['#c6efff','#809fff','#5153e5','#abaaff'])+gradient('slash',['#e5faff','#7fdcff','#5484ff','#7066ee'])+gradient('right',['#d1c7ff','#8c82ff','#5647ea','#9e9fff'])
 let parts=`<defs>${defs}<pattern id="dots" width="16" height="16" patternUnits="userSpaceOnUse"><circle cx="2" cy="2" r=".8" fill="#809aff" opacity=".38"/></pattern><radialGradient id="mask"><stop offset=".4" stop-color="white"/><stop offset="1" stop-color="black"/></radialGradient><mask id="fade"><rect width="460" height="240" fill="url(#mask)"/></mask></defs><rect width="460" height="240" fill="url(#dots)" mask="url(#fade)"/>`
 for(let i=0;i<17;i++)parts+=`<path d="M0 ${200-i*4}C150 ${280-i*9} 250 ${-50+i*10} 460 ${54+i*5}" fill="none" stroke="#8399ff" opacity=".29" stroke-width=".65" mask="url(#fade)"/>`
 parts+='<g transform="translate(6 -3) rotate(-9 230 120)" stroke-linejoin="round">'
 paths.forEach((d,i)=>{
 for(let j=19;j>0;j--)parts+=`<path d="${d}" transform="translate(${-j*.74} ${j})" stroke-width="7" stroke="url(#edge)" fill="url(#edge)"/>`
 parts+=`<path d="${d}" stroke="url(#${['facet','slash','right'][i]})" stroke-width="7" fill="url(#${['facet','slash','right'][i]})"/><path d="${d}" stroke-width="1.05" stroke="#e2f6ff" opacity=".8" fill="none"/>`
 })
 return svg(460,240,parts+'</g>')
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
 const icon=(x,y,w)=>aster(i,w).replace('<svg ',`<svg x="${x}" y="${y}" width="${w}" height="${w}" `)
 return `<g transform="translate(${28+365*i} 24)"><rect width="344" height="424" rx="18" fill="#141519" stroke="#2a2d35"/><text x="24" y="38" font-size="15" font-family="Segoe UI" letter-spacing="1.5" fill="#c2c6d2">0${i+1}　 /　 ${['INDIGO','IRIS','COBALT'][i]}</text>${icon(91,76,162)}${icon(77,273,39)}<text x="129" y="303" font-size="27" font-weight="bold" font-family="Segoe UI" fill="white">AstraCode</text><rect x="0" y="351" width="344" height="73" rx="17" fill="#eef0f7"/>${icon(112,371,34)}${icon(165,376,24)}${icon(210,380,16)}</g>`}).join(''))
 fs.writeFileSync('docs/marks.png',await render('choices',sheet,1130,475))
 for(let n of langs)await render(n,fs.readFileSync('tools/devicon/'+n+'.svg','utf8'),160)
 for(let size of [16,24,32,48,64,128,256,512])await render('brand-'+size,aster(0,size),size)
 await render('syntax',sculpture(),1380,720)
}finally{await b.close()}
})()
