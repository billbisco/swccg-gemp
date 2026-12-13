var monthNames = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

function formatToTwoDigits(no) {
    if (no < 10)
        return "0" + no;
    else
        return no;
}

function formatDate(date) {
    return monthNames[date.getMonth()] + " " + date.getDate() + " " + formatToTwoDigits(date.getHours()) + ":" + formatToTwoDigits(date.getMinutes()) + ":" + formatToTwoDigits(date.getSeconds());
}

// Money is credits (swccg-guild/work#1646): one stored unit is one credit, shown with the credit icon.
function creditIconHtml() {
    return "<img class='credit-icon' src='images/icons/reflections-gold-credit.png' alt=' credits' title='Credits'"
        + " style='width:1em;height:1em;vertical-align:-0.15em;margin-left:0.15em'/>";
}

function formatPrice(price) {
    var credits = parseInt(price, 10);
    if (isNaN(credits))
        credits = 0;
    return credits.toLocaleString("en-US") + creditIconHtml();
}

function getDateString(date) {
    return date.substring(0, 4) + "-" + date.substring(4, 6) + "-" + date.substring(6, 8);
}

function iterObj(obj, func) {
    for (var key in obj) {
        if (obj.hasOwnProperty(key)) {
            func(key, obj[key]);
        }
    }
}

function getUrlParam(param) {
    var search = window.location.search.substring(1);
    if (search.indexOf('&') > -1) {
        var params = search.split('&');
        for (var i = 0; i < params.length; i++) {
            var key_value = params[i].split('=');
            if (key_value[0] == param) return key_value[1];
        }
    } else {
        var params = search.split('=');
        if (params[0] == param) return params[1];
    }
    return null;
}

function getMapSize(map) {
    var size = 0, key;
    for (key in map)
        if (map.hasOwnProperty(key)) size++;
    return size;
}

function loadFromCookie(cookieName, defaultValue) {
    let cookie = $.cookie(cookieName);
    if (cookie === undefined || cookie === null){
        saveToCookie(cookieName, defaultValue);
        return defaultValue;
    } else {
        return cookie;
    }
}

function saveToCookie(cookieName, value) {
    $.cookie(cookieName, value, { expires: 365 });
}

function onTouchDevice() {
    return 'ontouchstart' in document.documentElement;
}
