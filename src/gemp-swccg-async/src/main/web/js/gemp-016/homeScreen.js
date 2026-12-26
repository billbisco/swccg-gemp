/**
 * "Play on your home screen" (swccg-guild/work#239): Play as an icon on a phone or tablet, without an app store. The
 * browser does it, from manifest.webmanifest and the icons. Here is only the button in the hall: where the browser offers
 * to install, it does so; elsewhere it shows the steps. There is no service worker: browsers do not ask for one any more,
 * and so nothing of Play is kept on the phone beyond what the browser keeps for every page.
 */
class HomeScreen {
    /** The steps for this browser. apple: an iPhone or iPad, where each browser has them behind "Share". */
    static steps(apple) {
        return apple
            ? ["Tap Share (a square with an arrow up). In newer versions of Safari it is behind the three dots.",
                "Scroll down and tap \"Add to Home Screen\".",
                "Leave \"Open as Web App\" on, if you see it, and tap Add."]
            : ["Open the menu of your browser, usually three dots.",
                "Tap \"Add to home screen\" or \"Install app\".",
                "Confirm."];
    }

    constructor(button) {
        this.button = button;
        this.offer = null;
        // Chrome, Edge and Samsung Internet send this when Play can be installed; without it the menu still can
        window.addEventListener("beforeinstallprompt", (event) => {
            event.preventDefault();
            this.offer = event;
        });
        window.addEventListener("appinstalled", () => { button.hidden = true; });
        button.hidden = !HomeScreen.useful(window.matchMedia("(display-mode: standalone)").matches || navigator.standalone === true,
            window.matchMedia("(pointer: coarse)").matches);
        $(button).button().click(() => this.add());
    }

    /** Not when Play was opened from the home screen already, and not on a computer. */
    static useful(standalone, touch) {
        return touch && !standalone;
    }

    add() {
        const offer = this.offer;
        if (offer != null) {
            this.offer = null;      // it can be used once; after a "no" the steps are shown
            offer.prompt();
            return;
        }
        // navigator.standalone is there on iPhone and iPad only, also when an iPad calls itself a Mac
        const list = $("<ol class='home-screen-steps'></ol>");
        HomeScreen.steps("standalone" in navigator).forEach((step) => list.append($("<li></li>").text(step)));
        const content = $("<div></div>").append(list);
        content.dialog({title: "Play on your home screen", modal: true, resizable: false, width: Math.min(420, $(window).width() - 16),
            buttons: {"OK": () => content.dialog("close")}, close: () => content.dialog("destroy").remove()});
    }
}
if (typeof module !== "undefined")
    module.exports = HomeScreen;
else
    $(document).ready(() => { window.homeScreen = new HomeScreen(document.getElementById("home-screen-button")); });
