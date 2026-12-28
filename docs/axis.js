'use strict';
const $ = s=>document.querySelector(s), $$ = s=>[...document.querySelectorAll(s)];
const reduce = matchMedia('(prefers-reduced-motion:reduce)');
const header=$('header'), menu=$('.menu'), navLinks=$$('nav a');
function showMenu(open){
 header.classList.toggle('open',open);
 menu.setAttribute('aria-expanded',String(open));
 menu.setAttribute('aria-label',open?'Close navigation':'Open navigation');
}
menu.onclick=()=>showMenu(!header.classList.contains('open'));
document.addEventListener('click',e=>{ if(!menu.contains(e.target))showMenu(false) });
document.addEventListener('keydown',e=>{if(e.key==='Escape' && header.classList.contains('open')){showMenu(false);menu.focus()}});
const marks=$('.marks'), device=$('.device'), phone=$('.phone');
function onScroll(){
 const h=innerHeight;
 header.classList.toggle('scrolled',scrollY>12);
 let idx=$('#faq').getBoundingClientRect().top<h*.45||scrollY+h>=document.documentElement.scrollHeight-2?2:$('#instruments').getBoundingClientRect().top<h*.43?1:0;
 navLinks.forEach((a,i)=>{if(idx===i)a.setAttribute('aria-current','location');else a.removeAttribute('aria-current')});
 if(!reduce.matches&&scrollY<h*1.7){
  marks.style.setProperty('--sweep',(scrollY*.044)+'deg');
  $('.topo').style.transform='translateY('+Math.min(80,scrollY*.13)+'px) scale(1.02)';
 }
}
addEventListener('scroll',onScroll,{passive:true});
addEventListener('resize',()=>{showMenu(false);onScroll()});onScroll();
const line=(x,y,X,Y,c,w,props='')=>'<line x1="'+x+'" y1="'+y+'" x2="'+X+'" y2="'+Y+'" stroke="'+c+'" stroke-width="'+w+'" '+props+'/>';
const circle=(x,y,r,c,w=0)=>'<circle cx="'+x+'" cy="'+y+'" r="'+r+'" '+(w?'fill="none" stroke="'+c+'" stroke-width="'+w+'"':'fill="'+c+'"')+'/>';
const spin=a=>'transform="rotate('+a+')"';
let tracking=circle(0,0,296,'#20212032',.8);
for(let i=0;i<180;i++){
 const angle=i*2,main=i%15===0;
 tracking+=line(0,-296,0,main?-280:i%5===0?-286:-291,main?'#20212091':'#20212060',main?1.4:1,spin(angle));
}
tracking+=line(0,-303,0,-277,'#ed3729',3,spin(46));
marks.innerHTML='<g class="rim">'+tracking+'</g><circle class="scanner" r="296" fill="none" stroke="#ed3729" stroke-width="2.2" pathLength="360" stroke-dasharray="33 327"/>';
phone.style.transition='transform .55s cubic-bezier(.2,.68,.28,1)';
device.onpointermove=e=>{
 if(reduce.matches||e.pointerType!=='mouse')return;
 const r=device.getBoundingClientRect(),x=(e.clientX-r.left)/r.width-.5,y=(e.clientY-r.top)/r.height-.5;
 phone.style.transform='perspective(1350px) translate('+x*17+'px,'+y*15+'px) rotateY('+(x*11)+'deg) rotateX('+(-y*9)+'deg) rotate('+(x*3)+'deg)';
};
device.onpointerleave=()=>phone.style.transform='';
const dialog=$('dialog'),video=$('video');
$('.watch').onclick=()=>{
 const portrait=innerWidth<innerHeight;
 video.classList.toggle('vertical',portrait);
 video.src=portrait?'assets/portrait.mp4':'assets/axis.mp4';
 dialog.showModal();
 video.play().catch(()=>{});
};
dialog.onclose=()=>{video.pause();video.removeAttribute('src');video.load();$('.watch').focus({preventScroll:true})};
// The demo follows the same scale, direction labels and dot grid as the app.
const dial=$('#dial'), lab=$('.instruments'), rad=Math.PI/180;
const bitmaps=['3e5149453e','00427f4000','4261514946','2141454b31','1814127f10','2745454539','3c4a494930','0171090503','3649494936','064949291e','0000606000'];
const dirs=['N','NE','E','SE','S','SW','W','NW'];
const fg='var(--fg)',mid='var(--mid)',ac='var(--accent)',gray='var(--line)',bg='var(--bg)';
let level=false,heading=314,x=3.4,y=2.2,playing=false,drag=null,anim=0,prev='',reading,angleGroup,bubble,below,labels;
function text(s,x,y,fs,c){return '<text x="'+x+'" y="'+y+'" font-size="'+fs+'" fill="'+c+'">'+s+'</text>'}
function dots(s){
 let out='',pitch=8,left=-(s.length*6-2)*pitch/2;
 for(const letter of s){
  const col=bitmaps['0123456789.'.indexOf(letter)];
  for(let i=0;i<5;i++){
   let bits=parseInt(col.slice(2*i,2*i+2),16);
   for(let j=0;j<7;j++)if((bits>>j)&1)out+=circle(left+i*pitch,-268+j*pitch,3.15,fg);
  }
  left+=pitch*6;
 }
 for(let a=0;a<360;a+=45)out+=circle(left+2+7.3*Math.cos(a*rad),-264+7.3*Math.sin(a*rad),2.25,ac);
 return out;
}
function renderFace(){
 let face='<g id="read"></g>'+circle(0,0,156,gray,1)+circle(0,0,127,gray,1);
 for(let i=-8;i<=8;i++)for(let j=-8;j<=8;j++)if(i*i+j*j<(level?74:40))face+=circle(i*14,j*14,1,gray);
 face+='<g id="rotate">';
 for(let i=0;i<360;i+=2)face+=line(0,-151,0,i%10===0?-132:-143,i===0&&!level?ac:i%10===0?fg:mid,i%10===0?1.8:1,spin(i));
 if(!level){
  face+=circle(0,0,84,gray,1)+'<path d="M0 -84L14 0H-14Z" fill="'+ac+'"/><path d="M0 84L14 0H-14Z" fill="'+fg+'"/>'+circle(0,0,10,bg)+circle(0,0,4,fg);
  face+='</g>'+line(0,-163,0,-144,ac,4)+'<g id="labels">'+dirs.map((s,i)=>text(s,0,0,i%2===0?18:12,i===0?ac:i%2===0?fg:'var(--muted)')).join('')+'</g>';
 }else{
  face+='</g>'+[32,73,104].map(r=>circle(0,0,r,gray,1)).join('')+line(-126,0,126,0,gray,1)+line(0,-126,0,126,gray,1)+circle(0,0,24,fg,1.5)+'<g id="bubble">'+circle(0,0,18,ac)+circle(0,0,4,bg)+'</g>';
 }
 dial.innerHTML=face+'<g id="below"></g>';
 angleGroup=$('#rotate');reading=$('#read');bubble=$('#bubble');below=$('#below');labels=$$('#labels text');
 dial.setAttribute('aria-label',level?'Simulated tilt in degrees':'Simulated compass heading');dial.setAttribute('aria-valuemax',level?'8.5':'359');
 prev='';paint(false);
}
const wrap=a=>(a%360+360)%360;
const signed=a=>(a<-.05?'-':'+')+Math.abs(a).toFixed(1)+'°';
function paint(audible=true){
 const h=Math.round(wrap(heading))%360,tilt=Math.hypot(x,y);
 const value=level?tilt.toFixed(1):String(h).padStart(3,'0');
 const dir=level?(tilt<=.5?'LEVEL':'TILT'):dirs[Math.floor((h+22.5)/45)%8];
 if(level){
  bubble.setAttribute('transform','translate('+x*12+' '+(-y*12)+')');
  below.innerHTML=text('X '+signed(x),-75,188,15,fg)+text('Y '+signed(y),75,188,15,fg);
 }else{
  const angle=h%90===0?h:heading;
  angleGroup.setAttribute('transform','rotate('+(-angle)+')');
  labels.forEach((e,i)=>{const a=(i*45-angle)*rad;e.setAttribute('transform','translate('+108*Math.sin(a)+' '+(-108*Math.cos(a))+')')});
 }
 if(prev!==value+dir){
  if(audible&&prev&&((level&&dir==='LEVEL'&&prev.endsWith('TILT'))||(!level&&h%90===0)))pulse();
  if(audible&&playing&&prev&&(!level||(dir==='LEVEL'&&prev.endsWith('TILT'))))tick(level||h%90===0);
  reading.innerHTML=dots(value)+text(dir,0,-192,17,fg);
  if(!reduce.matches&&prev&&audible)reading.lastElementChild.animate([{opacity:.84},{opacity:1}],{duration:110});
  prev=value+dir;
 }
 dial.setAttribute('aria-valuenow',level?value:String(h));
 dial.setAttribute('aria-valuetext',level?value+' degrees, X '+signed(x)+' Y '+signed(y):value+' degrees '+dir);
}
function move(dx,dy){
 const k=Math.max(1,Math.hypot(dx,dy)/8.5);x=dx/k;y=dy/k;
}
function point(e){
 const p=new DOMPoint(e.clientX,e.clientY).matrixTransform(dial.getScreenCTM().inverse());
 return {x:p.x,y:p.y,a:Math.atan2(p.x,-p.y)/rad};
}
dial.onpointerdown=e=>{
 if(drag||e.button!==0)return;
 cancelAnimationFrame(anim);
 let p=point(e);
 dial.setPointerCapture(e.pointerId);
 drag={id:e.pointerId,a:p.a,px:p.x,py:p.y};
 if(level){move(p.x/12,-p.y/12);paint()}
};
dial.onpointermove=e=>{
 if(!drag||drag.id!==e.pointerId)return;
 const p=point(e);
 if(level)move(p.x/12,-p.y/12);
 else{
  if(Math.hypot(p.x,p.y)<32)heading+=.6*(p.x-drag.px);
  else if(Math.hypot(drag.px,drag.py)>32)heading-=wrap(p.a-drag.a+180)-180;
  drag.a=p.a;drag.px=p.x;drag.py=p.y;
 }
 paint();
};
dial.onlostpointercapture=()=>drag=null;
function reset(){
 cancelAnimationFrame(anim);
 const start=performance.now(),h=wrap(heading+180)-180,X=x,Y=y;
 function settle(t){
  const remaining=reduce.matches?0:Math.pow(1-Math.max(0,Math.min(1,(t-start)/550)),3);
  if(level)move(X*remaining,Y*remaining);else heading=h*remaining;
  paint();if(remaining>0)anim=requestAnimationFrame(settle);else pulse();
 }
 anim=requestAnimationFrame(settle);
}
$('#reset').onclick=reset;
dial.onkeydown=e=>{
 const key=e.key;if(!['ArrowLeft','ArrowRight','ArrowUp','ArrowDown','Home','End'].includes(key))return;
 e.preventDefault();cancelAnimationFrame(anim);
 if(key==='Home')return reset();
 let dx=Number(key==='ArrowRight')-Number(key==='ArrowLeft'),dy=Number(key==='ArrowUp')-Number(key==='ArrowDown');
 if(level)move(key==='End'?8.5:x+dx*.2,key==='End'?0:y+dy*.2);
 else heading=key==='End'?359:heading+(dx+dy)*(e.shiftKey?10:1);
 paint();
};
let ctx,buffers={},last=0;
function tick(north){
 if(!playing||!ctx||!buffers[north])return;
 const t=ctx.currentTime;if(!north&&t-last<.035)return;last=t;
 const sample=ctx.createBufferSource(),vol=ctx.createGain();sample.buffer=buffers[north];vol.gain.value=.65;
 sample.connect(vol);vol.connect(ctx.destination);sample.start();
}
$('#sound').onclick=async()=>{
 const b=$('#sound');
 playing=!playing;b.setAttribute('aria-pressed',String(playing));b.querySelector('span').textContent=playing?'Sound on':'Sound off';
 if(!playing)return;
 try{
  if(!ctx)ctx=new AudioContext();await ctx.resume();
  if(!buffers[true]||!buffers[false])await Promise.all([true,false].map(async n=>{
   const f='assets/direction_'+(n?'north':'other');
   const data=await fetch(f+(new Audio().canPlayType('audio/ogg; codecs=vorbis')?'.ogg':'.mp3'));
   buffers[n]=await ctx.decodeAudioData(await data.arrayBuffer());
  }));
  tick(true);
 }catch{playing=false;b.setAttribute('aria-pressed','false');b.querySelector('span').textContent='Sound unavailable'}
};
$$('[data-tool]').forEach(b=>b.onclick=()=>{
 if(b.getAttribute('aria-pressed')==='true')return;
 cancelAnimationFrame(anim);drag=null;level=b.dataset.tool==='level';
 $$('[data-tool]').forEach(btn=>btn.setAttribute('aria-pressed',String(b===btn)));
 $('#demo-title').textContent=level?'Check the tilt.':'Find your bearing.';
 $('#about').textContent=level?'Drag the bubble to tilt the surface. Move it back to the centre until the display reads LEVEL.':'Drag the dial to turn. The red needle points north while the number shows your heading.';
 $('#reset').textContent=level?'Centre bubble':'Face north';
 renderFace();
 animateTool();
});
$$('button[data-theme]').forEach(b=>b.onclick=()=>{
 lab.dataset.theme=b.dataset.theme;
 $$('button[data-theme]').forEach(btn=>btn.setAttribute('aria-pressed',String(b===btn)));
});
renderFace();

// A brief, perspective-correct needle swing, then the still render takes over.
const layer=$('.calibration');
function calibrate(){
 if(reduce.matches)return;
 const centre=[704.41,1132.03];
 const cos=d=>Math.cos(d*rad),sin=d=>Math.sin(d*rad);
 function project(x,y){
  const xx=x*cos(22)+y*sin(-12)*sin(22),yy=y*cos(-12);
  const z=2820.62+y*sin(-12)*cos(22)-x*sin(22);
  return [738+(-33.59*2820.62+6340*(xx*cos(13)-yy*sin(13)))/z,
   1074+(58.03*2820.62+6340*(xx*sin(13)+yy*cos(13)))/z];
 }
 function disc(r){return Array.from({length:96},(_,i)=>project(r*cos(i*3.75),r*sin(i*3.75))).join(' ')}
 let field='<polygon points="'+disc(87)+'" fill="#030303"/><polygon points="'+disc(84)+'" fill="none" stroke="#383838" stroke-width="2.1"/>';
 for(let i=-6;i<=6;i++)for(let j=-6;j<=6;j++){
  if(i*i+j*j>35)continue;
  const pt=project(i*14,j*14);field+=circle(pt[0],pt[1],2,'#383838');
 }
 layer.innerHTML=field+'<polygon fill="#ff4034"/><polygon fill="#f4f3ef"/>'+circle(...centre,22,'#030303')+circle(...centre,8.5,'#f4f3ef');
 const [north,south]=[...layer.querySelectorAll('polygon')].slice(-2);
 const start=performance.now();
 function frame(now){
  let t=Math.max(0,(now-start)/1480);
  if(t>=1||reduce.matches||!device.classList.contains('onstage')){layer.style.opacity=0;return}
  const a=46-113*Math.exp(-6.5*t)*(Math.cos(t*10)+.65*Math.sin(t*10));
  const L=project(-14*cos(a),-14*sin(a)),R=project(14*cos(a),14*sin(a));
  north.setAttribute('points',[L,R,project(84*sin(a),-84*cos(a))].join(' '));
  south.setAttribute('points',[L,R,project(-84*sin(a),84*cos(a))].join(' '));
  layer.style.opacity=Math.min(1,(1-t)*7);
  requestAnimationFrame(frame);
 }
 frame(start);
}
$$('.degree circle').forEach((el,i)=>el.style.animationDelay=(.65+i*.09)+'s');
let calibrated=false;
const visibility=new IntersectionObserver(entries=>{
 for(const {target,isIntersecting} of entries){
  target.classList.toggle('onstage',isIntersecting);
  if(isIntersecting&&!calibrated&&$('.screen').complete){calibrated=true;calibrate()}
 }
},{threshold:.12});
visibility.observe(device);
$('.screen').addEventListener('load',()=>{
 if(device.classList.contains('onstage')&&!calibrated){calibrated=true;calibrate()}
});
const easing='cubic-bezier(.18,.82,.24,1)';
function pulse(){
 if(reduce.matches)return;
 dial.querySelector('.ripple')?.remove();
 const ring=document.createElementNS('http://www.w3.org/2000/svg','circle');
 ring.setAttribute('class','ripple');ring.setAttribute('r','145');ring.setAttribute('fill','none');ring.setAttribute('stroke',ac);ring.setAttribute('stroke-width','2');
 dial.append(ring);
 const flash=ring.animate([{transform:'scale(.13)',opacity:.9},{transform:'scale(1.09)',opacity:0}],{duration:680,easing});
 flash.onfinish=()=>ring.remove();
}
function animateTool(){
 if(reduce.matches)return;
 const dir=level?1:-1;
 for(const item of [$('#demo-title'),$('#about'),$('#reset')]){
  item.animate([{opacity:.12,transform:'translateX('+dir*12+'px)'},{opacity:1,transform:'none'}],{duration:370,easing});
 }
 dial.style.transformOrigin='50% 57.49%';
 dial.animate([{opacity:.12,transform:'rotate('+dir*14+'deg) scale(.88)'},{opacity:1,transform:'rotate(0) scale(1)'}],{duration:510,easing});
 if(level)bubble.animate([{opacity:0,transform:'translate(0,0)'},{opacity:1,transform:'translate('+x*12+'px,'+(-y*12)+'px)'}],{duration:520,easing});
}
const reveal=new IntersectionObserver(entries=>{
 for(const entry of entries){
  if(!entry.isIntersecting)continue;
  const el=entry.target;
  reveal.unobserve(el);
  if(reduce.matches||entry.boundingClientRect.top<0)continue;
  const distance=el===dial?25:17;
  el.animate([{opacity:.08,translate:'0 '+distance+'px'},{opacity:1,translate:'0 0'}],{duration:600,delay:Number(el.dataset.wait)||0,fill:'backwards',easing});
 }
},{threshold:.12});
for(const group of ['.info > *','.live > *','.faq h2,details']){
 $$(group).forEach((el,i)=>{if(!el.classList.contains('sr')){el.dataset.wait=i*48;reveal.observe(el)}});
}
const closeTrailer=()=>{
 if(reduce.matches){dialog.close();return}
 if(dialog.classList.contains('modal-exit'))return;
 video.pause();dialog.classList.add('modal-exit');
 setTimeout(()=>{dialog.classList.remove('modal-exit');dialog.close()},185);
};
$('.close').onclick=closeTrailer;
dialog.onclick=e=>{if(e.target===dialog)closeTrailer()};
dialog.oncancel=e=>{e.preventDefault();closeTrailer()};
