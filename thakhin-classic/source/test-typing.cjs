const assert=require('node:assert/strict');
const {romanCandidates,typedKey}=require('./assets/typing-core.js');
for(const [k,v] of Object.entries({me:'မေတ္တာ',metta:'မေတ္တာ',ne:'နေကောင်းလား',cetana:'စေတနာ',setana:'စေတနာ',dhamma:'ဓမ္မ'}))assert.equal(romanCandidates(k)[0],v);
assert.deepEqual(romanCandidates('me'),['မေတ္တာ','mean','နေကောင်းလား']);
function type(keys){let text='',pending=false;for(const key of keys){const [k,hold]=Array.isArray(key)?key:[key,false];const r=typedKey(text,k,pending,hold);pending=r.pending;text=text.slice(0,text.length-r.remove)+r.out;}return text}
for(const [keys,expected] of [[['ေ','မ','တ',['တ',true],'ာ'],'မေတ္တာ'],[['ေ','မ',['တ',true],'ာ'],'မေတ္တာ'],[['ေ','စ','တ','န','ာ'],'စေတနာ'],[['ဓ','မ',['မ',true]],'ဓမ္မ'],[['ေ','က','ျ','ာ','င','်','း'],'ကျောင်း']])assert.equal(type(keys),expected);
console.log('12 typing-core assertions passed');
