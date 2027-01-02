const IS_MUTE_ENABLED = "isMuteEnabled";
const MUTED_USERS = "mutedUsers";
const MUTES_TOLD = "mutedUsersTold";

// type MutedUser = {
//     name: string;
//     reason: string;
// }

// The sender's name as chat.js writes it: "<b>" + escaped name + ":</b>" (names may hold spaces since #249).
const USER_NAME_REGEX = new RegExp(/<b>([^<]*):<\/b>/);

function getIsMuteEnabled() {
    return window.localStorage.getItem(IS_MUTE_ENABLED) ?? false;
}

function getMutedUsers() {
    return JSON.parse(window.localStorage.getItem(MUTED_USERS)) ?? [];
}

function setMutedUsers(userNames) {
    window.localStorage.setItem(MUTED_USERS, JSON.stringify(userNames));
    tellMutes();
}

// The list is this browser's. The server only has to know who can't send me gifts (#2003): it hears of each change once.
function tellMutes() {
    if (typeof $ === "undefined" || typeof GEMP_SERVER === "undefined")
        return;
    const read = () => JSON.parse(window.localStorage.getItem(MUTES_TOLD)) ?? [];
    const names = getMutedUsers().map(user => user.name.toLowerCase()), told = read();
    const tell = (name, on) => $.ajax({
        type: "POST", url: GEMP_SERVER + "/looks/refuse", data: {from: name, on: on}, dataType: "json",
        success: () => window.localStorage.setItem(MUTES_TOLD, JSON.stringify(read().filter(other => other !== name).concat(on ? [name] : [])))
    });
    names.filter(name => !told.includes(name)).forEach(name => tell(name, true));
    told.filter(name => !names.includes(name)).forEach(name => tell(name, false));
}

// No two accounts differ only in capitals, and a name can be typed.
function sameUser(one, other) {
    return String(one).toLowerCase() === String(other).toLowerCase();
}

function isUserMuted(userName) {
    const mutedUsers = getMutedUsers();
    return mutedUsers.find(user => sameUser(user.name, userName));
}

function addMutedUser({name, reason = ''}) {
    const mutedUsers = getMutedUsers();
    if (isUserMuted(name)) {
        return false;
    }
    setMutedUsers([...mutedUsers, { name, reason }]);
    return true;
}

function removeMutedUser(userName) {
    const mutedUsers = getMutedUsers();
    setMutedUsers(mutedUsers.filter(user => !sameUser(user.name, userName)));
}


function getUserNameFromMessage(message) {
    const matches = USER_NAME_REGEX.exec(message);
    if (matches === null) {
        return '';
    }
    const div = document.createElement("div");
    div.innerHTML = matches[1];   // only entities can be in it: no "<"
    return div.textContent;
}

function checkIfMessageShouldBeMuted(message) {
    if (window.location.href.includes("game.html")) {
        return false;
    }
    const userName = getUserNameFromMessage(message);
    return !!isUserMuted(userName);
}