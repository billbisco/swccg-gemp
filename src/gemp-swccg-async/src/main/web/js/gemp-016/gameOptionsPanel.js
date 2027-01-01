/* The Play form's optional rules share its dialog, without moving its main column (#778). */
var GameOptionsPanel = Class.extend({
    init: function (form, mainPanel, overlay) {
        this.form = form;
        this.overlay = overlay;
        this.workspace = $("<div class='play-options-workspace' role='dialog' aria-modal='true' aria-label='Create Table'></div>");
        mainPanel.removeAttr("role aria-modal aria-label").wrap(this.workspace);
        this.workspace = mainPanel.parent();
        this.trigger = $("<button type='button' class='play-options-trigger' aria-controls='play-game-options' aria-expanded='false'><span>Game options <small>(optional)</small><span class='play-options-status'></span></span><span aria-hidden='true'>▸</span></button>");
        this.summary = $("<div class='play-options-summary' aria-live='polite'></div>");
        this.panel = $("<section id='play-game-options' class='play-flow-panel play-options-panel' aria-labelledby='play-options-title' hidden><div class='play-options-header'><h2 id='play-options-title'>Game options</h2><button type='button' class='play-close-button' aria-label='Close game options'>×</button></div><div class='play-options-body'><p>Closing this panel keeps your choices. An option without a yellow line is as the format has it.</p><div class='play-options-error' role='alert' hidden></div></div></section>");
        this.panel.find(".play-options-body").append(form.container);
        this.workspace.append(this.panel);
        // what changed the options is said beside the button, so that it is seen while the panel is closed
        form.noticeElsewhere = true;
        this.trigger.after(form.noticeBox);
        this.summary.on("click", "button", function () {
            that.show(true);
            form.focusOption($(this).attr("data-option"));
        });
        var that = this;
        this.trigger.on("click", function () { that.show(!that.isOpen()); });
        this.panel.find(".play-options-header button").on("click", function () { that.show(false, true); });
        this.workspace.on("keydown", function (event) {
            if (event.key === "Escape" && that.isOpen()) {
                event.stopPropagation();
                event.preventDefault();
                that.show(false, true);
            }
        });
        form.container.on("gameoptionschange", function () { that.render(); });
        this.render();
    },

    activate: function (active) {
        this.workspace.toggleClass("play-options-active", active);
        this.overlay.toggleClass("play-flow-options", active);
        this.show(false);
    },

    isOpen: function () { return !this.panel.prop("hidden"); },

    show: function (open, returnFocus) {
        this.panel.prop("hidden", !open);
        this.trigger.attr("aria-expanded", String(open));
        if (returnFocus)
            this.trigger.trigger("focus");
        else if (open && window.matchMedia("(max-width:1080px)").matches)
            this.panel[0].scrollIntoView({block: "start"});
    },

    render: function () {
        var values = this.form.values(), that = this;
        // the number of players is chosen in the main form, not in this panel
        var keys = Object.keys(values).filter(function (id) { return that.form.rows[id].option.kind !== "MODE"; });
        this.trigger.find(".play-options-status").text(keys.length
            ? keys.length + " custom " + (keys.length === 1 ? "option" : "options") + " active" + this.origins(keys)
            : "Using format defaults");
        this.summary.empty();
        $.each(keys, function (_, id) {
            that.summary.append($("<button type='button' class='game-option-chip' title='Go to this option'></button>").text(that.form.valueText(id)).attr("data-option", id));
        });
        if (this.form.validate() == null)
            this.panel.find(".play-options-error").prop("hidden", true);
    },

    /** ": 2 from your saved settings, 1 changed for this table", so that a saved setting is no surprise. */
    origins: function (keys) {
        var that = this, counts = {}, texts = [];
        $.each(keys, function (_, id) {
            var text = that.form.origin(id).text;
            text = text.charAt(0).toLowerCase() + text.slice(1);
            if (!counts[text]) texts.push(text);
            counts[text] = (counts[text] || 0) + 1;
        });
        return texts.length === 1 ? ", " + texts[0] : ": " + $.map(texts, function (text) { return counts[text] + " " + text; }).join(", ");
    },

    showValidation: function (message) {
        this.show(true);
        this.panel.find(".play-options-error").text(message).prop("hidden", false);
        this.form.showInvalid();
    }
});
