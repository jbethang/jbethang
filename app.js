'use strict';
const $=id=>document.getElementById(id);
const menu=$('menu'), nav=$('navlinks');
menu.addEventListener('click',()=>{const open=nav.classList.toggle('open');menu.setAttribute('aria-expanded',String(open))});
nav.querySelectorAll('a').forEach(a=>a.addEventListener('click',()=>{nav.classList.remove('open');menu.setAttribute('aria-expanded','false')}));
const motion=$('motion'), matrixMotion=$('matrix-motion');
const reduceMotion=window.matchMedia('(prefers-reduced-motion: reduce)');
let motionChoice=null;try{motionChoice=localStorage.getItem('jbethang-portfolio-motion')}catch(_){}
let paused=motionChoice==='off'||(motionChoice!=='on'&&reduceMotion.matches);
const orbit=document.querySelector('.burmese-matrix-orbit');
const rings=Array.from(orbit.querySelectorAll('g'));
const paths=rings.map(g=>g.querySelector('textPath'));
const letters=Array.from('ကခဂဃငစဆဇဈညတထဒဓနပဖဗဘမယရလဝသဟအ၀၁၂၃၄၅၆၇၈၉');
let frame=0,start=null,changed=0;
const base=paths.map(p=>p.textContent.split(' '));
orbit.classList.add('matrix-native');
function paint(now){
  if(paused||document.hidden){frame=0;start=null;return;}
  if(start===null)start=now;
  const t=now-start;
  rings[0].setAttribute('transform','rotate('+((t/7000*360)%360)+' 180 180)');
  rings[1].setAttribute('transform','rotate('+(-(t/11000*360)%360)+' 180 180)');
  if(now-changed>190){
    paths.forEach((p,k)=>{const data=base[k];const idx=Math.floor(Math.random()*data.length);data[idx]=letters[Math.floor(Math.random()*letters.length)];p.textContent=data.join(' ')});
    changed=now;
  }
  frame=requestAnimationFrame(paint);
}
function syncMotion(){
 document.documentElement.dataset.motion=paused?'off':'on';
 motion.setAttribute('aria-pressed',String(paused));motion.textContent=paused?'Motion: off':'Motion: on';
 matrixMotion.setAttribute('aria-pressed',String(!paused));matrixMotion.textContent=paused?'▶ Play Matrix':'Ⅱ Pause Matrix';
 if(frame){cancelAnimationFrame(frame);frame=0;}start=null;
 if(!paused&&!document.hidden)frame=requestAnimationFrame(paint);
}
function toggleMotion(){paused=!paused;motionChoice=paused?'off':'on';syncMotion();try{localStorage.setItem('jbethang-portfolio-motion',motionChoice)}catch(_){}}
motion.addEventListener('click',toggleMotion);matrixMotion.addEventListener('click',toggleMotion);
document.addEventListener('visibilitychange',syncMotion);
if(reduceMotion.addEventListener)reduceMotion.addEventListener('change',()=>{if(motionChoice===null){paused=reduceMotion.matches;syncMotion()}});
syncMotion();
const answers={
 help:'Available commands: whoami · credentials · experience · stack · contact · clear\nThis is a local portfolio demo; no commands are executed on a real system.',
 whoami:'Salai Jbe Thang (@jbethang)\nSenior Cyber Security • Ethical Hacker • Software Developer.',
 credentials:'CEH — Certified Ethical Hacker\nOSCP — OffSec Certified Professional\nCISSP — Certified Information Systems Security Professional\nCISA — Certified Information Systems Auditor\nCHFI — Computer Hacking Forensic Investigator',
 experience:'CEO — Chin Land Cyber Security\nSenior Cyber Security — STAR Labs SG, Singapore\nSoftware Developer',
 stack:'Python · JavaScript · Bash · Linux · Git · Docker\nLearning focus: network security, web security, secure development.',
 contact:'GitHub: github.com/jbethang\nLinkedIn: linkedin.com/in/jbethang\nMedium: medium.com/@jbethang'
};
function line(text,kind){const p=document.createElement('p');p.textContent=text;if(kind)p.className=kind;$('terminalOutput').append(p)}
function run(raw){const command=raw.trim().toLowerCase();if(!command)return;const out=$('terminalOutput');if(command==='clear'){out.replaceChildren();line('Terminal cleared. Type help to continue.','green')}else{line('salai@portfolio:~$ '+command,'green');line(Object.prototype.hasOwnProperty.call(answers,command)?answers[command]:'Unknown command. Try help.')}while(out.childNodes.length>30)out.firstChild.remove();out.scrollTop=out.scrollHeight;$('terminalInput').value=''}
$('terminalForm').addEventListener('submit',e=>{e.preventDefault();run($('terminalInput').value)});
document.querySelectorAll('[data-command]').forEach(b=>b.addEventListener('click',()=>run(b.dataset.command)));
$('year').textContent=String(new Date().getFullYear());
