#!/usr/bin/env python3
"""Browser checks of the Set filter in the deck builder and the merchant. Needs Python Playwright; no server.

    tools/set-picker-check.py [folder for pictures]
"""
import importlib.util, os, sys
from playwright.sync_api import sync_playwright

spec = importlib.util.spec_from_file_location("hall_check", os.path.join(os.path.dirname(os.path.abspath(__file__)), "hall-browser-check.py"))
hall = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hall)
FIELD, ROWS = "#setSelect + .sp-button", ".sp-popup .sp-option .sp-label"


def main():
    with sync_playwright() as p:
        browser, server = p.chromium.launch(), hall.Server()

        def last(kind="/collection/"):
            return [q.get("filter", "") for m, path, q, f in server.asked if path.startswith(kind)][-1].split()

        def form(page, code):
            page.evaluate(f"$('#formatSelect').val('{code}').trigger('change')")
            page.wait_for_timeout(300)

        def typed(page, text):
            page.fill(".sp-search", text)
            return page.locator(ROWS).all_text_contents()

        def end(page):
            hall.check("no script error", not page.errors, page.errors)
            page.close()

        page = hall.open_page(browser, server, "deckBuild.html")
        form(page, "anything_goes")
        page.click(FIELD)
        rows = page.locator(ROWS).all_text_contents()
        hall.check("AC1: 92 sets, 4 whole eras, 4 groups of versions and All", len(rows) == 101, len(rows))
        hall.check("the count speaks of sets", "96 to choose from" == page.locator(".sp-count").text_content(), page.locator(".sp-count").text_content())
        hall.check("Decipher first when the format has every era", page.locator(".sp-heading").all_text_contents() == ["Decipher", "Virtual Original", "Virtual Legacy", "Virtual Modern", "Other versions"], page.locator(".sp-heading").all_text_contents())
        hall.picture(page, "set-everything-1280")
        for text, name in {"ovs17": "Set 17: The Force Unleashed", "force unleashed": "Set 17: The Force Unleashed", "17": "Set 17: The Force Unleashed", "vs17": "Set 17: The Force Unleashed",
                           "6.3": "Block 6.3: Mercenaries", "mercenaries": "Block 6.3: Mercenaries", "jp": "Jabba's Palace", "ds2": "Death Star II", "modern 17": "Set 17", "premiere": "Premiere",
                           "virtual legacy": "All Virtual Legacy sets", "hoth": "Hoth"}.items():
            found = typed(page, text)
            hall.check(f"AC7: {text} finds {name}", found[:1] == [name], found[:3])
        page.keyboard.press("Escape")
        hall.check("Escape closes it", page.locator(".sp-popup").count() == 0)

        form(page, "premiere_ovs17")
        page.click(FIELD)
        rows = page.locator(ROWS).all_text_contents()
        hall.check("AC3: 44 sets of two eras, Virtual Original first", len(rows) == 1 + 2 + 44 and page.locator(".sp-heading").all_text_contents() == ["Virtual Original", "Decipher"], [len(rows), page.locator(".sp-heading").all_text_contents()])
        hall.check("AC3: the line about sets left out", "48 sets that Premiere - Original VS17 does not allow are left out" in page.locator(".sp-count").text_content(), page.locator(".sp-count").text_content())
        hall.picture(page, "set-ovs17-1280")
        hall.check("AC4: 17 finds the Original set only", typed(page, "17") == ["Set 17: The Force Unleashed"], typed(page, "17"))
        typed(page, "modern 17")
        hall.check("AC4: a set that is not allowed is named", page.locator(".sp-nothing").text_content().startswith("Modern Virtual Set 17 is not allowed in Premiere - Original VS17."), page.locator(".sp-nothing").text_content())
        hall.picture(page, "set-not-allowed-1280")
        typed(page, "unleashed")
        page.keyboard.press("Enter")
        page.wait_for_timeout(300)
        hall.check("AC2: the set is asked for", "set:1117" in last(), last())
        hall.check("the field names the era", page.locator(FIELD + " .sp-value").text_content() == "Original Virtual Set 17: The Force Unleashed", page.locator(FIELD).text_content())
        hall.picture(page, "set-chosen-1280")

        form(page, "classic")
        note = page.locator(".setNote")
        hall.check("AC8: the page says why there are no cards", note.is_visible() and "Original Virtual Set 17: The Force Unleashed has no cards in Classic." in note.text_content(), note.text_content())
        hall.check("the set stays chosen", "set:1117" in last(), last())
        hall.picture(page, "set-no-cards-1280")
        note.locator("button").click()
        page.wait_for_timeout(300)
        hall.check("AC8: one press shows cards again", not any(word.startswith("set:") for word in last()) and note.is_hidden(), last())

        form(page, "premiere_ovs17")
        page.click(FIELD)
        page.locator(".sp-groups button", has_text="Virtual Original").click()
        page.locator(".sp-option", has_text="All Virtual Original sets").click()
        page.wait_for_timeout(300)
        hall.check("AC5: a whole era is asked for", "set:" + ",".join(str(1100 + i) for i in range(18)) in last(), last())
        page.click("#setSelect ~ .sp-clear")
        page.wait_for_timeout(300)
        hall.check("R11: the cross clears the set", not any(word.startswith("set:") for word in last()), last())
        page.click("#resetAllFiltersButton")
        page.wait_for_timeout(300)
        hall.check("the list was asked for once for each format", len([1 for m, path, q, f in server.asked if path == "/hall/sets/json"]) <= 4)
        page.select_option("#collectionSelect", "permanent")
        page.click(FIELD)
        hall.check("no counts among my own cards", page.locator(".sp-side").count() == 0)
        end(page)

        for width, height, name in ((390, 844, "phone"), (844, 390, "phone-sideways"), (820, 1180, "tablet")):
            page = hall.open_page(browser, server, "deckBuild.html", width=width, height=height, phone=True)
            form(page, "premiere_ovs17")
            field = page.locator(FIELD)
            if not field.is_visible():
                print("note ", name, "filters are closed:", page.evaluate("[...document.querySelectorAll('button')].filter(b=>b.offsetParent).map(b=>b.textContent.trim()||b.title).join('|')")[:400])
                page.evaluate("document.querySelector('#setSelect').searchPicker.open()")
            else:
                field.tap()
            hall.check(f"{name}: the keyboard stays away", page.evaluate("document.activeElement.className") == "sp-list", page.evaluate("document.activeElement.className"))
            hall.check(f"{name}: screen readers hear the era", page.locator(".sp-option", has_text="Force Unleashed").get_attribute("aria-label") == "Original Virtual Set 17: The Force Unleashed, 21 cards")
            hall.picture(page, f"set-{name}")
            small = page.evaluate("[...document.querySelectorAll('.sp-option, .sp-groups button')].filter(e=>e.getBoundingClientRect().height<43.5).length")
            hall.check(f"{name}: rows and era buttons are 44 px high", small == 0, small)
            out = page.evaluate("[...document.querySelectorAll('.sp-option, .sp-side, .sp-close, .sp-count')].filter(e=>e.offsetParent&&(e.getBoundingClientRect().right>innerWidth+1||e.getBoundingClientRect().left<0)).length")
            hall.check(f"{name}: nothing is cut off", out == 0, out)
            row = page.locator(".sp-option", has_text="Force Unleashed")
            row.tap()
            page.wait_for_timeout(300)
            hall.check(f"{name}: a set is chosen with two touches", "set:1117" in last(), last())
            hall.picture(page, f"set-{name}-chosen")
            end(page)

        page = hall.open_page(browser, server, "merchant.html")
        page.wait_for_timeout(300)
        page.click(FIELD)
        hall.check("AC13: the merchant has the same list, without counts", page.locator(ROWS).count() == 101 and page.locator(".sp-side").count() == 0, page.locator(ROWS).count())
        typed(page, "6.3")
        page.keyboard.press("Enter")
        page.wait_for_timeout(300)
        hall.check("AC13: and filters", "set:1263" in last("/merchant"), last("/merchant"))
        hall.picture(page, "set-merchant")
        end(page)
        browser.close()
    sys.exit(1 if getattr(hall.check, "failed", False) else 0)


main()
