// The announcement of the administrators, a pop-up for everybody in the Game Hall; General Admin has the form for it.
// After the announcements of the LOTR hall (js/gemp-022/announcementDeliveryService.js in PlayersCouncil/gemp-lotr).
var Announcement = {
    /** After an answer: how long to ignore the id, which an answer of the hall that was under way can still carry. */
    QUIET_MS: 60000,
    quiet: {},
    asking: null,
    box: null,

    /** With every answer of the hall: the id of the announcement this player should see now, or null. */
    update: function (id, comm) {
        if (this.box && this.box.data("id") !== id)
            this.close();
        if (!id || this.box || this.asking || Date.now() < (this.quiet[id] || 0))
            return;
        var that = this, done = function () { that.asking = null; };
        this.asking = id;
        comm.getAnnouncement(function (announcement) {
            done();
            if (!announcement.id || Date.now() < (that.quiet[announcement.id] || 0))
                return;
            that.box = that.show(announcement, function (answer) {
                that.box = null;
                that.quiet[announcement.id] = Date.now() + that.QUIET_MS;
                comm.answerAnnouncement(answer, announcement.id);
            });
        }, done);
    },

    /** Closes the pop-up without an answer: it was answered in another window, or it is over. */
    close: function () {
        var box = this.box;
        this.box = null;
        box.data("answer", null).dialog("close");
    },

    /** The pop-up, also for the preview. answer gets "read" or "later"; closing it in another way means later. */
    show: function (announcement, answer) {
        var before = document.activeElement, box = $("<div class='announcement'></div>").append(this.text(announcement.text));
        var button = function (label, value) {
            return {text: label, click: function () { box.data("answer", value).dialog("close"); }};
        };
        box.data({id: announcement.id, answer: "later"}).dialog({
            title: "Announcement",
            dialogClass: "announcement-dialog",
            autoOpen: false,
            resizable: false,
            width: Math.min(480, $(window).width() - 16),
            maxHeight: $(window).height() - 16,
            buttons: [button("Remind me in an hour", "later"), button("OK, got it", "read")],
            close: function () {
                var value = box.data("answer");
                box.dialog("destroy").remove();
                if (value && answer)
                    answer(value);
            }
        });
        var widget = box.dialog("widget");
        widget.find(".ui-dialog-title").text(announcement.title);   // first, as its lines count for the height
        box.dialog("open");
        // who is typing goes on typing; otherwise no key presses a button or a link by accident
        (before && /^(INPUT|TEXTAREA|SELECT)$/.test(before.tagName) ? before : widget[0]).focus();
        return box;
    },

    /** What was typed, as text; only web addresses become links. */
    text: function (text) {
        var body = $("<div class='announcement-text'></div>"), address = /https?:\/\/[^\s<>"]+/g, from = 0, match;
        while ((match = address.exec(text)) !== null) {
            var url = match[0].replace(/[.,;:!?')\]]+$/, "");
            body.append(document.createTextNode(text.substring(from, match.index)));
            body.append($("<a target='_blank' rel='noopener noreferrer'></a>").attr("href", url).text(url));
            from = match.index + url.length;
        }
        return body.append(document.createTextNode(text.substring(from)));
    }
};

/** The form in General Admin. */
var AnnouncementAdmin = {
    init: function (root, comm) {
        var that = this, field = function (name) { return root.find("[name='" + name + "']"); };
        this.root = root;
        this.comm = comm;
        field("end").val(this.local(Date.now() + 24 * 60 * 60 * 1000));
        var form = function () {
            var time = function (name) { var at = new Date(field(name).val()).getTime(); return isNaN(at) ? "" : at; };
            return {title: field("title").val(), text: field("text").val(), start: time("start"), end: time("end")};
        };
        root.find(".announcement-preview").button().click(function () {
            that.send("preview", form(), function (announcement) {
                Announcement.show(announcement);
                that.say("This is a preview. Nobody else sees it.");
            });
        });
        root.find(".announcement-post").button().click(function () {
            that.send("post", form(), function (announcement) {
                that.current(announcement);
                that.say("Posted.");
            });
        });
        root.find(".announcement-end").button().click(function () {
            if (confirm("Stop showing this announcement?"))
                that.send("end", {}, function () {
                    that.current({});
                    that.say("Ended. Nobody gets it any more.");
                });
        });
        this.current({});
        comm.adminAnnouncement("", null, function (announcement) { that.current(announcement); });
    },

    send: function (action, data, done) {
        var that = this;
        this.say("Processing...");
        this.comm.adminAnnouncement("/" + action, data, function (answer) {
            if (answer.error)
                that.say(answer.error);
            else
                done(answer);
        }, function () { that.say("That did not work. Nothing was changed."); });
    },

    say: function (words) {
        this.root.find(".announcement-response").text(words);
    },

    current: function (announcement) {
        var time = function (at) { return new Date(at).toLocaleString(); };
        this.root.find(".announcement-current").text(!announcement.id ? "There is no announcement now."
            : (announcement.start > Date.now() ? "Waiting: \"" : "Shown now: \"") + announcement.title + "\", from " + time(announcement.start) + " to " + time(announcement.end) + ".");
        this.root.find(".announcement-end").toggle(!!announcement.id);
    },

    /** For a datetime-local field, in the time of this computer. */
    local: function (at) {
        return new Date(at - new Date(at).getTimezoneOffset() * 60000).toISOString().substring(0, 16);
    }
};
