const pw=require(process.env.PLAYWRIGHT_DIR||'playwright-core'),fs=require('fs');
const symbols=[
'<path fill="white" d="M14 17Q14 12 18 15L26 21Q32 19 38 21L46 15Q50 12 50 17V37Q50 50 32 50T14 37Z"/><path stroke="#162452" stroke-width="4" stroke-linecap="round" stroke-linejoin="round" fill="none" d="M22 30L27 35L22 40M34 40H41"/>',
'<path fill="white" fill-rule="evenodd" d="M10 50L27 13Q32 5 37 13L54 50H42L38 41H26L22 50ZM28 23V37L39 30Z"/>',
'<path fill="#f6fbff" d="M27 9H37L36 24L48 15L54 24L40 31L53 38L46 47L36 38L37 54H27L28 38L17 47L11 38L24 31L10 24L16 15L28 24Z"/><path fill="#86edff" stroke="#112048" stroke-width="2.8" stroke-linejoin="round" d="M32 31L56 41L46 44L42 55Z"/>'
];
const colors=[['#568aff','#3535c8'],['#3557bc','#111829'],['#253674','#0a1024']];
const icon=(i,size,sign=false)=>'<svg xmlns="http://www.w3.org/2000/svg" width="'+size+'" height="'+size+'" viewBox="0 0 64 64">'+(sign?'':'<defs><linearGradient id="g" x2=".45" y2="1"><stop stop-color="'+colors[i][0]+'"/><stop offset="1" stop-color="'+colors[i][1]+'"/></linearGradient></defs><rect width="64" height="64" rx="15" fill="url(#g)"/>')+symbols[i]+'</svg>';
(async()=>{
 const browser=await pw.chromium.launch({channel:'msedge'});
 try{
 const page=await browser.newPage({viewport:{width:900,height:365}});
 const img=(i,s)=>'<img src="data:image/svg+xml;base64,'+Buffer.from(icon(i,s)).toString('base64')+'">';
 await page.setContent('<style>body{background:#08090e;color:white;font:600 22px Segoe UI;margin:20px;display:flex;gap:16px}article{background:#121319;border:1px solid #252632;border-radius:22px;width:274px;text-align:center;padding-top:20px}p{font:14px Segoe UI;margin:0 0 20px;color:#bfcbeb}div{display:flex;gap:12px;align-items:center;justify-content:center;padding:15px 0}footer{border-radius:0 0 20px 20px;background:#edf0fa;color:#102046;font:14px Segoe UI;padding:14px;display:flex;align-items:center;gap:10px}</style>'+symbols.map((_,i)=>'<article><p>'+['01　Navi Terminal','02　A / Run','03　Pointer'][i]+'</p>'+img(i,112)+'<div>'+img(i,36)+'AstraCode</div><footer>'+img(i,16)+'AstraCode</footer></article>').join(''));
 await page.screenshot({path:'target/identity.png'});
 const dir='src/main/resources/icons/';
 for(let i=0;i<3;i++)for(const [file,size,sign] of [['concept-'+(6+i),256,false],['sign-'+(6+i),144,true],...(Number(process.argv[2]||1)===i+1?[16,24,32,48,64,128,256,512].map(n=>['brand-'+n,n,false]):[])]){
 const data=await page.evaluate(async(svg)=>{let im=new Image();im.src='data:image/svg+xml;charset=utf-8,'+encodeURIComponent(svg);await im.decode();let c=document.createElement('canvas');c.width=c.height=im.width;c.getContext('2d').drawImage(im,0,0);return c.toDataURL().split(',')[1]},icon(i,size,sign));
 fs.writeFileSync(dir+file+'.png',Buffer.from(data,'base64'));
 }
 }finally{await browser.close()}
})();
