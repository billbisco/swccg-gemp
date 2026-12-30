/* The Play pause banner: new games are stopped, and the restart time is shown. */
(function (root) {
    function apply(notice) {
        var paused = notice && notice.paused;
        var text = paused ? (notice.message || "") : "";
        var banner = document.getElementById("pauseBanner");
        if (banner) {
            banner.textContent = text;
            banner.style.display = paused ? "" : "none";
        }
        document.body.classList.toggle("play-paused", !!paused);
        if (paused) {
            $(".play-submit-button, .play-choice-button, #playNowButton, .join-table-button").each(function () {
                try { $(this).button("disable"); } catch (e) { $(this).prop("disabled", true); }
            });
        }
    }

    function pollGame() {
        if (!window.GEMP_SERVER)
            return;
        $.getJSON(GEMP_SERVER + "/deploy/notice", apply).always(function () {
            setTimeout(pollGame, 10000);
        });
    }

    root.PauseNotice = {apply: apply, pollGame: pollGame};
})(window);
