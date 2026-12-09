package com.gempukku.swccgo.async.handler;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Play's own password sign-in and sign-up are closed (swccg-guild/work#264): everyone uses swccg.com/login. */
public class ClassicSignInClosedTests {
    private static final Path MAIN = Paths.get("src", "main");

    private static String read(String path) throws IOException {
        return Files.readString(MAIN.resolve(path), StandardCharsets.UTF_8);
    }

    @Test
    public void LoginAndRegisterRoutesAnswer404() throws IOException {
        //test1: /register always answers 404; /login answers 404 unless the CI-only switch built the handler.
        String root = read("java/com/gempukku/swccgo/async/handler/RootUriRequestHandler.java");
        int route = root.indexOf("uri.startsWith(_serverContextPath + \"login\") || uri.startsWith(_serverContextPath + \"register\")");
        assertTrue(route > 0, "login/register route missing");
        assertTrue(root.indexOf("throw new HttpProcessingException(404);", route) > route, "login/register must answer 404");
        assertTrue(root.contains("_loginRequestHandler = classicSignInEnabled() || testAccountsEnabled() ? new LoginRequestHandler(context) : null;"),
                "classic sign-in handler must only be built when switched on");
        assertTrue(root.contains("_loginRequestHandler != null && uri.startsWith(_serverContextPath + \"login\")"));
        // #1476: the sign-up handler exists only behind the test-accounts switch.
        assertTrue(root.contains("_testAccountRegisterHandler = testAccountsEnabled() ? new RegisterRequestHandler(context) : null;"),
                "sign-up handler must only be built for test accounts");
        assertTrue(root.indexOf("new RegisterRequestHandler(") == root.lastIndexOf("new RegisterRequestHandler("),
                "sign-up handler created somewhere else too");
    }

    @Test
    public void ClassicSignInIsOffByDefault() throws IOException {
        //test3: the switch defaults to off, so test and prod Play (which never set it) answer 404.
        String props = Files.readString(Paths.get("..", "gemp-swccg-common", "src", "main", "resources", "gemp-swccg.properties"),
                StandardCharsets.UTF_8);
        assertTrue(props.contains("classicSignIn.enabled=${CLASSIC_SIGNIN_ENABLED:-false}"));
        assertFalse(RootUriRequestHandler.classicSignInEnabled());
    }

    @Test
    public void TestAccountFormOnlyLoadsWhenTheServerSaysSo() throws IOException {
        //test5 (#1476): index.html loads js/test-accounts.js only after GET /testAccounts succeeds (Test server only).
        String index = read("web/index.html");
        int probe = index.indexOf("GEMP_SERVER + \"/testAccounts\"");
        assertTrue(probe > 0, "index.html must ask /testAccounts first");
        assertTrue(index.indexOf("$.getScript(\"js/test-accounts.js\")", probe) > probe, "form must load only after the check");
        assertTrue(Files.exists(MAIN.resolve("web/js/test-accounts.js")));
    }

    @Test
    public void TestAccountsAreOffByDefault() throws IOException {
        //test4 (#1476): test-only accounts default to off, so Play (which never sets TEST_ACCOUNTS_ENABLED) keeps 404.
        String props = Files.readString(Paths.get("..", "gemp-swccg-common", "src", "main", "resources", "gemp-swccg.properties"),
                StandardCharsets.UTF_8);
        assertTrue(props.contains("testAccounts.enabled=${TEST_ACCOUNTS_ENABLED:-false}"));
        assertFalse(RootUriRequestHandler.testAccountsEnabled());
    }

    @Test
    public void WatchScenariosAreOffByDefault() throws IOException {
        // Watch scenarios default to off, so Play (which never sets GEMP_WATCH_SCENARIOS) keeps 404.
        String props = Files.readString(Paths.get("..", "gemp-swccg-common", "src", "main", "resources", "gemp-swccg.properties"),
                StandardCharsets.UTF_8);
        assertTrue(props.contains("watchScenarios.enabled=${GEMP_WATCH_SCENARIOS:-false}"));
        assertFalse(RootUriRequestHandler.watchScenariosEnabled());
    }

    @Test
    public void BrowserCodeNoLongerPostsPasswords() throws IOException {
        //test2: the web client has no password POST to /login or /register, and the old sign-in box script is gone.
        String comm = read("web/js/gemp-016/communication.js");
        assertFalse(comm.contains("this.url + \"/login\""), "communication.js still posts to /login");
        assertFalse(comm.contains("this.url + \"/register\""), "communication.js still posts to /register");
        assertFalse(Files.exists(MAIN.resolve("web/js/swccg-login-box.js")), "js/swccg-login-box.js still exists");
    }
}
