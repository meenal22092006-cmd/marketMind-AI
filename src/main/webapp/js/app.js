const api = async (path, options={}) => {
 const r = await fetch('api/'+path,{headers:{'Content-Type':'application/json'},...options});
 if(!r.ok) throw new Error('Backend error '+r.status);
 return r.json();
};
async function loadDashboard(){
 try{
  const d=await api('dashboard');
  document.getElementById('campaignCount').textContent=d.campaigns;
  document.getElementById('reach').textContent=d.reach.toLocaleString();
  document.getElementById('clicks').textContent=d.clicks.toLocaleString();
  document.getElementById('conversions').textContent=d.conversions;
  document.getElementById('campaignRows').innerHTML=d.campaignList.map(c=>
   `<tr><td>${escapeHtml(c.name)}</td><td>${escapeHtml(c.platform)}</td><td><span class="pill">${escapeHtml(c.status)}</span></td><td>${c.reach.toLocaleString()}</td><td>${c.clicks.toLocaleString()}</td></tr>`
  ).join('');
 }catch(e){console.error(e);document.getElementById('campaignRows').innerHTML='<tr><td colspan="5">Could not load backend data.</td></tr>';}
}
function escapeHtml(s){return String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));}
document.getElementById('generateBtn').addEventListener('click',async()=>{
 const topic=document.getElementById('topic').value.trim();
 if(!topic){alert('Please enter a product or campaign topic.');return;}
 const btn=document.getElementById('generateBtn');btn.disabled=true;btn.textContent='Generating...';
 try{
  const d=await api('ai/generate',{method:'POST',body:JSON.stringify({topic,platform:document.getElementById('platform').value})});
  document.getElementById('result').textContent=d.content+'\\n\\nMode: '+d.mode;
 }catch(e){alert(e.message);}finally{btn.disabled=false;btn.textContent='✦ Generate Content';}
});
document.getElementById('campaignForm').addEventListener('submit',async e=>{
 e.preventDefault();
 const name=document.getElementById('campaignName').value.trim();
 const platform=document.getElementById('campaignPlatform').value;
 try{await api('campaigns',{method:'POST',body:JSON.stringify({name,platform})});document.getElementById('campaignName').value='';loadDashboard();}
 catch(err){alert(err.message);}
});
document.getElementById('copyBtn').addEventListener('click',async()=>{
 await navigator.clipboard.writeText(document.getElementById('result').textContent);
 alert('Content copied!');
});
loadDashboard();
