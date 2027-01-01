const IS_MUTE_ENABLED = "isMuteEnabled";
const MUTED_USERS = "mutedUsers";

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