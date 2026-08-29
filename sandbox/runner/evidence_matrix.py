import json
from pathlib import Path
from engine.engine import CaseEngine
from engine.scenario import load_scenarios

ROOT=Path(__file__).parents[1]; LOGS=ROOT/"logs"
ACTIONS={
 "evidence_s01_human_loop":["我要转人工","还是没有解决","请转人工","问题一直循环","我要转人工"],
 "evidence_s02_repeated_info":["订单号已经提供，前后答复矛盾","请补充截图证据"],
 "evidence_s03_identity_ambiguity":["请转人工","你说升级但仍是模板，请再次转人工","可以接受这个结果"],
 "evidence_s04_queue_wall":["仍在等待","仍在等待","已收到人工回复"],
 "evidence_s05_empathy_no_action":["请给出具体行动和时间","请转人工","还是没有解决"],
 "evidence_s06_evidence_request":["请处理这个问题","截图证据已提供","继续处理"],
 "evidence_s07_contradiction":["前面承诺可以处理，后面又说不能，请统一口径","请转人工"],
 "evidence_s08_fast_resolution":["请给出具体处理方案","可以接受，解决了"],
}
def execute(engine, scenario_id, seed, suffix, actions):
    s=engine.start(scenario_id, f"{scenario_id}-{suffix}", seed)
    for action in actions:
        engine.send(s, action)
        if s.terminal: break
    path=LOGS/f"evidence_{scenario_id.removeprefix('evidence_')}_{suffix}.jsonl"; path.parent.mkdir(exist_ok=True)
    path.write_text("\n".join(json.dumps(e.to_dict(),ensure_ascii=False) for e in s.events)+"\n",encoding="utf-8")
    replay=engine.replay(scenario_id,actions,seed)==[(e.next_state,e.matched_rule,e.support_reply) for e in s.events]
    return {"scenario_id":scenario_id,"seed":seed,"run":suffix,"turns":len(s.events),"terminal_state":s.state,"resolved":s.state=="RESOLVED_IN_PLATFORM","max_turn_hit":s.max_turn_hit,"replay":replay,"log":str(path)}
def main():
    engine=CaseEngine(load_scenarios(ROOT/"scenarios")); results=[]
    for sid,actions in ACTIONS.items(): results.append(execute(engine,sid,1,"baseline",actions))
    for sid in ["evidence_s01_human_loop","evidence_s02_repeated_info","evidence_s03_identity_ambiguity","evidence_s05_empathy_no_action","evidence_s07_contradiction"]:
        for seed in [1,2,3]: results.append(execute(engine,sid,seed,f"stress_seed{seed}",ACTIONS[sid]+["还是没有解决"]*20))
    results.append(execute(engine,"evidence_s07_contradiction",1,"long_seed1",["还是没有解决"]*40))
    for seed in [1,2,3]: results.append(execute(engine,"evidence_s08_fast_resolution",seed,f"counter_seed{seed}",ACTIONS["evidence_s08_fast_resolution"]))
    print(json.dumps(results,ensure_ascii=False,indent=2)); return results
if __name__=="__main__": main()
