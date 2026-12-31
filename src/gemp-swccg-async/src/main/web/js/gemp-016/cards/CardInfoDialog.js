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
	// Where the dialog has to stay, {left, top, width, height}; null: anywhere in the window
	area = null;

	cardDisplay = null;

	// The words beside the card take this much of the window; 0 on a page that shows the picture only
	detailsRoom = CardInfoDialog.DetailsWidth;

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
				$(ui.handle).attr("aria-valuenow", Math.round(ui.value * 100));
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
		this.zoomSlider.find(".ui-slider-handle").attr({role: "slider", "aria-label": "Card size", "aria-valuemin": 40, "aria-valuemax": 100, "aria-valuenow": Math.round(sliderCookie * 100)});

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
		}).css(Card.WikiFooterCss).appendTo(this.outerDiv);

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
		this.maxWidth = this.stacked ? width - CardInfoDialog.DialogPadding * 2 : width - this.detailsRoom - CardInfoDialog.DialogPadding;

		// Title bar, slider and the line under the card
		this.maxHeight = height - (CardInfoDialog.DialogPadding * 3) - CardInfoDialog.FooterHeight;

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

		if(this.area) {
			this.resizeInArea();
			return;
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
		// A closed one stays closed: turning a phone or its keyboard changes
		// the size of the page, and that must not bring the last card back.
		if(this.isOpen() && (rect.top + height + 10 > this.maxHeight ||
			rect.left + width + 10 > this.maxWidth
		)) {
			this.infoDialog.dialog("close");
			this.open();
		}
	}

	/** As resize, in a part of the window: in its middle, and never outside it. */
	resizeInArea() {
		const area = this.area, widget = this.infoDialog.dialog("widget");
		const wanted = this.cardDisplay.width() + CardInfoDialog.DialogPadding * 2 + (this.hasDetails ? CardInfoDialog.DetailsWidth : 0);
		const room = area.width - (widget.outerWidth() - widget.width());
		const width = this.stacked ? room : Math.min(room, Math.max(wanted, CardInfoDialog.MinWidth));
		const height = this.cardDisplay.height() + CardInfoDialog.DialogPadding * 2 + CardInfoDialog.FooterHeight;
		this.infoDialog.dialog({ width: width, height: this.stacked ? "auto" : height });
		if(this.stacked)
			this.infoDialog.css("max-height", area.height - (widget.outerHeight() - this.infoDialog.height()));
		widget.css({
			position: "fixed",
			left: area.left + Math.max(0, (area.width - widget.outerWidth()) / 2),
			top: area.top + Math.max(0, (area.height - widget.outerHeight()) / 2)
		});
	}

	setDetails(html) {
		this.detailsDiv.html(html);
		this.detailsDiv.css({
			padding: 20
		});
		this.hasDetails = true;
	}

	setFooter() {
		const wiki = this.card ? this.card.createWikiFooter() : null;
		if (wiki) {
			this.footerDiv.empty().append(wiki);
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
		if(this.area && this.card)
			this.resizeInArea();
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