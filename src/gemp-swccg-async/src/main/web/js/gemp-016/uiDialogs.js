/*
 * The windows of jQuery UI 1.13 keep the manners that those of 1.8 had on the pages beside the hall. Loaded right after
 * jQuery UI, before any window is made.
 */
(function ($) {
    // Whether a closed window gives the keyboard back to what had it before. Not in a game, where a new question must not
    // press what was used before it: game.html switches it off.
    $.ui.dialog.prototype.options.giveBack = true;
    // The title is written as HTML, as the server's questions are: only for what the server wrote, never for what a player typed
    $.ui.dialog.prototype.options.titleHtml = false;

    $.widget("ui.dialog", $.ui.dialog, {
        // A new size leaves the window where it is: the player may have moved it, or holds the slider that makes it larger
        _setOptions: function (options) {
            this._sizeOnly = !("position" in options);
            this._super(options);
            this._sizeOnly = false;
        },

        _position: function () {
            if (!this._sizeOnly)
                this._super();
        },

        // The height asked for is the room inside the window's own edge
        _size: function () {
            var options = this.options, asked = {height: options.height, minHeight: options.minHeight}, edge = this.uiDialog.outerHeight() - this.uiDialog.height();
            if (typeof asked.height === "number")
                options.height += edge;
            options.minHeight += edge;
            var highest = this.element[0].style.maxHeight;
            this._super();
            options.height = asked.height;
            options.minHeight = asked.minHeight;
            if (typeof options.maxHeight !== "number")
                this.element[0].style.maxHeight = highest;    // or a max-height of the style sheet would not count
        },

        _title: function (title) {
            if (this.options.titleHtml && this.options.title)
                title.html(this.options.title);
            else
                this._super(title);
        },

        // A window without a field or a button of its own takes the keyboard itself, not its cross: Enter or the space
        // bar must not close it by accident
        _focusTabbable: function () {
            var own = this.element.add(this.uiDialogButtonPane).find(":tabbable, [autofocus]");
            if (this._focusedElement || own.length > 0)
                this._super();
            else
                this.uiDialog.trigger("focus");
        },

        // The Tab key goes around only in a window that locks the page
        _createWrapper: function () {
            this._super();
            this._off(this.uiDialog, "keydown");
            this._on(this.uiDialog, {keydown: function (event) {
                if (event.isDefaultPrevented())
                    return;
                if (event.keyCode === $.ui.keyCode.ESCAPE && this.options.closeOnEscape) {
                    event.preventDefault();
                    this.close(event);
                } else if (event.keyCode === $.ui.keyCode.TAB && this.options.modal) {
                    var stops = this.uiDialog.find(":tabbable"), end = event.shiftKey ? stops[0] : stops[stops.length - 1];
                    if (event.target === end || event.target === this.uiDialog[0]) {
                        event.preventDefault();
                        stops.eq(event.shiftKey ? -1 : 0).trigger("focus");
                    }
                }
            }});
        },

        close: function (event) {
            if (this._isOpen && !this.options.giveBack)
                this.opener = $();
            return this._super(event);
        }
    });
})(jQuery);
