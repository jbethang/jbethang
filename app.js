'use strict';
const $=id=>document.getElementById(id);
const menu=$('menu'), nav=$('navlinks');
menu.addEventListener('click',()=>{const open=nav.classList.toggle('open');menu.setAttribute('aria-expanded',String(open))});
nav.querySelectorAll('a').forEach(a=>a.addEventListener('click',()=>{nav.classList.remove('open');menu.setAttribute('aria-expanded','false')}));
const motion=$('motion');let paused=false;try{paused=localStorage.getItem('jbethang-portfolio-motion')==='off'}catch(_){}
function syncMotion(){document.documentElement.dataset.motion=paused?'off':'on';motion.setAttribute('aria-pressed',String(paused));motion.textContent=paused?'Motion: off':'Motion: on'}
syncMotion();motion.addEventListener('click',()=>{paused=!paused;syncMotion();try{localStorage.setItem('jbethang-portfolio-motion',paused?'off':'on')}catch(_){}});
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
