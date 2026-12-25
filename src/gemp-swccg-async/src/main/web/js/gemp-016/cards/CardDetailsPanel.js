/*
	What stands beside the large picture of a card: which of its texts GEMP plays, the formats it is legal in, and its other
	versions, each with its wiki page. Pressing a version shows that version. Works in any page with a CardInfoDialog;
	the page says how to load the details and, if cards can be added there, how to add one:

	load(blueprintId, callback, failed), canAdd(), addLabel(), add(card)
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

	show(card) {
		this.opener = document.activeElement;
		this.display(card, false);
	}

	/** keepPlace: another version of the card already shown; the keyboard stays in the list. */
	display(card, keepPlace) {
		const request = ++this.request;
		const dialog = this.dialog;
		this.arrange();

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

	/** A phone lays the page out wider than its screen and shrinks it: there the card and the words are made larger again. */
	arrange() {
		const dialog = this.dialog;
		const pageWidth = document.documentElement.clientWidth;
		const screenWidth = Math.min(pageWidth, onTouchDevice() ? window.screen.width : pageWidth);
		const narrow = screenWidth < CardDetailsPanel.StackWidth;
		const shrunk = narrow ? pageWidth / screenWidth : 1;
		dialog.stacked = narrow;
		dialog.infoDialog.toggleClass("card-info-stacked", narrow);
		dialog.infoDialog.dialog("widget")[0].style.setProperty("--page-shrunk", shrunk);
		if (shrunk > 1)
			dialog.currentLongSetting = CardDisplay.MaxTarget;
		dialog.updateMaxBoundaries(pageWidth, window.innerHeight);
	}

	closed() {
		// The dialog closes and opens itself when it has to move; only a real close gives the keyboard back
		setTimeout(() => {
			if (!this.dialog.isOpen() && this.opener && this.opener.isConnected) {
				if ($(this.opener).is(".card"))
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
		this.drawVersions(panel, details);
		this.drawFormats(panel, details);
		return panel;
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

	drawText(panel, details) {
		const box = $("<div>", { "class": "card-detail-text" }).appendTo(panel);
		if (details.texts.length === 0)
			box.text("This card has no game text.");
		details.texts.forEach((part) => {
			const line = $("<p>").appendTo(box);
			if (part.heading)
				$("<b>").text(part.heading + ": ").appendTo(line);
			line.append(document.createTextNode(part.text));
		});
	}

	drawAdd(panel, card, details) {
		if (!this.page.add || !this.page.canAdd())
			return;
		const row = $("<div>", { "class": "card-detail-add" }).appendTo(panel);
		const format = details.deckFormat;
		const refused = details.formats.length === 0 && !(format && format.legal) ? "This version is not legal in any format."
			: format && !format.legal ? "Not legal in " + format.name + ", the format chosen for this deck." : null;
		const button = $("<button>", { type: "button" }).text(this.page.addLabel()).appendTo(row);
		const said = $("<span>", { role: "status" }).appendTo(row);
		if (refused) {
			button.prop("disabled", true);
			said.text(refused);
			return;
		}
		let added = 0;
		button.click(() => {
			this.page.add(card);
			added++;
			said.text(added === 1 ? "Added." : "Added " + added + ".");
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
