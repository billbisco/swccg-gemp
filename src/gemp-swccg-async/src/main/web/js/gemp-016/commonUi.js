var dialogsSized = new Array();

function openSizeDialog(dialog) {
    var sizedDialog = function () {
        for (var i = 0; i < dialogsSized.length; i++)
            if (dialogsSized[i] == dialog)
                return true;
        return false;
    };

    if (!sizedDialog(dialog)) {
        var windowWidth = $(window).width();
        var windowHeight = $(window).height();

        var dialogWidth = windowWidth * 0.8;
        var dialogHeight = windowHeight * 0.8;

        dialogsSized.push(dialog);
        dialog.dialog({width:dialogWidth, height:dialogHeight});
    }
    dialog.dialog("open");
}


// ==== Shared table and time helpers (ported from PlayersCouncil/gemp-lotr commonUi.js) ====

/**
 * Builds a <table> from data, escaping every value.
 *
 *   renderTable(columns, rows, {sortable, emptyText, className, sort: {key, dir}})  -> jQuery <table>
 *
 * columns: [{key, title, render, sortValue, sortable, className, headerTitle}]
 *   key        property of each row shown when there is no render function
 *   render     function (row, rowIndex) returning a string (inserted as text, so escaped), a DOM node or a jQuery
 *              object (inserted as is: build it with .text()/.attr()); null/undefined shows as empty
 *   sortValue  function (row) giving the value to sort on (default: row[key]); numbers sort numerically,
 *              strings ignoring case with numbers inside them in numeric order; empty values always sort last
 *   sortable   per-column override of options.sortable
 * options.sortable  headers become buttons that sort ascending, then descending (aria-sort on the <th>)
 * options.emptyText shown in a single full-width row when there are no rows (default "Nothing to show.")
 * options.sort      initial sort, e.g. {key: "count", dir: "desc"}
 */
function renderTable(columns, rows, options) {
    options = options || {};
    columns = columns || [];
    rows = (rows || []).slice();
    var table = $("<table class='gemp-table'></table>");
    if (options.className)
        table.addClass(options.className);
    var sortState = options.sort ? {key: options.sort.key, dir: options.sort.dir == "desc" ? "desc" : "asc"} : null;

    var isSortable = function (column) {
        return column.sortable !== undefined ? !!column.sortable : !!options.sortable;
    };
    var valueOf = function (column, row) {
        if (column.sortValue)
            return column.sortValue(row);
        return row == null ? null : row[column.key];
    };
    var compareValues = function (a, b) {
        var aEmpty = a === null || a === undefined || a === "" || (typeof a == "number" && isNaN(a));
        var bEmpty = b === null || b === undefined || b === "" || (typeof b == "number" && isNaN(b));
        if (aEmpty || bEmpty)
            return aEmpty === bEmpty ? 0 : (aEmpty ? 1 : -1);
        if (typeof a == "number" && typeof b == "number")
            return a - b;
        return String(a).localeCompare(String(b), undefined, {numeric: true, sensitivity: "base"});
    };

    var thead = $("<thead></thead>");
    var headRow = $("<tr></tr>");
    var tbody = $("<tbody></tbody>");
    thead.append(headRow);
    table.append(thead).append(tbody);

    var headers = [];
    $.each(columns, function (index, column) {
        var th = $("<th scope='col'></th>");
        if (column.className)
            th.addClass(column.className);
        if (column.headerTitle)
            th.attr("title", column.headerTitle);
        var title = column.title == null ? "" : String(column.title);
        if (isSortable(column)) {
            var button = $("<button type='button' class='gemp-table-sort'></button>").text(title)
                .append("<span class='gemp-table-sort-mark' aria-hidden='true'></span>");
            button.on("click", function () {
                var dir = sortState && sortState.key === column.key && sortState.dir === "asc" ? "desc" : "asc";
                sortState = {key: column.key, dir: dir};
                fillBody();
            });
            th.append(button);
        } else {
            th.text(title);
        }
        headers.push(th);
        headRow.append(th);
    });

    var fillBody = function () {
        tbody.empty();
        var shown = rows;
        if (sortState) {
            var sortColumn = null;
            $.each(columns, function (i, c) { if (c.key === sortState.key) sortColumn = c; });
            if (sortColumn) {
                var sign = sortState.dir === "desc" ? -1 : 1;
                shown = rows.slice().sort(function (a, b) {
                    var va = valueOf(sortColumn, a), vb = valueOf(sortColumn, b);
                    var result = compareValues(va, vb);
                    // empty values stay last whatever the direction
                    var aEmpty = va === null || va === undefined || va === "";
                    var bEmpty = vb === null || vb === undefined || vb === "";
                    if (aEmpty !== bEmpty)
                        return result;
                    return sign * result;
                });
            }
        }
        $.each(columns, function (i, column) {
            var th = headers[i];
            if (!isSortable(column))
                return;
            var mark = th.find(".gemp-table-sort-mark");
            if (sortState && sortState.key === column.key) {
                th.attr("aria-sort", sortState.dir === "asc" ? "ascending" : "descending");
                mark.text(sortState.dir === "asc" ? " ▲" : " ▼");
            } else {
                th.attr("aria-sort", "none");
                mark.text("");
            }
        });

        if (shown.length === 0) {
            var emptyCell = $("<td class='gemp-table-empty'></td>").attr("colspan", Math.max(1, columns.length))
                .text(options.emptyText == null ? "Nothing to show." : String(options.emptyText));
            tbody.append($("<tr></tr>").append(emptyCell));
            return;
        }
        $.each(shown, function (rowIndex, row) {
            var tr = $("<tr></tr>");
            if (options.rowClass) {
                var rowClass = options.rowClass(row);
                if (rowClass)
                    tr.addClass(rowClass);
            }
            $.each(columns, function (i, column) {
                var td = $("<td></td>");
                if (column.className)
                    td.addClass(column.className);
                var value = column.render ? column.render(row, rowIndex) : (row == null ? null : row[column.key]);
                if (value === null || value === undefined)
                    td.text("");
                else if (value instanceof $ || (value && value.nodeType))
                    td.append(value);
                else
                    td.text(String(value));
                tr.append(td);
            });
            tbody.append(tr);
        });
    };
    fillBody();
    return table;
}

/**
 * Formats a moment given in epoch milliseconds for display in the viewer's own time zone.
 *   formatTime(ms)                     -> "2026-09-24 14:05" (local)
 *   formatTime(ms, {relative: true})   -> "just now", "12 minutes ago", "in 3 hours", "yesterday"; beyond a week
 *                                         the absolute local date and time instead
 *   options.now   the "now" to compare with (epoch ms; default the current time)
 *   options.date  true = the date only
 * Returns "" for a missing or invalid value.
 */
function formatTime(epochMs, options) {
    options = options || {};
    var ms = typeof epochMs == "string" ? parseInt(epochMs, 10) : epochMs;
    if (ms === null || ms === undefined || typeof ms != "number" || isNaN(ms))
        return "";
    var date = new Date(ms);
    if (isNaN(date.getTime()))
        return "";

    if (options.relative) {
        var now = options.now != null ? options.now : Date.now();
        var diffSeconds = Math.round((ms - now) / 1000);
        var abs = Math.abs(diffSeconds);
        if (abs < 45)
            return "just now";
        var units = [["minute", 60, 3600], ["hour", 3600, 86400], ["day", 86400, 7 * 86400]];
        for (var i = 0; i < units.length; i++) {
            if (abs < units[i][2]) {
                var amount = Math.round(diffSeconds / units[i][1]);
                if (amount === 0)
                    amount = diffSeconds < 0 ? -1 : 1;
                return formatTime.relativeText(amount, units[i][0]);
            }
        }
    }

    var two = function (n) { return (n < 10 ? "0" : "") + n; };
    var text = date.getFullYear() + "-" + two(date.getMonth() + 1) + "-" + two(date.getDate());
    if (!options.date)
        text += " " + two(date.getHours()) + ":" + two(date.getMinutes());
    return text;
}

formatTime.relativeText = function (amount, unit) {
    try {
        if (typeof Intl !== "undefined" && Intl.RelativeTimeFormat)
            return new Intl.RelativeTimeFormat("en", {numeric: "auto"}).format(amount, unit);
    } catch (e) {
        // fall through to the plain English version
    }
    var n = Math.abs(amount);
    var words = n + " " + unit + (n == 1 ? "" : "s");
    return amount < 0 ? words + " ago" : "in " + words;
};

/** A length of time in milliseconds as "45 s", "12 min" or "1 h 05 min"; "" for a missing or negative value. */
function formatDuration(ms) {
    if (ms === null || ms === undefined || isNaN(ms) || ms < 0)
        return "";
    var seconds = Math.round(ms / 1000);
    if (seconds < 60)
        return seconds + " s";
    var minutes = Math.round(seconds / 60);
    if (minutes < 60)
        return minutes + " min";
    var hours = Math.floor(minutes / 60);
    var rest = minutes % 60;
    return hours + " h " + (rest < 10 ? "0" : "") + rest + " min";
}

/**
 * The windows of jQuery UI 1.13 keep the manners that those of 1.8 had, for the pages beside the hall. Called before a page
 * makes its first window. giveBack false: a closed window does not give the keyboard back to what had it before.
 */
function dialogManners(giveBack) {
    // Whether a closed window gives the keyboard back to what had it before. Not in a game, where a new question must not
    // press what was used before it.
    $.ui.dialog.prototype.options.giveBack = giveBack !== false;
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
}
