const marks=[
['Navi',`<path d="M2 55 22 10Q30 -5 38 10L58 55H44Q44 51 41 48L41 35 34 40Q30 39 26 40L19 35 19 48Q16 51 16 55Z"/><path d="M23 48h4v5h-4zm10 0h4v5h-4z"/>`],
['Fold',`<path d="M4 53 26 6H40L19 53Z"/><path opacity=".56" d="M40 6 58 53H43L33 25Z"/><path d="M23 47 47 35 51 45 20 54Z"/>`],
['Orbit',`<path d="M6 55 26 6H36L54 55H43L30 21 17 55Z"/><path d="M19 34C-17 58 20 49 42 35S59 18 44 23" stroke="currentColor" stroke-width="4" fill="none" stroke-linecap="round"/>`],
['Byte',`<path fill-rule="evenodd" d="M5 55V23H12V14H20V6H40V14H48V23H55V55H41V43H19V55ZM19 33H41V23H35V17H25V23H19Z"/>`],
['Spark',`<path fill-rule="evenodd" d="M1 55 23 9Q30 -3 37 9L59 55H1ZM30 18Q28 35 14 37Q28 39 30 52Q32 39 46 37Q32 35 30 18Z"/>`],
['Script',`<path d="M4 51C14 49 25 8 35 8C44 8 33 56 53 49C65 43 45 34 24 38C6 41 5 25 18 23" fill="none" stroke="currentColor" stroke-linecap="round" stroke-width="8"/>`]
]
const defs=`<defs>
<linearGradient id="rim" x2=".3" y2="1"><stop stop-color="#e3e7ff"/><stop offset=".4" stop-color="#6974ff"/><stop offset="1" stop-color="#a6ceff"/></linearGradient>
<radialGradient id="fur" cx=".5" cy=".72" r=".74"><stop stop-color="#070813"/><stop offset=".66" stop-color="#131533"/><stop offset=".86" stop-color="#343676"/><stop offset=".97" stop-color="#8286f8"/><stop offset="1" stop-color="#cddcff"/></radialGradient>
<linearGradient id="metal" x2=".15" y2="1"><stop stop-color="#c9ceff"/><stop offset=".05" stop-color="#898fd6"/><stop offset=".45" stop-color="#6065a8"/><stop offset="1" stop-color="#333764"/></linearGradient>
<linearGradient id="paw" x2=".3" y2="1"><stop stop-color="#9aa7ff"/><stop offset=".2" stop-color="#535da8"/><stop offset=".7" stop-color="#21244c"/><stop offset="1" stop-color="#10122e"/></linearGradient>
<filter id="soft" x="-70%" y="-150%" width="240%" height="400%"><feGaussianBlur stdDeviation="12"/></filter>
<radialGradient id="coat" cx=".49" cy=".63" r=".59"><stop stop-color="#0d1026"/><stop offset=".65" stop-color="#161933"/><stop offset=".88" stop-color="#303366"/><stop offset="1" stop-color="#747adb"/></radialGradient>
<linearGradient id="iris" x2=".25" y2="1"><stop stop-color="#797aff"/><stop offset=".56" stop-color="#91cfff"/><stop offset="1" stop-color="#aefff8"/></linearGradient>
<linearGradient id="earpink" x1=".65" y1="0" x2=".35" y2="1"><stop stop-color="#ffc3e4"/><stop offset=".6" stop-color="#b694ed"/><stop offset="1" stop-color="#6362b4"/></linearGradient>
<g id="ear">
<path d="M210 222C198 180 187 46 224 57Q278 71 328 130L270 216Z" fill="url(#paw)" stroke="url(#rim)" stroke-width="3"/>
<path d="M223 180Q204 59 237 88L297 135Z" fill="url(#earpink)"/>
<path d="M223 181L222 147L236 157L239 138L253 153Z" fill="#545693"/>
</g>
<g id="eye">
<ellipse rx="34" ry="43" fill="#070916"/>
<ellipse rx="29" ry="37" fill="url(#iris)"/>
<g class="pupil"><ellipse cy="-5" rx="21" ry="27" fill="#0a0c22"/><circle cx="-9" cy="-18" r="9" fill="white"/><circle cx="11" cy="-5" r="4" fill="#eafcff"/></g>
<path d="M-10 28Q0 32 10 28" fill="none" stroke="#fff" stroke-width="3" stroke-linecap="round" opacity=".75"/>
</g>
<g id="hand"><path d="M-45 11C-51 -9 -49 -37 -30 -37C-20 -55 2 -52 10 -43C24 -48 40 -37 39 -24C56 -15 50 14 40 29C22 57 -36 53 -45 11" stroke="#888de2" stroke-width="2" fill="url(#paw)"/>
<path d="M-30 -37q8 3 8 17M10 -43q8 7 6 19M39 -24l-1 9" fill="none" stroke="#24244c" stroke-width="4" stroke-linecap="round"/></g>
<g id="A"></g>
</defs>`
const layers={
 tail:`<g id="tail"><path d="M229 433C93 457 97 319 155 353" fill="none" stroke="#8082d3" stroke-width="42" stroke-linecap="round"/><path d="M229 433C93 457 97 319 155 353" fill="none" stroke="url(#paw)" stroke-width="38" stroke-linecap="round"/><path d="M138 350Q147 348 155 353" stroke="#bfc5ff" stroke-width="38" stroke-linecap="round"/></g>`,
 ear:`<use href="#ear"/>`,
 head:`<g transform="translate(720 0) scale(-1 1)"><use href="#ear"/></g><path d="M190 257C190 172 248 115 331 110Q324 101 311 97Q334 88 355 103Q354 89 344 79Q375 85 387 109C472 115 530 172 530 257C530 340 459 362 360 362S190 340 190 257Z" fill="url(#coat)" stroke="url(#rim)" stroke-width="2.5"/>
<path d="M328 127l9 18m23-19v25m31-24-9 18" stroke="#969afe" stroke-width="8" opacity=".43" stroke-linecap="round"/>`,
 eyes:`<g id="eyes"><use href="#eye" x="294" y="229"/><use href="#eye" x="426" y="229"/></g>`,
 face:`<path d="M351 248Q360 245 369 248Q370 252 360 259Q350 253 351 248" fill="#ffbfd8"/>
<path d="M343 261q7 10 17-2 10 12 17 2" stroke="#dadbff" stroke-width="4" fill="none" stroke-linecap="round"/>
<g stroke="#fb97c8" fill="#ff93bd" opacity=".42" filter="url(#soft)"><ellipse cx="252" cy="273" rx="24" ry="9"/><ellipse cx="468" cy="273" rx="24" ry="9"/></g>
<path d="M245 269l-5 9m18-9-5 9m213-9-5 9m18-9-5 9" stroke="#fcaccf" stroke-linecap="round" stroke-width="4"/>
<path d="M218 264l-47-9m48 23-42 8m325-22 47-9m-48 23 42 8" stroke="#b4baff" stroke-linecap="round" stroke-width="3.2"/>`,
 happy:`<path id="happy" d="M267 238q27-42 54 0M399 238q27-42 54 0" stroke="#bdeeff" stroke-linecap="round" stroke-width="10" fill="none"/>`,
 arm:`<path d="M-36 -4 Q-66 41 -65 114 L1 114 Q-5 71 34 12Z" fill="url(#paw)" stroke="#656db5" stroke-width="2"/><use href="#hand"/>`,
 laptop:`<ellipse cx="360" cy="470" rx="230" ry="22" fill="#050619" filter="url(#soft)"/><path d="M195 324Q192 309 210 309H510Q528 309 525 324L502 460H218Z" fill="url(#metal)" stroke="url(#rim)" stroke-width="3"/><path d="M171 456H549Q549 472 528 472H192Q171 472 171 456" fill="url(#metal)" stroke="#a9b2ff" stroke-width="1.5"/>
<path d="M328 457H392Q392 463 385 463H335Q328 463 328 457" fill="#343664"/>`,
 syntax:`<g class="syntax" fill="#b7c6ff" font-family="Consolas" font-weight="bold" text-anchor="middle">
<text transform="translate(125 257) rotate(-16)" font-size="42">{ }</text><text transform="translate(592 165) rotate(14)" font-size="35">&lt;/&gt;</text><text transform="translate(593 359) rotate(12)" font-size="38">_</text></g>`
}
const fs=require('fs'),pw=require(process.env.PLAYWRIGHT_DIR||'playwright-core')
const output='src/main/resources/icons/'
async function generate(){
 const browser=await pw.chromium.launch({channel:'msedge'})
 try{
 const page=await browser.newPage()
 async function draw(name,content,width,height=width,view='0 0 60 60'){
 const data=await page.evaluate(async ({content,width,height,view})=>{
 const canvas=document.createElement('canvas')
 canvas.width=width;canvas.height=height
 const image=new Image()
 image.src='data:image/svg+xml;charset=utf-8,'+encodeURIComponent(`<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="${view}">${content}</svg>`)
 await image.decode()
 canvas.getContext('2d').drawImage(image,0,0)
 return canvas.toDataURL().split(',')[1]
 },{content,width,height,view})
 fs.writeFileSync(output+name+'.png',Buffer.from(data,'base64'))
 }
 for(const [i,[name,shape]] of marks.entries()){
 const tile=`<rect width="60" height="60" rx="14" fill="#181b37"/><g transform="translate(6 6) scale(.8)" color="#bcc8ff" fill="currentColor">${shape}</g>`
 await draw('concept-'+i,tile,256)
 await draw('sign-'+i,`<g fill="white" color="white">${shape}</g>`,144)
 if(i===0)for(const size of [16,24,32,48,64,128,256,512])await draw('brand-'+size,tile,size)
 }
 for(const [name,layer] of Object.entries(layers))await draw('navi-'+name,defs+(name==='arm'?'<g transform="translate(100 100)">'+layer+'</g>':layer),1440,1160,'0 0 720 580')
 }finally{await browser.close()}
}
generate().catch(e=>{console.error(e);process.exitCode=1})
