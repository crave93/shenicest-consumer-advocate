from pathlib import Path
from uuid import uuid4
from fastapi import FastAPI, HTTPException
from fastapi.responses import HTMLResponse
from pydantic import BaseModel
from engine.engine import CaseEngine
from engine.scenario import load_scenarios
ROOT=Path(__file__).parents[1]; ENGINE=CaseEngine(load_scenarios(ROOT/"scenarios")); SESSIONS={}
app=FastAPI(title="Support Sandbox Debug Shell")
class Start(BaseModel): scenario_id:str="dev_smoke_long"; seed:int=42; max_turns:int|None=None
class Message(BaseModel): message:str
def get(sid):
    if sid not in SESSIONS: raise HTTPException(404,"unknown session")
    s=SESSIONS[sid]; return {"session_id":sid,"scenario_id":s.scenario_id,"state":s.state,"turn_index":len(s.events),"terminal":s.terminal,"summary":s.summary().__dict__}
@app.get("/health")
def health(): return {"status":"ok","role":"adversarial_stress_harness"}
@app.get("/scenarios")
def scenarios(): return [{"scenario_id":k,"title":v["title"],"source_status":v["source_status"]} for k,v in ENGINE.scenarios.items()]
@app.post("/sessions")
def create(body:Start):
    if body.scenario_id not in ENGINE.scenarios: raise HTTPException(404,"unknown scenario")
    sid=str(uuid4()); SESSIONS[sid]=ENGINE.start(body.scenario_id,sid,body.seed,body.max_turns); return get(sid)
@app.get("/sessions/{sid}")
def session(sid:str): return get(sid)
@app.post("/sessions/{sid}/messages")
def message(sid:str,body:Message):
    if sid not in SESSIONS: raise HTTPException(404,"unknown session")
    o=ENGINE.send(SESSIONS[sid],body.message); return {"observation":o.__dict__,"session":get(sid)}
@app.post("/sessions/{sid}/autoplay")
def autoplay(sid:str):
    if sid not in SESSIONS: raise HTTPException(404,"unknown session")
    s=SESSIONS[sid]
    while not s.terminal: ENGINE.send(s,"还是没有解决，请给出具体行动")
    return get(sid)
@app.post("/sessions/{sid}/reset")
def reset(sid:str):
    if sid not in SESSIONS: raise HTTPException(404,"unknown session")
    old=SESSIONS[sid]; SESSIONS[sid]=ENGINE.start(old.scenario_id,sid,old.seed,old.max_turns); return get(sid)
@app.get("/sessions/{sid}/trajectory")
def trajectory(sid:str):
    if sid not in SESSIONS: raise HTTPException(404,"unknown session")
    return {"events":[e.to_dict() for e in SESSIONS[sid].events]}
@app.get("/",response_class=HTMLResponse)
def ui(): return """<!doctype html><html><body><h1>Support Sandbox Debug Shell</h1><p>Adversarial / Stress Test Harness · synthetic development only</p><label>Scenario <select id=sc></select></label> <label>Seed <input id=seed type=number value=42></label> <label>Max turns <input id=max type=number value=50></label><br><button onclick='start()'>Start</button> <button onclick='reset()'>Reset</button> <button onclick='auto(20)'>Autoplay 20</button> <button onclick='auto(50)'>Autoplay 50</button><pre id=summary></pre><table border=1><thead><tr><th>Turn</th><th>State</th><th>Consumer</th><th>Signals</th><th>Matched transition</th><th>Reply</th><th>Terminal</th></tr></thead><tbody id=rows></tbody></table><script>let sid=null;async function load(){let x=await (await fetch('/scenarios')).json();sc.innerHTML=x.map(v=>`<option>${v.scenario_id}</option>`).join('')}async function start(){let x=await (await fetch('/sessions',{method:'POST',headers:{'content-type':'application/json'},body:JSON.stringify({scenario_id:sc.value,seed:+seed.value,max_turns:+max.value})})).json();sid=x.session_id;show(x)}async function reset(){if(sid){let x=await (await fetch('/sessions/'+sid+'/reset',{method:'POST'})).json();show(x)}}async function auto(n){max.value=n;await start();let x=await (await fetch('/sessions/'+sid+'/autoplay',{method:'POST'})).json();show(x);let t=await (await fetch('/sessions/'+sid+'/trajectory')).then(r=>r.json());rows.innerHTML=t.events.map(e=>`<tr><td>${e.turn_index}</td><td>${e.current_state} → ${e.next_state}</td><td>${e.consumer_message}</td><td>${e.extracted_signals.join(', ')}</td><td>${e.matched_rule||''}</td><td>${e.support_reply}</td><td>${e.terminal}</td></tr>`).join('')}function show(x){summary.textContent=JSON.stringify(x,null,2)}load()</script></body></html>"""
