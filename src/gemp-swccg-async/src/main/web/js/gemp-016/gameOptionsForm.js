/*
 * Game options form (swccg-guild/work#114/#116).
 *
 * The hall sends the option registry as <gameOption> elements (id, kind, type, label, help, scopes, <choice>s) and, on
 * each <format>, the format's availability, default and range per option (opt-<id>-available, -default, -defaultLabel,
 * -min, -max). This builds one row per option from that, so a new option on the server appears here with no client
 * change. Picking a format fills the rows with its defaults (#120); only values that differ are sent.
 *
 * A form made with a {@code saveKey} (the Play form, Create Tournament) also offers "Save as my settings for this
 * format" and "Reset to format defaults" (#120). Saved settings are kept in this browser, per account and per format,
 * and come back whenever that format is picked.
 *
 * Options whose labels start with the same area ("Deck: size", "Deck: 420") are in one group that opens and closes; the
 * closed group names its options and says how many are changed. An area with one option is a plain row.
 */
var GameOptionsForm = Class.extend({
    options: null,      // [{id, kind, type, label, help, scopes:[], choices:[{value,label,shortLabel}]}]
    rows: null,         // id -> {row, input, note, option}
    container: null,
    scope: "CASUAL",
    locked: false,
    onChange: null,
    remember: null,     // id -> true for options whose last value is kept in a cookie (timer)
    saveKey: null,      // "play" / "tournament": offer saved settings per format (#120)
    userName: null,     // function returning the signed-in account name

    init: function (container, onChange, settings) {
        this.container = container;
        this.onChange = onChange;
        this.options = [];
        this.rows = {};
        this.remember = {timer: true};
        this.origins = {};      // id -> {from: "saved" / "last" / "preset", value}: where a value came from
        this.saveKey = settings && settings.saveKey ? settings.saveKey : null;
        this.userName = settings && settings.userName ? settings.userName : null;
        this.accountStore = settings && settings.accountStore ? settings.accountStore : null;
        this.formatSelect = settings && settings.formatSelect ? settings.formatSelect : null;
        this.hasCustomPool = settings && settings.hasCustomPool ? settings.hasCustomPool : function () { return false; };
        this.presets = [];
        this.groups = [];       // {name, box, summary, ids}
        this.open = {};         // name of a group -> the player opened or closed it
        this.noticeBox = $("<div class='game-options-notice' role='status'></div>").hide();
    },

    formatCode: function () {
        return this.formatOption != null && this.formatOption.length ? this.formatOption.attr("value") : null;
    },

    // ---- saved settings (#120): localStorage, guarded, per account and format ----
    storageKey: function () {
        var code = this.formatOption != null && this.formatOption.length ? this.formatOption.attr("value") : null;
        if (!this.saveKey || !code)
            return null;
        var user = "";
        try { user = this.userName ? (this.userName() || "") : ""; } catch (e) { }
        return "gemp-game-options:" + this.saveKey + ":" + user + ":" + code;
    },

    loadLocal: function () {
        var key = this.storageKey();
        if (key == null)
            return null;
        try {
            var raw = window.localStorage ? window.localStorage.getItem(key) : null;
            var parsed = raw ? JSON.parse(raw) : null;
            return parsed && typeof parsed === "object" ? parsed : null;
        } catch (e) {
            return null;
        }
    },

    storeLocal: function (values) {
        var key = this.storageKey();
        if (key == null)
            return false;
        try {
            if (values == null)
                window.localStorage.removeItem(key);
            else
                window.localStorage.setItem(key, JSON.stringify(values));
            return true;
        } catch (e) {
            return false;
        }
    },

    /**
     * The saved settings for the selected format: the account's (#135) when they have loaded, else this browser's. A
     * browser copy from before #135 is moved to the account the first time it is seen.
     */
    loadSaved: function () {
        var code = this.formatCode();
        if (!this.saveKey || !code)
            return null;
        var account = this.accountStore ? this.accountStore.get(this.saveKey, code) : undefined;
        if (account !== undefined && account !== null)
            return account;
        var local = this.loadLocal();
        if (account === null && local != null && !$.isEmptyObject(local)) {
            var that = this;
            this.accountStore.set(this.saveKey, code, local, function (ok) {
                if (ok)
                    that.storeLocal(null);
            });
        }
        return local;
    },

    storeSaved: function (values, done) {
        var code = this.formatCode();
        if (!this.saveKey || !code)
            return false;
        // On the account when it has loaded; the browser copy is kept only until the account has it, so a Reset on
        // another device is not undone by an old copy here.
        if (this.accountStore && this.accountStore.get(this.saveKey, code) !== undefined) {
            var that = this;
            this.storeLocal(values);
            this.accountStore.set(this.saveKey, code, values, function (ok) {
                if (ok)
                    that.storeLocal(null);
                if (done)
                    done(ok);
            });
            return true;
        }
        return this.storeLocal(values);
    },

    formatLabel: function () {
        return this.formatOption != null && this.formatOption.length ? $.trim(this.formatOption.text()) : "this format";
    },

    setSaveNote: function (text) {
        if (this.saveNote != null)
            this.saveNote.text(text || "");
    },

    /** Saves the form's current values as this account's settings for the selected format. */
    saveCurrent: function () {
        var message = this.validate();
        if (message != null) {
            this.setSaveNote(message);
            return;
        }
        var that = this, values = this.values(), code = this.formatCode(), name = this.formatLabel();
        var kept = this.storeSaved(values, function (ok) {
            if (!ok && that.formatCode() === code)
                that.setSaveNote("Your account could not be reached. The settings for " + name + " are kept in this browser; save again later to have them everywhere.");
        });
        if (!kept) {
            this.setSaveNote("This browser can't save settings.");
            return;
        }
        this.setSaveNote($.isEmptyObject(values) ? "Saved: " + name + " uses its own defaults." : "Saved as your settings for " + name + ".");
        $.each(values, function (id, value) { that.origins[id] = {from: "saved", value: value}; });
        this.notifyPresentation();
    },

    /** Forgets the saved settings for the selected format and puts its defaults back. */
    resetToDefaults: function () {
        var that = this, code = this.formatCode(), name = this.formatLabel();
        this.refresh(this.formatOption, this.scope, this.locked, this.lockedText, true);
        this.setSaveNote("Your saved settings for " + name + " are cleared. Back to its defaults.");
        this.storeSaved(null, function (ok) {
            if (!ok && that.formatCode() === code)
                that.setSaveNote("Your account could not be reached, so your saved settings for " + name + " are still there. This table uses the format's defaults.");
        });
        if (this.onChange)
            this.onChange("deckSize");
    },

    /** Reset this draft only; account settings and remembered timer preferences are retained. */
    useFormatDefaults: function () {
        var that = this;
        $.each(this.rows, function (id, r) {
            if (!r.input.prop("disabled"))
                r.input.val(that.formatOption.attr("data-opt-" + id + "-default") || "").removeAttr("aria-invalid");
        });
        this.syncPreset();
        this.touched = true;
        this.tell("");
        this.setSaveNote("Using format defaults for this table. Your saved settings are kept.");
        this.notifyPresentation();
        if (this.onChange) {
            this.onChange("deckSize");
            this.onChange("sameSide");
        }
    },

    notifyPresentation: function () {
        var that = this;
        this.drawGroups();
        $.each(this.rows, function (id, r) {
            var origin = that.origin(id), def = that.formatOption != null ? that.formatOption.attr("data-opt-" + id + "-defaultLabel") : null;
            r.from.attr("data-from", origin.from).text(origin.text + (origin.from !== "default" && def ? " (format default: " + def + ")" : ""));
        });
        this.container.trigger("gameoptionschange");
    },

    /** Sets one option's value (for example the deck size of a picked deck). Returns false when the option is unavailable. */
    setValue: function (id, value) {
        var r = this.rows[id];
        if (r == null || r.input.prop("disabled"))
            return false;
        r.input.val(String(value));
        this.touched = true;
        this.notifyPresentation();
        return true;
    },

    /** The cookie with the last value this player used. Before it had the player's name in it, everybody in this browser shared one. */
    rememberKey: function (id) {
        var user = this.userName ? this.userName() : "";
        return user ? "game-option-" + id + "-" + encodeURIComponent(user) : null;
    },

    remembered: function (id) {
        var key = this.remember[id] ? this.rememberKey(id) : null;
        if (key == null)
            return null;
        try {
            var value = $.cookie(key), shared = $.cookie("game-option-" + id);
            if (value == null && shared != null) {
                $.cookie(key, value = shared, {expires: 365});
                $.cookie("game-option-" + id, null);
            }
            return value;
        } catch (e) {
            return null;
        }
    },

    /** Where an option's value comes from, for the player: {from, text}. */
    origin: function (id) {
        var value = this.value(id), known = this.origins[id];
        if (value === "")
            return {from: "default", text: "Format default"};
        var preset = this.presetInUse;
        if (preset && preset.values[id] === value && !(known && known.from === "saved" && known.value === value))
            return {from: "preset", text: "From the partial preset " + preset.label};
        if (known && known.value === value && known.from === "saved")
            return {from: "saved", text: "From your saved settings"};
        if (known && known.value === value && known.from === "last")
            return {from: "last", text: "As you last used it"};
        return {from: "changed", text: "Changed for this table"};
    },

    /** "On", "100" or "Printed text" for a value of an option. */
    label: function (id, value) {
        var option = this.rows[id].option, label = value;
        if (value === "true" || value === "false")
            label = value === "true" ? "On" : "Off";
        else if (option.type === "CHOICE")
            $.each(option.choices, function (_, choice) { if (choice.value === value) label = choice.label; });
        return label;
    },

    /** "Deck size: 100". */
    valueText: function (id) {
        return this.rows[id].option.label + ": " + this.label(id, this.effective(id));
    },

    /** The saved settings came after the form was opened: they are filled in, unless the player has changed something. */
    settingsArrived: function () {
        if (this.formatOption == null || this.locked || this.touched || this.loadSaved() == null)
            return;
        this.refresh(this.formatOption, this.scope, this.locked, this.lockedText);
        if (this.onChange)
            this.onChange("deckSize");
    },

    /** Reads the <gameOption> elements of a GET /hall document and rebuilds the rows. */
    setRegistry: function (root) {
        this.presets = [];
        var presets = root.getElementsByTagName("rulePreset");
        for (var p = 0; p < presets.length; p++) {
            var elem = presets[p], values = {};
            var entries = elem.getElementsByTagName("value");
            for (var v = 0; v < entries.length; v++)
                values[entries[v].getAttribute("id")] = entries[v].getAttribute("value");
            this.presets.push({id: elem.getAttribute("id"), label: elem.getAttribute("label"),
                format: elem.getAttribute("format"), help: elem.getAttribute("help"), values: values});
        }
        var elems = root.getElementsByTagName("gameOption");
        var options = [];
        for (var i = 0; i < elems.length; i++) {
            var e = elems[i];
            var choices = [];
            var choiceElems = e.getElementsByTagName("choice");
            for (var j = 0; j < choiceElems.length; j++) {
                choices.push({
                    value: choiceElems[j].getAttribute("value"),
                    label: choiceElems[j].getAttribute("label"),
                    shortLabel: choiceElems[j].getAttribute("shortLabel")
                });
            }
            options.push({
                id: e.getAttribute("id"),
                kind: e.getAttribute("kind"),
                type: e.getAttribute("type"),
                label: e.getAttribute("label"),
                help: e.getAttribute("help") || "",
                scopes: (e.getAttribute("scopes") || "").split(","),
                choices: choices
            });
        }
        if (options.length === 0)
            return;
        this.options = options;
        this.build();
    },

    build: function () {
        var that = this;
        var noticeInside = !this.noticeElsewhere && this.noticeBox;
        if (noticeInside)
            this.noticeBox.detach();
        this.container.empty();
        if (noticeInside)
            this.container.append(this.noticeBox);
        this.rows = {};
        this.lockedNote = null;
        this.buildGroups();
        if (this.formatSelect && this.presets.length) {
            this.presetRow = $("<div class='play-form-row game-rule-presets'></div>");
            this.presetSelect = $("<select class='play-form-select' aria-label='Partial rules preset'></select>");
            this.presetSelect.append($("<option value=''></option>").text("Custom / format defaults"));
            $.each(this.presets, function (_, preset) {
                that.presetSelect.append($("<option></option>").val(preset.id).text(preset.label));
            });
            this.presetNote = $("<span class='game-option-note'></span>");
            this.presetRow.append($("<label class='play-form-label'></label>").text("Partial rules preset"))
                .append(this.presetSelect).append(this.presetNote);
            this.presetSelect.change(function () { that.applyPreset($(this).val()); });
            this.container.append(this.presetRow);
        }
        $.each(this.options, function (index, option) {
            var id = "game-option-" + option.id + "-" + Math.floor(Math.random() * 1e6);
            var row = $("<div class='play-form-row game-option-row'></div>").attr("data-option", option.id);
            row.append($("<label class='play-form-label'></label>").attr("for", id).text(option.label));
            var input;
            if (option.type === "CHOICE") {
                input = $("<select class='play-form-select game-option-input'></select>").attr("id", id);
                $.each(option.choices, function (i, choice) {
                    input.append($("<option></option>").attr("value", choice.value).text(choice.label));
                });
            } else if (option.type === "BOOLEAN") {
                input = $("<select class='play-form-select game-option-input'></select>").attr("id", id);
                input.append($("<option value=''></option>"));
                input.append($("<option value='true'>On</option>"));
                input.append($("<option value='false'>Off</option>"));
            } else {
                input = $("<input type='number' step='1' class='play-form-select game-option-input'>").attr("id", id);
            }
            var note = $("<span class='game-option-note'></span>");
            var from = $("<span class='game-option-from'></span>");
            row.append(input).append(note).append(from);
            var timer = null;
            note.attr("id", id + "-help");
            from.attr("id", id + "-from");
            input.attr("aria-describedby", id + "-help " + id + "-from");
            input.on("input change", function () {
                input.removeAttr("aria-invalid");
                that.touched = true;
                that.notifyPresentation();
                if (that.remember[option.id] && that.rememberKey(option.id) != null)
                    try { $.cookie(that.rememberKey(option.id), input.val(), {expires: 365}); } catch (e) { }
                if (timer != null)
                    clearTimeout(timer);
                timer = setTimeout(function () {
                    timer = null;
                    that.syncPreset();
                    that.notifyPresentation();
                    if (that.onChange)
                        that.onChange(option.id);
                }, option.type === "INTEGER" ? 400 : 0);
            });
            that.rows[option.id] = {row: row, input: input, note: note, from: from, option: option};
            var group = that.groupOf(option.id);
            if (group != null && group.box.parent().length === 0)
                that.container.append(group.box);
            (group != null ? group.box : that.container).append(row);
        });
        if (this.saveKey) {
            var bar = $("<div class='play-form-row game-options-save'></div>");
            var save = $("<button type='button' class='game-options-save-button'>Save as my settings for this format</button>");
            var reset = $("<button type='button' class='game-options-reset-button'>Clear my saved settings for this format</button>");
            var draftReset = $("<button type='button' class='game-options-defaults-button'>Use format defaults for this table</button>");
            draftReset.click(function () { that.useFormatDefaults(); });
            save.click(function () { that.saveCurrent(); });
            reset.click(function () { that.resetToDefaults(); });
            this.saveNote = $("<span class='game-option-note game-options-save-note'></span>");
            bar.append(draftReset).append(" ").append(save).append(" ").append(reset).append(" ").append(this.saveNote);
            this.saveBar = bar;
            this.container.append(bar);
        }
    },

    /** The area of an option, the words before the colon of its label; the players' options have a place of their own in the hall. */
    area: function (option) {
        var parts = /^([^:]+): ./.exec(option.label);
        return option.kind === "MODE" || parts == null ? null : parts[1];
    },

    /** One group for each area with two options or more, whatever the server registers. */
    buildGroups: function () {
        var that = this, areas = {}, names = [];
        $.each(this.options, function (i, option) {
            var area = that.area(option);
            if (area == null)
                return;
            if (!areas[area])
                names.push(area);
            (areas[area] = areas[area] || []).push(option);
        });
        this.groups = $.map($.grep(names, function (name) { return areas[name].length > 1; }), function (name) {
            var group = {name: name, options: areas[name], box: $("<details class='game-option-group'></details>"), summary: $("<summary></summary>")};
            group.box.append(group.summary);
            group.summary.on("click", function () { that.open[name] = !group.box.prop("open"); });
            return group;
        });
    },

    groupOf: function (id) {
        return $.grep(this.groups || [], function (group) {
            return $.grep(group.options, function (option) { return option.id === id; }).length > 0;
        })[0] || null;
    },

    /** The closed groups say what is in them and how many of it are changed. */
    drawGroups: function () {
        var that = this;
        $.each(this.groups || [], function (i, group) {
            var shown = $.grep(group.options, function (option) { return !that.rows[option.id].input.prop("disabled"); });
            var changed = $.grep(shown, function (option) { return that.value(option.id) !== ""; }).length;
            group.box.toggle(shown.length > 0);
            var names = $.map(shown, function (option) { return option.label.substring(group.name.length + 2); }).join(", ");
            var key = names + "|" + changed;
            if (key === group.drawn)
                return;
            group.drawn = key;
            group.summary.empty().append($("<b></b>").text(group.name))
                .append(changed ? $("<span class='game-option-changed'></span>").text(changed + " changed") : "")
                .append($("<span class='game-option-names'></span>").text(names));
        });
    },

    /** Goes to an option, in its opened group. */
    focusOption: function (id) {
        var r = this.rows[id], group = this.groupOf(id);
        if (r == null || r.input.prop("disabled"))
            return;
        if (group != null)
            group.box.prop("open", this.open[group.name] = true);
        r.input.trigger("focus");
        if (r.row[0].scrollIntoView)
            r.row[0].scrollIntoView({block: "nearest"});
    },

    /** Goes to the value that validate() refused; message stands at the option as well. */
    showInvalid: function () {
        var that = this, message = this.validate();
        if (message == null)
            return;
        $.each(this.rows, function (id, r) {
            if (r.input !== that.invalidInput)
                return;
            that.focusOption(id);
            r.input.attr("aria-invalid", "true");
            r.from.attr("data-from", "wrong").text(message);
        });
    },

    /**
     * Says what happened to the player's choices when something else changed them. again: {id: value}, choices that can be
     * brought back with one press. No text takes the notice away.
     */
    tell: function (text, again) {
        var that = this;
        if (!this.noticeBox)
            return;
        this.noticeBox.empty().toggle(!!text);
        if (!text)
            return;
        this.noticeBox.append($("<span></span>").text(text));
        if (again && !$.isEmptyObject(again))
            this.noticeBox.append(" ", $("<button type='button'></button>").text("Use them here too").on("click", function () {
                that.setValues(again);
                that.touched = true;
                that.syncPreset();
                that.notifyPresentation();
                that.tell("These are used here too: " + that.listed(again) + ".");
                if (that.onChange) {
                    that.onChange("deckSize");
                    that.onChange("sameSide");
                }
            }));
    },

    /** "Deck: size: 80, Shields: none" */
    listed: function (values) {
        var that = this;
        return $.map(Object.keys(values), function (id) {
            return (that.rows[id].option.label + ": " + that.label(id, values[id])).replace(/: On$/, "");
        }).join(", ");
    },

    /** What the player had changed for this table before the format or the kind of table changed; saved settings are not among it. */
    changesHere: function () {
        var that = this, changes = {};
        if (this.touched && this.formatOption != null && !this.locked)
            $.each(this.values(), function (id, value) {
                var from = that.origin(id).from;
                if ((from === "changed" || from === "preset") && that.rows[id].option.kind !== "MODE" && that.fits(id, value))
                    changes[id] = value;
            });
        return changes;
    },

    /** Whether an option can have this value with the format and the kind of table chosen now. */
    fits: function (id, value) {
        var r = this.rows[id];
        if (r.input.prop("disabled"))
            return false;
        if (r.option.type !== "INTEGER")
            return r.input.find("option").filter(function () { return this.value === value; }).length > 0;
        return /^[0-9]{1,6}$/.test(value) && Number(value) >= Number(r.input.attr("min")) && Number(value) <= Number(r.input.attr("max"));
    },

    /** Every option starts again with the new format's settings (#116); the player hears which of theirs that ended. */
    tellReset: function (before, name) {
        var that = this, again = {}, lost = {};
        $.each(before, function (id, value) {
            if (that.effective(id) === value && that.fits(id, value))
                return;
            (that.fits(id, value) ? again : lost)[id] = value;
        });
        var parts = [];
        if (!$.isEmptyObject(again))
            parts.push("Your changes for " + name + " are not used in " + this.formatLabel() + ": " + this.listed(again) + ".");
        if (!$.isEmptyObject(lost))
            parts.push(this.formatLabel() + " can't have " + this.listed(lost) + ".");
        this.tell(parts.join(" "), again);
    },

    /**
     * Resets the rows for a selected format (a jQuery <option> carrying the format's data-opt-* attributes) and a
     * scope ("CASUAL", "BOT", "TOURNAMENT", "LEAGUE"). A locked form (league tables) only shows the league's options.
     */
    refresh: function (formatOption, scope, locked, lockedText, ignoreSaved) {
        var before = this.changesHere(), beforeName = this.formatLabel(), beforeKey = this.formatCode() + "/" + this.scope;
        this.scope = scope || "CASUAL";
        this.locked = !!locked;
        this.lockedText = lockedText;
        this.formatOption = formatOption;
        this.origins = {};
        this.touched = false;
        var that = this;
        $.each(this.rows, function (id, r) {
            var attr = function (name) {
                return formatOption != null && formatOption.length ? formatOption.attr("data-opt-" + id + "-" + name) : null;
            };
            var available = attr("available") === "true";
            var inScope = $.inArray(that.scope, r.option.scopes) >= 0;
            var show = available && inScope && !that.locked;
            r.row.toggle(show);
            r.input.prop("disabled", !show);
            var def = attr("default") || "";
            var defLabel = attr("defaultLabel") || def;
            if (r.option.type === "INTEGER") {
                r.input.attr("min", attr("min")).attr("max", attr("max"));
                r.input.attr("placeholder", defLabel || "default");
                // #120: the box starts at the format's own value (60 for Open); a range (10–60) stays as the hint
                r.input.val(def);
                r.note.text((r.option.help ? r.option.help + " " : "")
                    + (attr("min") != null ? attr("min") + "\u2013" + attr("max") + "." : ""));
            } else {
                var remembered = that.remembered(id);
                var value = remembered && r.input.find("option").filter(function () { return this.value === remembered; }).length ? remembered : def;
                if (value !== def)
                    that.origins[id] = {from: "last", value: value};
                r.input.val(value);
                r.note.text(r.option.help || "");
            }
        });
        if (this.lockedNote == null) {
            this.lockedNote = $("<div class='play-form-row game-option-locked'></div>");
            this.container.prepend(this.lockedNote);
        }
        this.lockedNote.toggle(this.locked).text(this.locked
            ? "Game options are set by the league" + (lockedText ? ": " + lockedText : " (format defaults).")
            : "");
        if (this.saveBar != null) {
            var anyShown = false;
            $.each(this.rows, function (id, r) { if (!r.input.prop("disabled")) anyShown = true; });
            this.saveBar.toggle(anyShown && !this.locked);
            this.setSaveNote("");
            var saved = !this.locked && !ignoreSaved ? this.loadSaved() : null;
            if (saved != null) {
                this.setValues(saved);
                $.each(saved, function (id, value) { that.origins[id] = {from: "saved", value: String(value)}; });
                if (!$.isEmptyObject(saved))
                    this.setSaveNote("Using your saved settings for " + this.formatLabel() + ".");
            }
        }
        this.syncPreset();
        this.notifyPresentation();
        if (this.formatCode() + "/" + this.scope !== beforeKey)
            this.tellReset(this.locked ? {} : before, beforeName);
        else
            this.tell("");
    },

    /** Fill ordinary controls. Format and deck checks still run through the existing creation path. */
    applyPreset: function (id) {
        if (this.locked || !this.formatSelect)
            return false;
        if (this.hasCustomPool()) {
            this.presetNote.text("Turn off Custom card pool before choosing an approved partial preset. Your current choices are unchanged.");
            return false;
        }
        var preset = this.presets.filter(function (p) { return p.id === id; })[0];
        if (!preset) {
            this.syncPreset();
            return false;
        }
        var select = this.formatSelect();
        if (!select || !select.find("option").filter(function () { return this.value === preset.format; }).length) {
            this.presetNote.text("This preset's base format is not available here.");
            return false;
        }
        var that = this, before = this.changesHere(), dropped = {};
        var name = this.formatCode() !== preset.format ? $.trim(select.find("option:selected").text()) : null;
        select.val(preset.format).trigger("change");
        this.setValues(preset.values);
        this.touched = true;
        this.syncPreset();
        this.notifyPresentation();
        $.each(before, function (id, value) {
            if (that.effective(id) !== value && !(id in preset.values) && that.fits(id, value))
                dropped[id] = value;
        });
        this.tell("The preset " + preset.label + (name ? " chose the format " + this.formatLabel() + " in place of " + name + ", and" : "")
            + " set " + this.listed(preset.values) + "."
            + ($.isEmptyObject(dropped) ? "" : " Your other changes are not used now: " + this.listed(dropped) + "."), dropped);
        if (this.onChange)
            this.onChange("projectiveTelepathy");
        return true;
    },

    /** Reflect actual values after individual customization; no preset name is sent or trusted. */
    syncPreset: function () {
        if (!this.presetRow)
            return;
        this.presetRow.toggle(!this.locked);
        this.presetSelect.prop("disabled", this.locked);
        var that = this;
        var match = this.presets.filter(function (p) {
            if (that.hasCustomPool()) return false;
            return p.format === that.formatCode() && Object.keys(p.values).every(function (id) {
                return that.effective(id) === p.values[id];
            });
        })[0];
        this.presetInUse = match || null;
        this.presetSelect.val(match ? match.id : "");
        this.presetNote.text(match ? match.help : "Optional shortcuts for two rules only; other rules and card errata use the current engine.");
    },

    /** Puts saved values back into the rows after a refresh ({id: value}; unknown ids are ignored). */
    setValues: function (values) {
        var that = this;
        $.each(values || {}, function (id, value) {
            var r = that.rows[id];
            if (r != null && !r.input.prop("disabled") && value != null && value !== "")
                r.input.val(String(value));
        });
        this.notifyPresentation();
    },

    /** The chosen value of one option, or "" when it is left at the default. */
    value: function (id) {
        var r = this.rows[id];
        if (r == null || r.input.prop("disabled"))
            return "";
        var value = $.trim(r.input.val() || "");
        var def = this.formatOption != null ? (this.formatOption.attr("data-opt-" + id + "-default") || "") : "";
        return value === def ? "" : value;
    },

    /** The value in effect for one option: the chosen value, or the format's default (#177). */
    effective: function (id) {
        var r = this.rows[id];
        var def = this.formatOption != null ? (this.formatOption.attr("data-opt-" + id + "-default") || "") : "";
        if (r == null || r.input.prop("disabled"))
            return def;
        var value = $.trim(r.input.val() || "");
        return value === "" ? def : value;
    },

    /** {id: value} of the options that differ from the format's defaults. */
    values: function () {
        var result = {};
        var that = this;
        $.each(this.rows, function (id) {
            var v = that.value(id);
            if (v !== "")
                result[id] = v;
        });
        return result;
    },

    /** A message for the first value out of range, or null. The server checks again. */
    validate: function () {
        var message = null;
        this.invalidInput = null;
        var that = this;
        $.each(this.rows, function (id, r) {
            if (message != null || r.input.prop("disabled") || r.option.type !== "INTEGER")
                return;
            var v = $.trim(r.input.val() || "");
            if (v === "")
                return;
            var min = Number(r.input.attr("min")), max = Number(r.input.attr("max"));
            if (!/^[0-9]{1,6}$/.test(v) || Number(v) < min || Number(v) > max) {
                message = "\u201c" + r.option.label + "\u201d must be a whole number from " + min + " to " + max + ".";
                that.invalidInput = r.input;
            }
        });
        return message;
    },

    /** The key the deck lists use for a format at the chosen deck size ("open@100"), or the format code itself. */
    deckListCode: function (baseCode) {
        var size = this.value("deckSize");
        return baseCode && size !== "" ? baseCode + "@" + size : baseCode;
    }
});

/** The options that decide which decks are legal (SwccgoFormatLibrary.effectiveFormat): the deck lists depend on them. */
GameOptionsForm.DECK_OPTIONS = ["deckSize", "projectiveTelepathy", "noShields", "objectiveOptional", "shieldsNoPlayLimit", "startingEffects", "fourTwenty"];

/**
 * "Open" plus its option chips as a jQuery fragment, for list cells (#116). Text only, never HTML from the server. With the
 * format's code its name is a link to what the format is; showRules, where given, opens all the rules from the chips.
 */
function gameFormatWithChips(formatName, chipsText, formatCode, showRules) {
    var cell = $("<span class='format-with-options'></span>");
    var code = String(formatCode || "").split("@")[0];
    var name = /^\w+$/.test(code) ? $("<a target='_blank' rel='noopener noreferrer' title='What this format is'></a>").attr("href", "hall.html#format-" + code) : $("<span></span>");
    // to the wiki's page about it, once the formats are here
    name.filter("a").on("mouseenter focus click", function () {
        var known = window.FormatPicker && FormatPicker.known ? FormatPicker.known.formats[code] : null;
        if (known && known.wiki)
            $(this).attr("href", FormatPicker.wikiPage(known.wiki));
    });
    cell.append(name.addClass("format-name-text").text(formatName || ""));
    if (chipsText) {
        var chips = showRules ? $("<button type='button' class='game-option-chips' title='Show all the rules'></button>").on("click", showRules)
            : $("<span class='game-option-chips'></span>");
        $.each(chipsText.split(" \u00b7 "), function (i, chip) {
            chips.append($("<span class='game-option-chip'></span>").text(chip));
        });
        cell.append(" ").append(chips);
    }
    return cell;
}
