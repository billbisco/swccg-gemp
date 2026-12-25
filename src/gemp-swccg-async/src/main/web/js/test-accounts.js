// Test server only (swccg-guild/work#1476): a simple name + password form so agents and testers can
// create an account and sign in on test.swccg.com. index.html loads this file only when the server
// answers /testAccounts, which it does only when TEST_ACCOUNTS_ENABLED=true (never on Play).
(function () {
    var box = $("<div id='testAccountBox'><p><b>Test server accounts</b> (test.swccg.com only)</p></div>");
    var name = $("<input type='text' id='testLogin' placeholder='Name' autocomplete='username'>");
    var pass = $("<input type='password' id='testPassword' placeholder='Password (10+ characters)' autocomplete='current-password'>");
    var msg = $("<div class='testAccountMsg'></div>");
    function send(path) {
        msg.text("");
        $.ajax({
            type: "POST", url: GEMP_SERVER + path, cache: false,
            data: {login: name.val(), password: pass.val()},
            success: function () { window.location.replace(returnPath() || "hall.html"); },
            error: function (xhr) {
                msg.text(path === "/register"
                    ? "Couldn't create that account (" + xhr.status + "): " + (xhr.responseText || "name taken or password too short.")
                    : "Sign-in failed (" + xhr.status + ").");
            }
        });
    }
    var signIn = $("<button>Sign in</button>").button().click(function () { send("/login"); });
    var create = $("<button>Create test account</button>").button().click(function () { send("/register"); });
    box.append(name).append(" ").append(pass).append("<br/>").append(signIn).append(" ").append(create).append(msg);
    $(".interaction").append(box);
    $(".centerContainer").center();
})();
