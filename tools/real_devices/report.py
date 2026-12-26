"""All devices of a run on one page (report.html, with the pictures in it), and a table for the summary of the run."""
import base64, glob, html, json, os, re

KNOWN = os.path.join(os.path.dirname(os.path.abspath(__file__)), "known.json")
STYLE = """body{font:15px/1.45 system-ui,sans-serif;margin:0;padding:16px;background:#14161b;color:#e8e8ea}h1{font-size:22px}h2{font-size:18px;margin:28px 0 8px;border-top:1px solid #3a3f4a;padding-top:14px}
.row{display:flex;gap:12px;overflow-x:auto;align-items:flex-start;padding-bottom:8px}figure{margin:0;flex:0 0 auto;width:min(340px,80vw);background:#1e2129;border-radius:8px;padding:8px}img{width:100%;border-radius:4px;display:block}
figcaption{font-size:13px;margin-bottom:6px}.bad{color:#ff9d8a}.known{color:#f1cd70}.good{color:#8fd49a}ul{margin:6px 0;padding-left:18px;font-size:13px;overflow-wrap:anywhere}table{border-collapse:collapse}td,th{border:1px solid #3a3f4a;padding:4px 9px;text-align:left}a{color:#9ec5ff}small{color:#a5a9b4}"""


def known_faults():
    return json.load(open(KNOWN, encoding="utf-8")) if os.path.exists(KNOWN) else []


def reason(faults, device, step, check):
    """Why this fault does not count, or None."""
    for f in faults:
        if re.search(f.get("device", ""), device["id"]) and re.search(f.get("step", ""), step["place"] + ": " + step["step"]) and re.search(f["check"], check["what"]):
            return f["why"]


def write(folder, expected=()):
    devices = [json.load(open(f, encoding="utf-8")) for f in sorted(glob.glob(os.path.join(folder, "**", "result.json"), recursive=True))]
    homes = {json.load(open(f, encoding="utf-8"))["id"]: os.path.dirname(f) for f in glob.glob(os.path.join(folder, "**", "result.json"), recursive=True)}
    devices += [{"id": id, "name": id, "about": "no result: no machine came, or its job broke down", "steps": [], "seconds": 0} for id in expected if id not in homes]
    faults, new, lines, listed = known_faults(), 0, ["| Device | System | Steps | Checks | New faults | Known faults | Minutes |", "| --- | --- | --- | --- | --- | --- | --- |"], []
    body, order = [], []
    for d in devices:
        count, bad, old = 0, 0, 0
        for s in d["steps"]:
            key = s["place"] + ": " + s["step"]
            if key not in order:
                order.append(key)
            for c in s["checks"]:
                count += 1
                if not c["ok"]:
                    c["why"] = reason(faults, d, s, c)
                    bad, old = bad + (c["why"] is None), old + (c["why"] is not None)
                    if c["why"] is None:
                        listed.append("- **%s**, %s: not true that %s (%s)" % (d["name"], key, c["what"], c["saw"].replace("\n", " ")[:220]))
        if not d["steps"] and d["id"] in homes:
            bad += 1
            listed.append("- **%s** did not start" % d["name"])
        elif not d["steps"]:      # that says nothing about GEMP
            print("::warning::no result for %s: GitHub had no machine for it, or its job broke down" % d["id"])
        new += bad
        lines.append("| %s | %s | %d | %d | %s | %d | %.1f |" % (d["name"], d["about"] or "did not start", len(d["steps"]), count, "**%d**" % bad if bad else "0", old, d["seconds"] / 60))
    table = "".join("<tr>%s</tr>" % "".join("<td>%s</td>" % html.escape(cell.strip().strip("*")) for cell in line.strip("|").split("|")) for i, line in enumerate(lines) if i != 1)
    body.append("<h1>GEMP on phones and tablets</h1><table>%s</table>" % table)
    for key in order:
        body.append("<h2>%s</h2><div class='row'>" % html.escape(key))
        for d in devices:
            for s in d["steps"]:
                if s["place"] + ": " + s["step"] != key:
                    continue
                pictures = "".join("<img loading='lazy' alt='' src='data:image/jpeg;base64,%s'>" % base64.b64encode(open(os.path.join(homes[d["id"]], p), "rb").read()).decode() for p in s["pictures"])
                wrong = "".join("<li class='%s'>%s<br><small>%s</small></li>" % ("bad" if c["why"] is None else "known", html.escape("Not true: " + c["what"]), html.escape(c["saw"] if c["why"] is None else "Known: " + c["why"])) for c in s["checks"] if not c["ok"])
                f = s["facts"]
                facts = "<small>window %dx%d, seen %dx%d, 100vh %d, 100dvh %d, safe area %s</small>" % (*f["inner"], *f["seen"][2:], f["size"]["vh"], f["size"]["dvh"], "/".join("%d" % n for n in f["safe"])) if f else ""
                body.append("<figure><figcaption><b>%s</b> %s</figcaption>%s<ul>%s</ul>%s</figure>" % (html.escape(d["name"]), "<span class='good'>good</span>" if not wrong else "", pictures, wrong, facts))
        body.append("</div>")
    with open(os.path.join(folder, "report.html"), "w", encoding="utf-8") as out:
        out.write("<!DOCTYPE html><html lang='en'><meta charset='utf-8'><meta name='viewport' content='width=device-width, initial-scale=1'><title>GEMP on phones and tablets</title><style>%s</style>%s</html>" % (STYLE, "".join(body)))
    text = "\n".join(lines + ["", "All pictures: report.html in the artifact **real-devices-report**.", ""] + listed[:60]) + "\n"
    print(text)
    if os.environ.get("GITHUB_STEP_SUMMARY"):
        open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8").write(text)
    return 1 if new or not homes else 0
