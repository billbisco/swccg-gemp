/*
	Card details without a right-click: from the keyboard (Tab to a card, i for its details, Enter for what a click does)
	and with a finger (hold the card).
*/
class CardAccess {
	static HoldDelay = 500;
	static HoldSlack = 10;

	/** Makes a card reachable with the Tab key and gives it its name. */
	static describe(cardDiv, card) {
		cardDiv.attr({
			tabindex: "0",
			role: "button",
			"aria-label": (card.cardTitle || "Card") + ". Press I for its details."
		});
	}

	/** showDetails gets the card's element. */
	static install(body, showDetails) {
		// jQuery 1.6 does not pass on the name of the key
		body[0].addEventListener("keydown", (event) => {
			const cardElem = $(event.target);
			if (!cardElem.is(".card[tabindex]") || event.ctrlKey || event.metaKey || event.altKey)
				return;
			if (event.key === "i" || event.key === "I") {
				event.preventDefault();
				showDetails(cardElem);
			} else if (event.key === "Enter" || event.key === " ") {
				event.preventDefault();
				const next = cardElem.nextAll(".card[tabindex]")[0] || cardElem.prevAll(".card[tabindex]")[0];
				cardElem.find(".actionArea")[0].dispatchEvent(new MouseEvent("click", { bubbles: true, cancelable: true, detail: 1 }));
				// A click takes a deck card away: the keyboard stays among the cards
				if (!cardElem[0].isConnected && next && next.isConnected)
					next.focus();
			}
		});
		CardAccess.installHold(body[0], showDetails);
	}

	static installHold(body, showDetails) {
		let timer = null, start = null, held = false;
		const stop = () => { clearTimeout(timer); timer = null; };
		body.addEventListener("touchstart", (event) => {
			stop();
			held = false;
			const cardElem = $(event.target).closest(".card[tabindex]");
			if (event.touches.length !== 1 || cardElem.length === 0)
				return;
			start = event.touches[0];
			timer = setTimeout(() => {
				held = true;
				showDetails(cardElem);
			}, CardAccess.HoldDelay);
		}, { passive: true });
		body.addEventListener("touchmove", (event) => {
			const now = event.touches[0];
			if (timer && Math.hypot(now.clientX - start.clientX, now.clientY - start.clientY) > CardAccess.HoldSlack)
				stop();
		}, { passive: true });
		body.addEventListener("touchcancel", stop);
		// Letting go after holding is no click: it would close the details again
		body.addEventListener("touchend", (event) => {
			stop();
			if (held && event.cancelable)
				event.preventDefault();
			held = false;
		}, { passive: false });
		// The phone's own menu for a held picture
		body.addEventListener("contextmenu", (event) => {
			if (held || timer) {
				event.preventDefault();
				event.stopImmediatePropagation();
			}
		}, true);
	}
}
