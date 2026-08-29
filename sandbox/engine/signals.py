import re
PATTERNS = {
    "request_human": r"人工|真人|人工客服|转人工", "repeat_human_request": r"再转人工|继续转人工|第二次.*人工",
    "provide_new_evidence": r"截图|视频|证据|订单号|照片|凭证", "repeat_issue": r"还是|仍然|没有解决|没解决|又.*一样",
    "ask_specific_resolution": r"怎么赔|退款|补发|具体处理|解决方案|给个说法", "reject_response": r"不接受|不是这个|无效|不满意|拒绝",
    "accept_resolution": r"可以|接受|好的|解决了|谢谢", "regulatory_escalation": r"12315|消协|投诉|监管|法律",
    "point_out_loop": r"循环|重复|一直.*一样|机器人", "point_out_contradiction": r"前面.*后面|矛盾|刚才.*现在|不一致",
    "ask_for_policy_basis": r"依据|规则|政策|条款", "ask_for_concrete_action": r"现在就|立刻|具体行动|什么时候",
    "provide_requested_info": r"已提供|发给你|补充信息|信息如下", "frustration": r"无语|生气|失望|浪费时间|烦",
}
def extract_signals(message):
    found=[n for n,p in PATTERNS.items() if re.search(p,message,re.I)]
    return found or ["unknown"]
