/**
 * The keyboard in the hall's own windows (.play-flow: Create Table, Join, Seats). Opened: the keyboard is in the window. Tab goes
 * around in it, as the page behind it can't be used. Escape closes it. Closed: the keyboard is again on what opened it.
 */
class WindowKeys {
    static STOPS = "a[href], button, input, select, textarea, summary, [tabindex]";

    /** window: the element that is shown and hidden; close: what closes it. */
    constructor(window, close) {
        this.window = window;
        this.panel = window.querySelector("[role=dialog]") || window;
        this.panel.setAttribute("tabindex", "-1");
        this.shown = false;
        this.opener = null;
        window.addEventListener("keydown", (e) => {
            if (e.key === "Tab")
                this.around(e);
            else if (e.key === "Escape" && !e.defaultPrevented && !e.isComposing)
                close();
        });
        // what had the keyboard is gone, as another part of the window is shown now
        window.addEventListener("focusout", () => setTimeout(() => this.keep(), 0));
        new MutationObserver(() => this.changed()).observe(window, {attributes: true, attributeFilter: ["style", "class"]});
    }

    static watch(window, close) {
        WindowKeys.follow();
        return new WindowKeys(window, close);
    }

    /** What had the keyboard last, outside of these windows. */
    static follow() {
        if (WindowKeys.following)
            return;
        WindowKeys.following = true;
        document.addEventListener("focusin", (e) => { if (!e.target.closest(".play-flow, .sp-popup")) WindowKeys.last = e.target; });
    }

    static visible(element) {
        return element.isConnected && element.getClientRects().length > 0 && getComputedStyle(element).visibility !== "hidden";
    }

    stops() {
        return Array.from(this.panel.querySelectorAll(WindowKeys.STOPS)).filter((e) => e.tabIndex >= 0 && !e.disabled && WindowKeys.visible(e));
    }

    changed() {
        const shown = WindowKeys.visible(this.window);
        if (shown === this.shown)
            return;
        this.shown = shown;
        if (shown) {
            this.opener = WindowKeys.last;
            this.keep();
        } else if ((document.activeElement === document.body || this.window.contains(document.activeElement)) && this.opener && WindowKeys.visible(this.opener)) {
            this.opener.focus();
        }
    }

    keep() {
        if (this.shown && WindowKeys.visible(this.window) && (document.activeElement === document.body || document.activeElement === null))
            this.panel.focus({preventScroll: true});
    }

    around(event) {
        const stops = this.stops(), at = stops.indexOf(document.activeElement);
        if (stops.length === 0)
            event.preventDefault();
        else if (event.shiftKey ? at <= 0 : at === stops.length - 1) {
            event.preventDefault();
            stops[event.shiftKey ? stops.length - 1 : 0].focus();
        }
    }
}
