// #249: a player name ready to show. swccg-names.js removes characters a name can never hold (old rows, imports);
// the name itself when that file isn't loaded. Escape the result as usual.
function playerNameText(name) {
    if (typeof SwccgNames !== "undefined")
        return SwccgNames.display(name, "(unnamed player)");
    return name == null ? "" : String(name);
}

// A chat-list entry: the server's role marker (HTML such as "* ", "&beta; ") stays, the name is filtered and escaped.
function chatListEntryHtml(entry) {
    var s = entry == null ? "" : String(entry);
    var m = /^((?:&[a-zA-Z0-9#]+;|[*+]| )*)([\s\S]*)$/.exec(s);
    return m[1] + $("<div/>").text(playerNameText(m[2])).html();
}

var ChatBoxUI = Class.extend({
    name:null,
    div:null,
    communication:null,

    chatMessagesDiv:null,
    chatTalkDiv:null,
    chatListDiv:null,

    showTimestamps:false,
    maxMessageCount:500,
    talkBoxHeight:25,

    chatUpdateInterval:750,
    latestMsgIdRcvd:-1,
    maxRetries:50,

    playerListener:null,
    hiddenClasses:null,

    hideSystemButton:null,
    lockButton:null,

    lockChat:false,
    stopUpdates: false,
    _tableClosing: false,
    _reconnectingLine: null,
    _rejoinBusy: false,
    _closedSaid: false,

    allPlayerIds: [],
    isHallMuteActive: false,
    mutedHallUserNames: [],

    init:function (name, div, url, showList, playerListener, showHideSystemButton, showLockButton, allPlayerIds, showMuteButton) {
        var that = this;
        this.isHallMuteActive = showMuteButton;
        this.mutedHallUserNames = getMutedUsers();
        this.hiddenClasses = new Array();
        this.playerListener = playerListener;
        this.name = name;
        this.div = div;
        this.communication = new GempSwccgCommunication(url, function (xhr, ajaxOptions, thrownError) {
            that.appendMessage("Unknown chat problem occurred (error=" + xhr.status + ")", "warningMessage");
        });

        // The hall's chat is markup in hall.html (the shell ported from the LOTR hall): a message list, a typing box
        // and a user list laid out with flexbox.  Everywhere else (the game window) this class builds and positions
        // its own, as it always has.
        this.staticLayout = $("#chatMessages", this.div).length > 0;
        this.inputRow = $("#legacyChatInput", this.div);

        if (this.staticLayout) {
            this.chatMessagesDiv = $("#chatMessages", this.div);
        } else {
            this.chatMessagesDiv = $("<div class='chatMessages'></div>");
            this.div.append(this.chatMessagesDiv);
        }

        this.followMessages();
        this.allPlayerIds = allPlayerIds || [];

        if (this.name != null) {
            if (this.staticLayout)
                this.chatTalkDiv = $("#chatTalk", this.div);
            else
                this.chatTalkDiv = $("<input type='text' class='chatTalk' aria-label='Write in the chat'>");

            if (showHideSystemButton) {
                this.hideSystemButton = $("<button id='showSystemMessages'>Toggle system messages</button>").button(
                {icons:{
                    primary:"ui-icon-zoomin"
                }, text:false});
                this.hideSystemButton.click(
                        function () {
                            if (that.isShowingMessageClass("systemMessage")) {
                                $('#showSystemMessages').button("option", "icons", {primary:'ui-icon-zoomin'});
                                that.hideMessageClass("systemMessage");
                            } else {
                                $('#showSystemMessages').button("option", "icons", {primary:'ui-icon-zoomout'});
                                that.showMessageClass("systemMessage");
                            }
                        });
                this.hideMessageClass("systemMessage");
            }

            if (showLockButton) {
                this.lockButton = $("<button id='lockChatButton'>Toggle lock chat</button>").button(
                {icons:{
                    primary:"ui-icon-locked"
                }, text:false});
                this.lockButton.click(
                        function () {
                            if (that.lockChat) {
                                $('#lockChatButton').button("option", "icons", {primary:'ui-icon-locked'});
                                that.lockChat = false;
                            } else {
                                $('#lockChatButton').button("option", "icons", {primary:'ui-icon-unlocked'});
                                that.lockChat = true;
                            }
                        });
            }
            if (showMuteButton) {
                buildMutedUsersDialog();
                this.hideSystemButton = $("<button id='showSystemMessages'>Show Muted Users</button>").button(
                {icons:{
                    primary:"ui-icon-circle-minus"
                }, text:false});
                this.hideSystemButton.click(
                        function () {
                            showMutedUsersDialog();
                        });
            }

            if (showList) {
                if (this.staticLayout)
                    this.chatListDiv = $("#userList", this.div);
                else
                    this.chatListDiv = $("<div class='userList'></div>").appendTo(this.div);
            }
            var buttonHost = this.staticLayout ? this.inputRow : this.div;
            if (this.hideSystemButton != null)
                buttonHost.append(this.hideSystemButton);
            if (this.lockButton != null)
                buttonHost.append(this.lockButton);
            if (!this.staticLayout)
                this.div.append(this.chatTalkDiv);

            this.chatTalkDiv.bind("keypress", function (e) {
                var code = (e.keyCode ? e.keyCode : e.which);
                // a textarea (the hall) keeps Shift+Enter for a new line
                if (code == 13 && !e.shiftKey) {
                    e.preventDefault();
                    var value = $(this).val();
                    $(this).val("");
                    if (value != "")
                        that.sendMessage(value);
                    if (that.staticLayout)
                        $(this).css("height", "");
                }
            });
            if (this.staticLayout) {
                // the typing box grows with what is typed, up to the height hall.css allows
                this.chatTalkDiv.bind("input", function () {
                    this.style.height = "";
                    this.style.height = (this.scrollHeight + this.offsetHeight - this.clientHeight) + "px";
                });
            }
        } else {
            this.talkBoxHeight = 0;
        }
    },
    
    beginGameChat:function() {
        var that = this;
        this.communication.startChat(this.name,
                function (xml) {
                    that.processMessages(xml, true);
                }, this.chatErrorMap());
    },

    hideMessageClass:function (msgClass) {
        this.hiddenClasses.push(msgClass);
        $("div.message." + msgClass, this.chatMessagesDiv).hide();
    },

    isShowingMessageClass:function (msgClass) {
        var index = $.inArray(msgClass, this.hiddenClasses);
        return index == -1;
    },

    showMessageClass:function (msgClass) {
        var index = $.inArray(msgClass, this.hiddenClasses);
        if (index > -1) {
            this.hiddenClasses.splice(index, 1);
            $("div.message." + msgClass, this.chatMessagesDiv).show();
        }
    },

    escapeHtml:function (text) {
        return $('<div/>').text(text).html();
    },

    setBounds:function (x, y, width, height) {
        if (this.staticLayout)
            return;          // the hall's chat is laid out by hall.css

        var talkBoxPadding = 3;

        var userListWidth = 150;
        if (this.chatListDiv == null)
            userListWidth = 0;

        if (this.chatListDiv != null)
            this.chatListDiv.css({ position:"absolute", left:x + width - userListWidth + "px", top:y + "px", width:userListWidth, height:height - this.talkBoxHeight - 3 * talkBoxPadding, overflow:"auto" });
        this.chatMessagesDiv.css({ position:"absolute", left:x + "px", top:y + "px", width:width - userListWidth, height:height - this.talkBoxHeight - 3 * talkBoxPadding, overflow:"auto" });
        if (this.chatTalkDiv != null) {
            var leftTextBoxPadding = 0;

            if (this.hideSystemButton != null) {
                this.hideSystemButton.css({position:"absolute", left:x + width - talkBoxPadding - this.talkBoxHeight + "px", top:y - 2 * talkBoxPadding + (height - this.talkBoxHeight) + "px", width:this.talkBoxHeight, height:this.talkBoxHeight});
                leftTextBoxPadding += this.talkBoxHeight + talkBoxPadding;
            }
            if (this.lockButton != null) {
                this.lockButton.css({position:"absolute", left:x + width - talkBoxPadding - this.talkBoxHeight - leftTextBoxPadding + "px", top:y - 2 * talkBoxPadding + (height - this.talkBoxHeight) + "px", width:this.talkBoxHeight, height:this.talkBoxHeight});
                leftTextBoxPadding += this.talkBoxHeight + talkBoxPadding;
            }

            this.chatTalkDiv.css({ position:"absolute", left:x + talkBoxPadding + "px", top:y - 2 * talkBoxPadding + (height - this.talkBoxHeight) + "px", width:width - 3 * talkBoxPadding - leftTextBoxPadding, height:this.talkBoxHeight });
        }
    },

    appendMessage:function (message, msgClass) {
        if(checkIfMessageShouldBeMuted(message)) {
            return;
        }
        if (msgClass == undefined)
            msgClass = "chatMessage";
        var messageDiv = $("<div class='message " + msgClass + "'>" + message + "</div>");

        this.chatMessagesDiv.append(messageDiv);
        var index = $.inArray(msgClass, this.hiddenClasses);
        if (!this.isShowingMessageClass(msgClass)) {
            messageDiv.hide();
        }

        if ($("div.message", this.chatMessagesDiv).length > this.maxMessageCount) {
            $("div.message", this.chatMessagesDiv).first().remove();
        }
        this.toLastMessage();
    },

    /** The newest line is in sight, unless the player locked the chat or went back to read. */
    toLastMessage:function () {
        if (!this.lockChat && !this.readsBack)
            this.chatMessagesDiv.prop({ scrollTop:this.chatMessagesDiv.prop("scrollHeight") });
    },

    followMessages:function () {
        var that = this, box = this.chatMessagesDiv[0];
        this.chatMessagesDiv.scroll(function () {
            if (box.clientHeight > 0)
                that.readsBack = box.scrollHeight - box.scrollTop - box.clientHeight > 40;
        });
        // While the chat is closed nothing scrolls, and it would open at its oldest line
        if (typeof ResizeObserver !== "undefined")
            new ResizeObserver(function () { that.toLastMessage(); }).observe(box);
    },

    monthNames:["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"],

    formatToTwoDigits:function (no) {
        if (no < 10)
            return "0" + no;
        else
            return no;
    },

    processMessages:function (xml, processAgain) {
        var root = xml.documentElement;
        if (root.tagName == 'chat') {
            var messages = root.getElementsByTagName("message");
            for (var i = 0; i < messages.length; i++) {
                var message = messages[i];
                var from = message.getAttribute("from");
                var text = message.childNodes[0].nodeValue;
                var msgId = Number(message.getAttribute("msgId"));

                var fromObserver = false;
                if (from && (-1 == this.allPlayerIds.indexOf(from))) {
                    fromObserver = true;
                }

                // Only process messages that have a higher message id than messages already received
                if (msgId > this.latestMsgIdRcvd) {
                    this.latestMsgIdRcvd = msgId;

                    var msgClass = "chatMessage";
                    if (from && from.indexOf("TournamentSystem") == 0) {
                        if (this.tournamentCallback)
                            this.tournamentCallback(from, text);
                        from = "TournamentSystem";
                    }
                    if (from == "System") {
                        msgClass = "systemMessage";
                        if (typeof SwccgChatReconnect !== "undefined" && SwccgChatReconnect.sawRemovalWarning(text))
                            this._tableClosing = true;
                    }
                    if (fromObserver) {
                        msgClass += " fromObserver";
                    }

                    if (this.showTimestamps) {
                        var date = new Date(parseInt(message.getAttribute("date")));
                        var dateStr = this.monthNames[date.getMonth()] + " " + date.getDate() + " " + this.formatToTwoDigits(date.getHours()) + ":" + this.formatToTwoDigits(date.getMinutes()) + ":" + this.formatToTwoDigits(date.getSeconds());
                        this.appendMessage("<div class='timestamp'>[" + dateStr + "]</div> <b>" + this.escapeHtml(playerNameText(from)) + ":</b> " + text, msgClass);
                    } else {
                        this.appendMessage("<b>" + this.escapeHtml(playerNameText(from)) + ":</b> " + text, msgClass);
                    }
                }
            }

            var users = root.getElementsByTagName("user");
            // #264 AC6: what the player menu shows for each entry (name, player/guest/bot, Player ID)
            var infos = new Array();
            for (var i = 0; i < users.length; i++)
                infos.push(typeof PlayerMenu !== "undefined" ? PlayerMenu.infoFromUser(users[i]) : null);
            if (this.playerListener != null) {
                var players = new Array();
                for (var i = 0; i < users.length; i++) {
                    var user = users[i];
                    var userName = user.childNodes[0].nodeValue;
                    players.push(userName);
                }
                this.playerListener(players, infos);
            }

            if (this.chatListDiv != null) {
                this.chatListDiv.html("");
                for (var i = 0; i < users.length; i++) {
                    var user = users[i];
                    var userName = user.childNodes[0].nodeValue;
                    var entry = $("<div class='chatUser'></div>").html(chatListEntryHtml(userName));
                    if (infos[i])
                        PlayerMenu.bind(entry[0], this.menuInfo(infos[i]), this.menuActions(infos[i]));
                    this.chatListDiv.append(entry);
                }
            }

            var that = this;

            if (processAgain)
                setTimeout(function () {
                    that.updateChatMessages();
                }, that.chatUpdateInterval);
        }
    },

    menuInfo:function (info) {
        return function () { return info; };
    },

    // The hall chat's actions for a name in the user list: Invite to table (Casual / invite-only, LOTR Gemp
    // port) then mute or unmute (the hall's own mute list, as on the account page). Game chat has no mute and
    // no invite, so the game's Players tab shows only the name and id.
    menuActions:function (info) {
        var that = this;
        return function () {
            var actions = [];
            var selfName = (window.hall && hall.userInfo && hall.userInfo.name) ? hall.userInfo.name : "";
            if (that.isHallMuteActive && typeof PlayerMenu !== "undefined" && typeof window.gempOpenCasualInvite === "function"
                    && PlayerMenu.canInviteToTable(info, selfName)) {
                actions.push({label: "Invite to table", run: function () {
                    window.gempOpenCasualInvite(info.name);
                }});
            }
            if (that.isHallMuteActive && info.kind !== "bot" && typeof isUserMuted === "function") {
                if (isUserMuted(info.name))
                    actions.push({label: "Unmute in hall chat", run: function () { removeMutedUser(info.name); }});
                else
                    actions.push({label: "Mute in hall chat", run: function () { addMutedUser({name: info.name, reason: ""}); }});
            }
            return actions;
        };
    },

    updateChatMessages:function () {
        if (this.stopUpdates)
            return;
        var that = this;

        this.communication.updateChat(this.name, this.latestMsgIdRcvd, function (xml) {
            that.processMessages(xml, true);
        }, this.chatErrorMap(), 1, this.maxRetries);
    },

    sendMessage:function (message) {
        var that = this;
        var errors = this.chatErrorMap();
        // A phone loses its connection now and then: the words come back, and the chat goes on
        errors["0"] = function () {
            // Who has typed on finds them in the line, to copy
            var busy = that.chatTalkDiv.val() != "";
            if (!busy)
                that.chatTalkDiv.val(message);
            that.appendMessage("No connection: your message was not sent. " + (busy ? "It was: " + that.escapeHtml(message) : "Send it again in a moment."), "warningMessage");
        };
        this.communication.sendChatMessage(this.name, message, errors);
    },

    showReconnecting: function() {
        if (this._reconnectingLine != null || typeof SwccgChatReconnect === "undefined")
            return;
        this._reconnectingLine = $("<div class='message systemMessage reconnectingNote'></div>").text(SwccgChatReconnect.RECONNECTING);
        this.chatMessagesDiv.append(this._reconnectingLine);
    },

    clearReconnecting: function() {
        if (this._reconnectingLine != null) {
            this._reconnectingLine.remove();
            this._reconnectingLine = null;
        }
    },

    sayTableClosed: function() {
        this._rejoinBusy = false;
        this.clearReconnecting();
        this.stopUpdates = true;
        if (this._closedSaid || typeof SwccgChatReconnect === "undefined")
            return;
        this._closedSaid = true;
        this.appendMessage(SwccgChatReconnect.CLOSED, "systemMessage");
    },

    rejoinChat: function() {
        if (this._rejoinBusy || this._closedSaid)
            return;
        this._rejoinBusy = true;
        this.showReconnecting();
        var that = this;
        this.communication.startChat(this.name, function (xml) {
            that._rejoinBusy = false;
            that.clearReconnecting();
            that.processMessages(xml, true);
        }, this.chatErrorMap());
    },

    chatMalfunction: function() {
        this._rejoinBusy = false;
        this.clearReconnecting();
        this.stopUpdates = true;
        this.chatTalkDiv.prop('disabled', true);
        this.chatTalkDiv.css({"background-color": "#ff9999"});
    },

    chatErrorMap:function() {
        var that = this;
        return {
            "0":function() {
                that.chatMalfunction();
                that.appendMessage("Chat server has been closed or there was a problem with your internet connection.", "warningMessage");
            },
            "401":function() {
                that.chatMalfunction();
                that.appendMessage("You are not logged in.", "warningMessage");
            },
            "403": function() {
                that.chatMalfunction();
                that.appendMessage("You have no permission to participate in this chat.", "warningMessage");
            },
            "404": function() {
                if (typeof SwccgChatReconnect !== "undefined" && SwccgChatReconnect.decide("404", that._tableClosing) === "closed") {
                    that.sayTableClosed();
                    return;
                }
                that.chatMalfunction();
                that.appendMessage("Chat room is closed.", "warningMessage");
            },
            "410": function() {
                if (typeof SwccgChatReconnect !== "undefined" && SwccgChatReconnect.decide("410", that._tableClosing) === "closed") {
                    that.sayTableClosed();
                    return;
                }
                if (typeof SwccgChatReconnect !== "undefined" && SwccgChatReconnect.decide("410", that._tableClosing) === "rejoin" && !that._rejoinBusy) {
                    that.rejoinChat();
                    return;
                }
                that.chatMalfunction();
                that.appendMessage("You have been inactive for too long and were removed from the chat room. Refresh the page if you wish to re-enter.", "warningMessage");
            }
        };
    }
});
