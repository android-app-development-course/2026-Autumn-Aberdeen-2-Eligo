# -*- coding: utf-8 -*-
"""第三阶段：对可交互原型做一次真实的功能/渲染走查，输出测试记录。"""
from __future__ import annotations

import json
import sys
import time
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import cdp  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "out"
OUT.mkdir(exist_ok=True)

PAGES = [
    ("brand", "品牌页"), ("onboarding", "引导页"), ("dynamic", "动态"),
    ("plaza", "活动广场"), ("detail", "活动详情"), ("chat", "聊天列表"),
    ("chatdetail", "聊天详情"), ("mine", "我的"), ("participations", "我的报名"),
    ("profileedit", "编辑资料"), ("postcreate", "发布动态"),
]
results = []


def check(name, ok, detail=""):
    results.append({"name": name, "ok": bool(ok), "detail": detail})
    print(("PASS" if ok else "FAIL"), name, detail)


def main():
    ch = cdp.Chrome(port=9801, width=390, height=844, dsf=1)
    try:
        for page, label in PAGES:
            ch.open(cdp.file_url(f"page={page}&still=1"), wait=0)
            time.sleep(0.9)
            info = ch.eval("""(() => {
                const s = document.querySelector('.screen.mounted');
                const r = s ? s.getBoundingClientRect() : null;
                return {
                    mounted: document.querySelectorAll('.screen.mounted').length,
                    h: r ? Math.round(r.height) : 0,
                    w: r ? Math.round(r.width) : 0,
                    overflow: document.documentElement.scrollWidth > window.innerWidth + 1,
                    title: s ? s.dataset.page : '',
                    buttons: document.querySelectorAll('button').length
                };
            })()""")
            ok = info and info["mounted"] == 1 and info["w"] == 390 and info["h"] == 844 and not info["overflow"]
            check(f"渲染 {label}（{page}）", ok, json.dumps(info, ensure_ascii=False))

        # 交互断言
        ch.open(cdp.file_url("page=dynamic&still=1"), wait=0)
        time.sleep(0.9)
        before = ch.eval("document.querySelector('.post [data-like] span').textContent")
        ch.eval("document.querySelector('.post [data-like]').click()")
        time.sleep(0.25)
        after = ch.eval("document.querySelector('.post [data-like] span').textContent")
        liked = ch.eval("document.querySelector('.post [data-like]').classList.contains('liked')")
        check("点赞：计数 +1 且状态为已赞", liked and int(after) == int(before) + 1, f"{before}->{after}")

        ch.open(cdp.file_url("page=plaza&still=1"), wait=0)
        time.sleep(0.9)
        total = ch.eval("document.querySelectorAll('#plazaList .acard').length")
        ch.eval("document.querySelector('#catChips [data-cat=\"太极\"]').click()")
        time.sleep(0.6)
        visible = ch.eval("Array.from(document.querySelectorAll('#plazaList .acard')).filter(c=>getComputedStyle(c).display!=='none').length")
        check("分类筛选：太极仅保留匹配活动", 0 < visible < total, f"{total}->{visible}")

        ch.open(cdp.file_url("page=detail&still=1"), wait=0)
        time.sleep(0.9)
        ch.eval("document.querySelector('#joinBtn').click()")
        time.sleep(0.4)
        ok_join = ch.eval("document.querySelector('#joinBtn').classList.contains('ok')")
        cnt = ch.eval("document.querySelector('#joinCount').textContent")
        check("报名：按钮进入已报名态、人数 +1", ok_join and cnt == "13", f"count={cnt}")
        ch.eval("document.querySelector('#favBtn').click()")
        time.sleep(0.25)
        ok_fav = ch.eval("document.querySelector('#favBtn').classList.contains('on')")
        check("收藏：按钮状态切换", ok_fav, "on")
        ch.eval("document.querySelector('#followBtn').click()")
        time.sleep(0.25)
        ok_follow = ch.eval("document.querySelector('#followBtn').classList.contains('done')")
        check("关注：按钮切换为已关注", ok_follow, "done")

        ch.open(cdp.file_url("page=chatdetail&still=1"), wait=0)
        time.sleep(0.9)
        n0 = ch.eval("document.querySelectorAll('#chatBody .msg').length")
        ch.eval("document.querySelector('#sendBtn').click()")
        time.sleep(4.0)
        n1 = ch.eval("document.querySelectorAll('#chatBody .msg').length")
        check("聊天：发送后自动回复出现", n1 >= n0 + 2, f"{n0}->{n1}")

        ch.open(cdp.file_url("page=postcreate&still=1"), wait=0)
        time.sleep(0.9)
        ch.eval("document.querySelector('#publishBtn').click()")
        time.sleep(7.0)
        cur = ch.eval("Eligo.state()")
        n_posts = ch.eval("document.querySelectorAll('#feedList .post').length")
        first_title = ch.eval("document.querySelector('#feedList .post h3')?.textContent || ''")
        check("发帖：打字机发布后回到动态并插入新帖", cur == "dynamic" and n_posts >= 4 and "今早的公园" in first_title,
              f"page={cur}, posts={n_posts}, title={first_title}")

    finally:
        ch.close()

    passed = sum(1 for r in results if r["ok"])
    summary = {"total": len(results), "passed": passed, "failed": len(results) - passed, "results": results}
    (OUT / "prototype-test-results.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"\n{passed}/{len(results)} passed")


if __name__ == "__main__":
    main()
