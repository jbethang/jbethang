from pathlib import Path
import json
import subprocess
import sys
import tempfile
from playwright.sync_api import sync_playwright

ROOT=Path(__file__).resolve().parents[1]
with sync_playwright() as p, tempfile.TemporaryDirectory() as tmp:
    browser=p.chromium.launch(headless=True,slow_mo=450)
    context=browser.new_context(viewport={"width":1440,"height":920},accept_downloads=True,record_video_dir=str(ROOT/"guide"),record_video_size={"width":1440,"height":920})
    page=context.new_page()
    errors=[]; requests=[]
    page.on("pageerror",lambda e: errors.append(str(e)))
    page.on("request",lambda r: requests.append(r.url))
    page.on("dialog",lambda d:d.accept())
    page.goto((ROOT/"index.html").as_uri())
    page.locator("#splash").wait_for(state="visible")
    page.screenshot(path=str(ROOT/"guide"/"01-startup.png"))
    page.locator("#splash").wait_for(state="hidden")
    assert page.locator("#modeBadge").inner_text()=="SYNTHETIC DEMO"
    assert page.locator("svg .node").count()==18
    page.locator("svg .node").filter(has_text="HSTS policy").first.click()
    assert "HSTS policy needs review" in page.locator("#nodeDetail").inner_text()
    page.get_by_role("button",name="＋ Import report").is_visible()
    page.screenshot(path=str(ROOT/"guide"/"02-exploration-graph.png"),full_page=True)
    page.locator("[data-tab=findings]").click()
    assert page.locator(".rowcard").count()==7
    page.screenshot(path=str(ROOT/"guide"/"03-findings.png"))
    page.get_by_placeholder("Search findings").fill("HSTS")
    assert page.locator(".rowcard").count()==1
    page.get_by_role("button",name="Queue retest").click()
    page.locator("[data-tab=retest]").click()
    assert page.locator(".rowcard").count()==3
    page.get_by_role("button",name="Mark resolved").first.click()
    assert page.locator(".rowcard").count()==2
    page.locator("#newCase").click()
    page.get_by_placeholder("Engagement name").fill("Authorized test")
    page.get_by_placeholder("Allowed assets, time window, restrictions").fill("Local fixtures only")
    page.get_by_text("I have explicit permission").click()
    page.get_by_role("button",name="Save scope").click()
    page.get_by_placeholder("e.g. https://lab.example").fill("https://example.test/")
    page.get_by_text("This asset is within").click()
    page.get_by_role("button",name="Add asset").click()
    assert page.locator(".rowcard").count()==1
    page.screenshot(path=str(ROOT/"guide"/"04-scope-assets.png"))
    page.locator("[data-tab=tasks]").click()
    page.get_by_placeholder("e.g. Verify TLS certificate chain").fill("Review TLS")
    page.get_by_role("button",name="Add test task").click()
    assert page.locator(".rowcard").count()==1
    page.get_by_role("button",name="Complete",exact=True).click()
    assert "done" in page.locator(".rowcard").inner_text()
    page.locator("[data-tab=findings]").click()
    page.get_by_placeholder("Finding title").fill("Manual finding")
    page.get_by_placeholder("Observation and suggested remediation").fill("Authorized note")
    page.get_by_role("button",name="Add finding").click()
    assert page.locator(".rowcard").count()==1
    # Import a synthetic WebGuard report; malicious markup must be displayed as text.
    f=Path(tmp)/"webguard.json";f.write_text(json.dumps({"schema":1,"target":"https://example.test/","findings":[{"check":"<img src=x onerror=alert(1)>","level":"warning","message":"Header review","guidance":"Review"},{"check":"tls","level":"pass","message":"ok"}]}))
    with page.expect_file_chooser() as fc: page.locator("#importTop").click()
    fc.value.set_files(str(f))
    page.get_by_text("WebGuard report imported. 1 review items.").wait_for()
    page.locator("[data-tab=findings]").click()
    assert page.locator(".rowcard").count()==2
    assert page.locator("img").count()==0
    assert "<img src=x" in page.locator(".rowcard").nth(1).inner_text()
    # Import actual SOC tool output created from documented synthetic fixtures.
    soc=ROOT/"examples"/"soc-demo.json"
    with page.expect_file_chooser() as fc: page.locator("#importTop").click()
    fc.value.set_files(str(soc))
    page.get_by_text("SOC report imported. 2 review items.").wait_for()
    page.locator("[data-tab=report]").click()
    page.screenshot(path=str(ROOT/"guide"/"05-report.png"))
    with page.expect_download() as dl: page.get_by_role("button",name="Download JSON").click()
    output=Path(tmp)/"out.json";dl.value.save_as(output)
    report=json.loads(output.read_text())
    assert len(report["findings"])==4
    assert all("impact" in f and "validation" in f and "remediation" in f for f in report["findings"])
    assert len(report["assets"])==2
    assert "192.0.2.10" not in output.read_text()
    assert "CH1N CY63R" in page.locator(".sidefoot").inner_text()
    # Responsive visual: the canvas and navigation fit the mobile viewport.
    page.set_viewport_size({"width":390,"height":844})
    page.locator("[data-tab=graph]").click()
    page.screenshot(path=str(ROOT/"guide"/"06-mobile.png"),full_page=True)
    assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
    assert not errors, errors
    assert not any(x.startswith(("http://","https://")) for x in requests), requests
    context.close()
    browser.close()
print("UI integration: startup, graph node inspection, search, retest, scope/assets, tasks, manual findings, WebGuard and SOC imports, JSON download, mobile layout and no network requests all passed.")
