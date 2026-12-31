/*
	What stands beside the large picture of a card: which of its texts GEMP plays, the formats it is legal in, and its other
	versions, each with its wiki page. Pressing a version shows that version. Works in any page with a CardInfoDialog;
	the page says how to load the details and, if cards can be added there, how to add one:

	load(blueprintId, callback, failed), canAdd(), addLabel(), add(card), feedback()
	remove(card)  {text, count(), run()} for the copies of the card that can be taken out, or null; no button while there is none
	other(card)  one more button, a list of them, or null: {text, said, run}; run() answers false when it can't be pressed again

	In a game (the inspector) the page also gives:

	loadState(card, callback)  what the server tells this player about the card now, as HTML; without it only the text is shown
	keepClear()                the elements the dialog must not cover, e.g. the question that waits for an answer
*/
class CardDetailsPanel {
	// On a screen narrower than this the details stand under the card
	static StackWidth = 800;
	static Months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

	constructor(dialog, page) {
		this.dialog = dialog;
		this.page = page;
		this.request = 0;
		this.opener = null;
		this.dialog.infoDialog.addClass("card-info-detailed");
		this.dialog.infoDialog.bind("dialogclose", () => this.closed());
		// The dialog turns a swipe into a jump to its end; the details scroll as any text does
		["touchstart", "touchmove", "touchend"].forEach((type) =>
			this.dialog.detailsDiv[0].addEventListener(type, (event) => event.stopPropagation(), { passive: true }));
	}

	static hasDetails(card) {
		return /^\d+_\d+\w*[\^*~]*$/.test(card.blueprintId) && !card.isPack();
	}

	/** The id to ask about: a card that lies on its back side is asked by its front. */
	static idOf(card) {
		return card.blueprintId.replace("_BACK", "");
	}

	show(card) {
		this.opener = document.activeElement;
		this.display(card, false);
	}

	/** keepPlace: another version of the card already shown; the keyboard stays in the list. */
	display(card, keepPlace) {
		const request = ++this.request;
		const dialog = this.dialog;
		this.arrange();

		if (this.page.loadState) {
			this.inspect(card, request);
			return;
		}
		if (!CardDetailsPanel.hasDetails(card)) {
			dialog.showCard(card);
			return;
		}
		const place = keepPlace ? dialog.detailsDiv.scrollTop() : 0;
		if (keepPlace)
			dialog.setCard(card);
		else
			dialog.showCard(card, $("<div>", { "class": "card-detail" }).text("Loading the card's details…"));

		const current = () => request === this.request && dialog.isOpen();
		this.page.load(card.blueprintId, (details) => {
			if (!current())
				return;
			dialog.setDetails(this.draw(card, details));
			dialog.detailsDiv.scrollTop(place);
			if (keepPlace)
				dialog.detailsDiv.find("button[aria-pressed=true]").focus();
		}, () => {
			if (current())
				dialog.setDetails($("<div>", { "class": "card-detail" }).text("The card's details could not be loaded. Please try again."));
		});
	}

	/** In a game: the text and what the server says about the card now, whichever comes first. */
	inspect(card, request) {
		const dialog = this.dialog;
		const hasText = CardDetailsPanel.hasDetails(card), state = $("<div>"), text = $("<div>");
		const waiting = $("<p>", { role: "status" }).text("Loading the card's details…");
		if (!hasText && !this.page.hasState(card)) {
			dialog.showCard(card);
			return;
		}
		const current = () => request === this.request && dialog.isOpen();
		dialog.showCard(card, $("<div>", { "class": "card-detail" }).append(waiting, text, state));
		if (hasText)
			this.page.load(CardDetailsPanel.idOf(card), (details) => {
				if (!current())
					return;
				waiting.remove();
				$("<h3>").text(details.title).appendTo(text);
				this.drawVersion(text, details);
				this.drawText(text, details, /_BACK/.test(card.bareBlueprint));
				this.drawReport(text, details);
				dialog.resize();
			}, () => waiting.remove());
		if (this.page.hasState(card))
			this.page.loadState(card, (html) => {
				if (current())
					waiting.remove();
				if (current() && html) {
					state.append($("<h4>").text("In this game"), $("<div>").html(html));
					dialog.resize();
				}
			});
	}

	/** The largest part of the window beside, above or below what must stay free; the whole window if nothing must. */
	static freeArea(width, height, rects) {
		const margin = 6, whole = { left: 0, top: 0, width: width, height: height };
		const boxes = rects.filter((r) => r.width > 0 && r.height > 0);
		if (boxes.length === 0)
			return whole;
		const left = Math.min(...boxes.map((r) => r.left)) - margin, top = Math.min(...boxes.map((r) => r.top)) - margin;
		const right = Math.max(...boxes.map((r) => r.right)) + margin, bottom = Math.max(...boxes.map((r) => r.bottom)) + margin;
		const best = [
			{ left: 0, top: 0, width: left, height: height },
			{ left: right, top: 0, width: width - right, height: height },
			{ left: 0, top: 0, width: width, height: top },
			{ left: 0, top: bottom, width: width, height: height - bottom }
		].map((a) => Object.assign(a, { room: Math.max(0, Math.min(a.width, 960)) * Math.max(0, Math.min(a.height, 700)) }))
			.reduce((a, b) => b.room > a.room ? b : a);
		// No room anywhere to read a card in: the question is a window over the whole page
		return best.width < 260 || best.height < 200 ? whole : { left: best.left, top: best.top, width: best.width, height: best.height };
	}

	/** The width of the screen as it is held: an iPhone tells the upright one sideways too. */
	static heldWidth(win) {
		const sides = [win.screen.width, win.screen.height || win.screen.width];
		return Math[win.innerWidth > win.innerHeight ? "max" : "min"](...sides);
	}

	/** A phone lays the page out wider than its screen and shrinks it: there the card and the words are made larger again. */
	arrange() {
		const dialog = this.dialog;
		const pageWidth = document.documentElement.clientWidth;
		const screenWidth = Math.min(pageWidth, onTouchDevice() ? CardDetailsPanel.heldWidth(window) : pageWidth);
		// A phone held sideways has no height to share: the card and its words take the whole window
		const low = window.innerHeight < 440;
		const area = this.page.keepClear && !low ? CardDetailsPanel.freeArea(pageWidth, window.innerHeight,
			this.page.keepClear().map((element) => element.getBoundingClientRect())) : null;
		const narrow = Math.min(screenWidth, area ? area.width : screenWidth) < (low ? 560 : CardDetailsPanel.StackWidth);
		const shrunk = screenWidth < CardDetailsPanel.StackWidth ? pageWidth / screenWidth : 1;
		dialog.area = area;
		dialog.infoDialog.toggleClass("card-info-placed", area !== null);
		dialog.infoDialog.css("max-height", "");
		dialog.stacked = narrow;
		dialog.infoDialog.toggleClass("card-info-stacked", narrow);
		dialog.infoDialog.dialog("widget")[0].style.setProperty("--page-shrunk", shrunk);
		if (shrunk > 1)
			dialog.currentLongSetting = CardDisplay.MaxTarget;
		if (!area)
			dialog.updateMaxBoundaries(pageWidth, window.innerHeight);
		else
			// Under each other the card takes at most half the height, so that its words are seen too
			dialog.updateMaxBoundaries(area.width, narrow ? area.height / 2 + 100 : area.height);
	}

	closed() {
		// The dialog closes and opens itself when it has to move; only a real close gives the keyboard back
		setTimeout(() => {
			if (!this.dialog.isOpen() && this.opener && this.opener.isConnected) {
				if ($(this.opener).is(".card, [data-card]"))
					this.opener.focus();
				this.opener = null;
			}
		}, 0);
	}

	draw(card, details) {
		const panel = $("<div>", { "class": "card-detail" });
		$("<h3>").text(details.title).appendTo(panel);
		this.drawVersion(panel, details);
		this.drawText(panel, details);
		this.drawAdd(panel, card, details);
		this.drawOther(panel, card);
		// The page of this card, card.html, for anybody
		$("<div>", { "class": "card-detail-link" }).append(copyLinkButton(CardDetailsPanel.address(details.id))).appendTo(panel);
		this.drawVersions(panel, details);
		this.drawFormats(panel, details);
		this.drawReport(panel, details);
		return panel;
	}

	static address(id) {
		return "card.html?card=" + encodeURIComponent(id);
	}

	/** page.feedback: where the Feedback form opens (feedbackButton.js); without it there is no button. */
	drawReport(panel, details) {
		if (this.page.feedback && window.Feedback)
			panel.append(Feedback.cardButton(this.page.feedback(), details.id, details.title));
	}

	drawVersion(panel, details) {
		const version = details.version;
		const line = $("<p>", { "class": "card-detail-played" }).appendTo(panel);
		$("<b>").text("GEMP plays: ").appendTo(line);
		const older = version.kind === "older";
		line.append(document.createTextNode(older ? CardDetailsPanel.nameOf(version) : "the current text"));
		if (older && version.source)
			$("<div>", { "class": "card-detail-note" }).text("From: " + version.source).appendTo(panel);
		const issuers = [];
		if (details.errata.includes("D"))
			issuers.push("Decipher");
		if (details.errata.includes("P"))
			issuers.push("the Players Committee");
		if (issuers.length > 0)
			$("<div>", { "class": "card-detail-note" }).text("This card has errata from " + issuers.join(" and ") + ".").appendTo(panel);
	}

	/** backFirst: the card lies on its back side, so the text in force comes first. */
	drawText(panel, details, backFirst) {
		const box = $("<div>", { "class": "card-detail-text" }).appendTo(panel);
		if (details.texts.length === 0)
			box.text("This card has no game text.");
		const texts = backFirst ? details.texts.filter((part) => part.back).concat(details.texts.filter((part) => !part.back)) : details.texts;
		texts.forEach((part) => {
			const line = $("<p>").appendTo(box);
			if (part.heading)
				$("<b>").text(part.heading + ": ").appendTo(line);
			line.append(document.createTextNode(part.text));
		});
	}

	drawAdd(panel, card, details) {
		if (!this.page.add || !this.page.canAdd())
			return;
		const row = $("<div>", { "class": "card-detail-add card-detail-main" }).appendTo(panel);
		const format = details.deckFormat;
		const refused = details.formats.length === 0 && !(format && format.legal) ? "This version is not legal in any format."
			: format && !format.legal ? "Not legal in " + format.name + ", the format chosen for this deck." : null;
		const button = $("<button>", { type: "button" }).text(this.page.addLabel()).appendTo(row);
		const said = $("<span>", { role: "status" }).appendTo(row);
		const taken = this.drawRemove(card, button, said);
		if (refused) {
			button.prop("disabled", true);
			said.text(refused);
			return;
		}
		let added = 0;
		button.click(() => {
			this.page.add(card);
			taken();
			added++;
			said.text(added === 1 ? "Added." : "Added " + added + ".");
			return false;
		});
	}

	/** The button that takes a copy out, where the page has one. The answer looks again whether there is a copy. */
	drawRemove(card, after, said) {
		const remove = this.page.remove ? this.page.remove(card) : null;
		if (!remove)
			return () => { };
		const button = $("<button>", { type: "button" }).text(remove.text).insertAfter(after);
		const look = () => { button.toggle(remove.count() > 0); };
		button.click(() => {
			remove.run();
			look();
			said.text(remove.count() === 0 ? "None left." : remove.count() + " left.");
			return false;
		});
		look();
		return look;
	}

	drawOther(panel, card) {
		[].concat(this.page.other ? this.page.other(card) : []).filter(Boolean).forEach((other) => this.drawOneOther(panel, other));
	}

	drawOneOther(panel, other) {
		const row = $("<div>", { "class": "card-detail-add" }).appendTo(panel);
		const button = $("<button>", { type: "button" }).text(other.text).appendTo(row);
		const said = $("<span>", { role: "status" }).appendTo(row);
		button.click(() => {
			button.prop("disabled", !other.run());
			said.text(other.said);
			return false;
		});
	}

	drawVersions(panel, details) {
		$("<h4>").text("Versions of this card").appendTo(panel);
		const list = $("<ul>", { "class": "card-detail-versions" }).appendTo(panel);
		details.versions.forEach((version) => {
			const card = CardDetailsPanel.cardOf(version);
			const shown = version.id === details.id;
			const row = $("<li>").appendTo(list);
			$("<button>", { type: "button", "aria-pressed": String(shown) }).text(CardDetailsPanel.nameOf(version))
				.appendTo(row).click(() => {
					if (!shown)
						this.display(card, true);
					return false;
				});
			if (card.hasWikiInfo())
				$("<a>", { href: card.getWikiLink(), target: "_blank", rel: "noopener", "aria-label": "Wiki page: " + CardDetailsPanel.nameOf(version) })
					.text("Wiki").appendTo(row);
		});
		if (details.versions.length === 1)
			$("<div>", { "class": "card-detail-note" }).text("GEMP has no other version of this card.").appendTo(panel);
	}

	drawFormats(panel, details) {
		const formats = details.formats;
		$("<h4>").text(formats.length === 0 ? "Not legal in any format" : "Legal in " + formats.length + (formats.length === 1 ? " format" : " formats")).appendTo(panel);
		const list = $("<ul>", { "class": "card-detail-formats" }).appendTo(panel);
		formats.forEach((format) => $("<li>").text(format.name + (format.playedText ? " (plays: " + format.playedText + ")" : "")).appendTo(list));
	}

	static cardOf(version) {
		const card = new Card(version.id, version.testingText, version.backSideTestingText, version.horizontal, "card", "collection", "player");
		card.cardTitle = version.title;
		return card;
	}

	/** "Decipher errata 1 [D-E1], 1 Nov 1998"; for the current text the date is the latest day it can have come into use. */
	static nameOf(version) {
		const coded = version.code && version.code !== version.label && version.code !== "Printed";
		const date = version.date ? CardDetailsPanel.dateOf(version.date) : null;
		return version.label + (coded ? " [" + version.code + "]" : "") + (date ? ", " + (version.kind === "current" ? "since " + date + " or earlier" : date) : "");
	}

	/** The first of a month stands for a month whose day is not known. */
	static dateOf(iso) {
		const [year, month, day] = iso.split("-").map(Number);
		return (day === 1 ? "" : day + " ") + CardDetailsPanel.Months[month - 1] + " " + year;
	}
}
