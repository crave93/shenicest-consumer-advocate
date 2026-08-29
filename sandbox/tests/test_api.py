from fastapi.testclient import TestClient
from app.main import app

client=TestClient(app)

def test_api_lifecycle_and_trajectory():
    page=client.get("/").text
    assert all(x in page for x in ["Scenario", "Seed", "Max turns", "Autoplay 20", "Autoplay 50", "Matched transition", "Signals"])
    assert client.get("/health").json()["status"]=="ok"
    scenarios=client.get("/scenarios").json(); assert any(x["scenario_id"]=="dev_smoke_long" for x in scenarios)
    created=client.post("/sessions",json={"scenario_id":"dev_smoke_long","seed":7,"max_turns":3}).json(); sid=created["session_id"]
    assert client.post(f"/sessions/{sid}/messages",json={"message":"我要转人工"}).status_code==200
    assert client.get(f"/sessions/{sid}/trajectory").json()["events"][0]["turn_index"]==1
    reset=client.post(f"/sessions/{sid}/reset").json(); assert reset["turn_index"]==0

def test_adapter_contract():
    from adapters import SandboxAdapter
    from app.main import ENGINE
    adapter=SandboxAdapter(ENGINE); first=adapter.start_case("template",session_id="adapter")
    assert first.support_state=="NORMAL_BOT"; assert adapter.send("我要转人工").support_state=="HUMAN_QUEUE"; assert adapter.get_state()=="HUMAN_QUEUE"; adapter.stop()
