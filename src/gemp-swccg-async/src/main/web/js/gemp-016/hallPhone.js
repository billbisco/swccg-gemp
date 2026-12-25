/**
 * HallPhone: the two things of the Game Hall that a phone opens and closes: the chat, which has the screen to itself, and the
 * buttons for the wiki, the account, sign out and the rest. How it looks is in hallPhone.css; on a computer neither button is there.
 */
class HallPhone {
    constructor() {
        this.chat = document.getElementById("hall-chat-toggle");
        this.fresh = document.getElementById("hall-chat-new");
        this.count = 0;
        this.chat.addEventListener("click", () => this.showChat(!this.chatShown()));
        const more = document.getElementById("hall-more-toggle");
        more.addEventListener("click", () => more.setAttribute("aria-expanded", String(document.body.classList.toggle("hall-more-open"))));
        // another tab or a form takes the place of the chat
        document.getElementById("tabs").addEventListener("click", () => this.showChat(false));
        document.getElementById("open-table-button").addEventListener("click", () => this.showChat(false));
        this.messages = document.getElementById("chatMessages");
        new MutationObserver((changes) => this.arrived(changes)).observe(this.messages, {childList: true});
        this.placeClock();
    }

    chatShown() {
        return document.body.classList.contains("hall-chat-open");
    }

    /** Whether the chat is behind its button on this screen. */
    folds() {
        return getComputedStyle(this.chat).display !== "none";
    }

    showChat(shown) {
        document.body.classList.toggle("hall-chat-open", shown);
        this.chat.setAttribute("aria-expanded", String(shown));
        this.tell(0);
        if (shown)
            this.messages.scrollTop = this.messages.scrollHeight;
    }

    /** What players have written since the chat was closed is counted on its button; what was there at the start is not. */
    arrived(changes) {
        this.started = this.started || Date.now();
        if (!this.folds() || this.chatShown() || Date.now() - this.started < HallPhone.FIRST)
            return;
        const written = changes.flatMap((change) => [...change.addedNodes]).filter((node) => node.nodeType === 1 && node.classList.contains("chatMessage"));
        if (written.length)
            this.tell(this.count + written.length);
    }

    tell(count) {
        this.count = count;
        this.fresh.textContent = count === 0 ? "" : count > 99 ? "99+" : String(count);
        this.chat.setAttribute("aria-label", count ? "Chat, " + count + " new" : "Chat");
    }

    /** The deck editor over a form has the layout of a computer: on a narrow screen it is drawn 980 wide and made smaller. */
    fitWide(frame) {
        const fit = () => {
            if (!frame.isConnected)
                return window.removeEventListener("resize", fit);
            const scale = Math.min(1, innerWidth / HallPhone.WIDE);
            Object.assign(frame.style, scale === 1 ? {width: "100%", height: "100%", transform: ""}
                : {width: HallPhone.WIDE + "px", height: innerHeight / scale + "px", transformOrigin: "0 0", transform: "scale(" + scale + ")"});
        };
        window.addEventListener("resize", fit);
        fit();
    }

    /** The server's clock has no room in a phone's bar: it is with the connection, behind the dot. */
    placeClock() {
        const clock = document.querySelector(".hall-server-time"), bar = clock.parentNode, popup = document.getElementById("hall-connection-popup");
        const phone = window.matchMedia("(max-width: 700px), (max-height: 500px) and (pointer: coarse)");
        const place = () => (phone.matches ? popup : bar).appendChild(clock);
        phone.addEventListener("change", place);
        place();
    }
}
HallPhone.FIRST = 3000;
HallPhone.WIDE = 980;
$(document).ready(() => { window.hallPhone = new HallPhone(); });
