class CardInfoDialog {
	infoDialog = null;

	outerDiv = null;
	zoomSlider = null;
	imageDiv = null;
	detailsDiv = null;
	hasDetails = false;
	footerDiv = null;
	hasFooter = false;
	stacked = false;

	cardDisplay = null;

	maxHeight = null;
	maxWidth = null;

	card = null;

	sliding = false;
	zoomedForLarge = false;
	currentLongSetting = CardDisplay.MinTarget;
	curretnShortSetting = CardDisplay.MinTarget * CardDisplay.TargetVertRatio;

	static DetailsWidth = 400;
	static DialogPadding = 25;
	static FooterHeight = 28;
	//Any narrower than this and the title wraps
	static MinWidth = 175;

	static SliderCookieName = "card-info-dialog-slider-last-value";

	constructor(maxWidth, maxHeight) {
		var that = this;

		this.infoDialog = $("<div></div>")
			.dialog({
				autoOpen: false,
				closeOnEscape: true,
				resizable: false,
				title: "Card Information"
			});

		this.outerDiv = $("<div>", {
			id: "card-info-outer"
		}).css({
			display: "flex",
			"flex-direction": "column",
			position: "relative",
			width: "100%",
			height: "100%"
		}).appendTo(this.infoDialog);

		// Defaults to 0.5 (i.e. half of the remastered size, just a hair over the default image size)
		let sliderCookie = loadFromCookie(CardInfoDialog.SliderCookieName, 0.5);

		this.zoomSlider = $("<div>", {
			id: "card-info-slider",
			title: "Card Size"
		}).css({
			"flex-grow": "0"
		}).slider({
			value: sliderCookie,
			min: 0.4,
			max: 1,
			range: "min",
			animate: true,
			step: 0.1,
			disabled:false,
			slide:function (event, ui) {
				that.updateCurrentZoom(ui.value, true);
			},
			start:function(event, ui) {
				that.sliding = true;
			},
			stop:function(event, ui) {
				setTimeout(function() {
					that.sliding = false;
				  }, 1);
				
			}
		}).appendTo(this.outerDiv);

		if(onTouchDevice()) {
			this.zoomSlider.css({
				display: "none"
			});
		}

		this.updateCurrentZoom(sliderCookie);

		var inner = $("<div>", {
			id: "card-info-inner"
		}).css({
			display: "flex",
			"flex-direction": "row",
			"flex-grow": "1"
		}).appendTo(this.outerDiv);

		this.imageDiv = $("<div>", {
			id: "card-image-content"
		}).css({
			"flex-grow": "0"
		}).appendTo(inner);

		this.cardDisplay = new CardDisplay();
		this.cardDisplay.appendTo(this.imageDiv);

		this.detailsDiv = $("<div>", {
			id: "cardEffects"
		}).css({
			"flex-grow": "1",
			padding: 20
		}).appendTo(inner);

		this.footerDiv = $("<div>", {
			class: "card-info-footer"
		}).css({
			"flex-grow": "0",
			padding: 5,
			"text-align": "center"
		}).appendTo(this.outerDiv);

		var swipeOptions = {
			threshold: 20,
			swipeUp: function (event) {
				that.infoDialog.prop({ scrollTop: that.infoDialog.prop("scrollHeight") });
				return false;
			},
			swipeDown: function (event) {
				that.infoDialog.prop({ scrollTop: 0 });
				return false;
			}
		};
		this.infoDialog.swipe(swipeOptions);

		this.updateMaxBoundaries(maxWidth, maxHeight);
	}

	updateCurrentZoom(long, triggerResize) {
		if(!long) {
			this.zoomSlider.trigger("slidechange");
			return;
		}
		// long should be a value between 0.1 and 1.0
		//console.log(long);
		if(!this.zoomedForLarge)
			saveToCookie(CardInfoDialog.SliderCookieName, "" + long);
		this.currentLongSetting = long * CardDisplay.MaxTarget;
		this.currentShortSetting = this.currentLongSetting * CardDisplay.TargetVertRatio;
		if(triggerResize) {
			this.resize();
		}
	}

	/** On a phone the details stand under the card: beside it there is no room for both. Only the new table asks for this. */
	stack(on) {
		this.stacked = on;
		this.infoDialog.toggleClass("card-info-stacked", on);
		this.updateMaxBoundaries(window.innerWidth, window.innerHeight);
	}

	updateMaxBoundaries(width, height) {
		this.maxWidth = this.stacked ? width - CardInfoDialog.DialogPadding * 2 : width - CardInfoDialog.DetailsWidth - CardInfoDialog.DialogPadding;

		this.maxHeight = height - (CardInfoDialog.DialogPadding * 3);

		this.resize();
	}

	resize() {
		if(!this.card)
			return;

		let maxLong = Math.min(this.maxHeight, this.maxWidth, this.currentLongSetting);
		let maxShort = Math.min(this.maxHeight, this.maxWidth, this.currentShortSetting);

		//We have to compensate for horizontal cards vertically rotated on the lost pile.
		// Hidden face-down cards preview as vertical so orientation is not leaked.
		let horizontal = (this.card.previewAsHorizontal) ? this.card.previewAsHorizontal() : this.card.blueprintHorizontal;

		if(horizontal) {
			this.cardDisplay.resize(horizontal, maxLong, maxLong);
		}
		else {
			this.cardDisplay.resize(horizontal, maxLong, maxLong);
		}

		if(this.stacked) {
			// newTable.css gives it the width of the screen and its place
			this.infoDialog.dialog({ width: this.maxWidth, height: "auto" });
			return;
		}

		let width = this.cardDisplay.width() + CardInfoDialog.DialogPadding + (this.hasDetails ? CardInfoDialog.DetailsWidth : 0)
		width = Math.max(width, CardInfoDialog.MinWidth);

		let height = this.cardDisplay.height() + (CardInfoDialog.DialogPadding * 2) + (this.hasFooter ? CardInfoDialog.FooterHeight : 0);
		//height = Math.min(height, maxLong);

		this.infoDialog.dialog({ 
			width: width, 
			height: height  
		});

		let rect = this.infoDialog[0].getBoundingClientRect();

		//The dialog open event does some black magic to keep the dialog
		// on-screen, and who knows how to replicate it.  We'll just
		// toggle the dialog closed/open to invoke that magic if our edges
		// are out of bounds.
		if(rect.top + height + 10 > this.maxHeight ||
			rect.left + width + 10 > this.maxWidth
		) {
			this.infoDialog.dialog("close");
			this.open();
		}
	}

	setDetails(html) {
		this.detailsDiv.html(html);
		this.detailsDiv.css({
			padding: 20
		});
		this.hasDetails = true;
	}

	setFooter() {
		if (this.card && this.card.hasWikiInfo()) {
			// Set the address as an attribute. Pasted into HTML, an apostrophe in it would cut the link short.
			this.footerDiv.empty().append($("<div>").append(
				$("<a>").attr({ href: this.card.getWikiLink(), target: "_blank", rel: "noopener" }).text("Go to Wiki Page")));
			this.footerDiv.show();
			this.hasFooter = true;
		} else {
			this.footerDiv.html("");
			this.footerDiv.hide();
			this.hasFooter = false;
		}
	}

	isOpen() {
		return this.infoDialog.dialog("isOpen");
	}

	open() {
		this.infoDialog.dialog("open");
	}

	mouseUp() {
		if(!this.sliding) {
			this.close();
		}
	}

	close() {
		this.infoDialog.dialog("close");
		this.clearImage();
		this.clearDetails();
	}

	clearImage() {
		this.cardDisplay.clear();
	}

	clearDetails() {
		this.setDetails("");
		this.detailsDiv.css({
			padding: 0
		});
		this.hasDetails = false;
	}

	/** A large card opens as large as the window allows; the slider still makes it smaller. Other cards keep the chosen size. */
	zoomFor(card) {
		const large = card.large === true;
		if(large === this.zoomedForLarge)
			return;
		this.zoomedForLarge = large;
		const long = large ? 1 : loadFromCookie(CardInfoDialog.SliderCookieName, 0.5);
		this.zoomSlider.slider("value", long);
		this.currentLongSetting = long * CardDisplay.MaxTarget;
		this.currentShortSetting = this.currentLongSetting * CardDisplay.TargetVertRatio;
	}

	setCard(card) {
		this.card = card;
		this.zoomFor(card);
		this.setFooter();

		this.cardDisplay.reloadFromCard(card, this.maxWidth, this.maxHeight);

		if (card.inverted == true) {
			this.cardDisplay.setInvert(true);
		}

		this.cardDisplay.addInvertClick();

		this.updateCurrentZoom();
		this.resize();
	}

	showCard(card, details) {
		if(details) {
			this.setDetails(details);
		}
		else {
			this.clearDetails();
		}
		this.setCard(card);
		
		this.open();
	}
}