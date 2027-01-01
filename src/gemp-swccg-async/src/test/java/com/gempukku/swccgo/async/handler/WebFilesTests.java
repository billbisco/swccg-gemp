package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.SwccgoHttpRequestHandler;
import com.gempukku.swccgo.db.IpBanDAO;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.http.DefaultFullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.util.CharsetUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Browsers always have the current scripts, styles and pages, without version strings (docs/web-files.md). */
public class WebFilesTests {
    /** x.js?v=..., but not /js/swccg-auth.js, which nginx serves from outside this repository, and not other sites. */
    private static final Pattern VERSION = Pattern.compile("(?<![\\w./:-])(?!/js/swccg-auth\\.js)/?[\\w.-][\\w./-]*\\.(?:js|css|html)\\?v=[^\"' )>]*");

    @TempDir
    Path web;

    private record Answer(int status, String body, String etag, String cacheControl) {
    }

    private WebRequestHandler handler() throws IOException {
        return new WebRequestHandler(web.toFile().getCanonicalPath() + "/");
    }

    private static Answer get(WebRequestHandler files, String uri, String etag) {
        IpBanDAO bans = mock(IpBanDAO.class);
        when(bans.getIpBans()).thenReturn(Set.of());
        when(bans.getIpPrefixBans()).thenReturn(Set.of());
        EmbeddedChannel channel = new EmbeddedChannel(new SwccgoHttpRequestHandler(Map.of(IpBanDAO.class, bans),
                (path, request, context, writer, ip) -> files.handleRequest(path.substring(1), request, context, writer, ip))) {
            @Override
            protected SocketAddress remoteAddress0() {
                return new InetSocketAddress(InetAddress.getLoopbackAddress(), 12345);
            }
        };
        var request = new DefaultFullHttpRequest(HttpVersion.HTTP_1_1, HttpMethod.GET, uri);
        if (etag != null)
            request.headers().set("If-None-Match", etag);
        channel.writeInbound(request);
        FullHttpResponse response = channel.readOutbound();
        Answer answer = new Answer(response.status().code(), response.content().toString(CharsetUtil.UTF_8),
                response.headers().get("ETag"), response.headers().get("Cache-Control"));
        response.release();
        channel.finishAndReleaseAll();
        return answer;
    }

    @Test
    public void AFileIsSentOnceAndAgainOnlyWhenItsContentChanged() throws Exception {
        Path script = Files.writeString(web.resolve("a.js"), "one");
        FileTime date = Files.getLastModifiedTime(script);
        WebRequestHandler files = handler();
        Answer first = get(files, "/a.js", null);
        assertEquals(new Answer(200, "one", first.etag(), "no-cache"), first);
        //test1: unchanged: nothing is sent, also with an old version string, from a proxy, or after a restart or a new date
        assertEquals(new Answer(304, "", first.etag(), "no-cache"), get(files, "/a.js", first.etag()));
        assertEquals(304, get(files, "/a.js?v=20261225-old", first.etag()).status());
        assertEquals(304, get(files, "/a.js", "\"other\", W/" + first.etag()).status());
        Files.setLastModifiedTime(script, FileTime.fromMillis(date.toMillis() + 5000));
        assertEquals(304, get(files, "/a.js", first.etag()).status());
        assertEquals(304, get(handler(), "/a.js", first.etag()).status());
        //test2: changed: sent, whatever the address and also when it has the same size
        Files.writeString(script, "two");
        Files.setLastModifiedTime(script, FileTime.fromMillis(date.toMillis() + 9000));
        assertEquals("two", get(files, "/a.js", first.etag()).body());
        assertEquals("two", get(files, "/a.js?v=20261225-old", first.etag()).body());
        assertNotEquals(first.etag(), get(files, "/a.js", null).etag());
        //test3: the date of the old ETags is no match
        assertEquals(200, get(files, "/a.js", "\"" + date.toMillis() + "\"").status());
    }

    @Test
    public void PagesIncludesAndStylesAreAskedForToo() throws Exception {
        Files.createDirectories(web.resolve("includes"));
        for (String name : List.of("hall.html", "includes/help.html", "hall.css", "data.bin")) {
            Files.writeString(web.resolve(name), "x");
            assertEquals("no-cache", get(handler(), "/" + name, null).cacheControl(), name);
        }
        assertEquals(404, get(handler(), "/none.js", null).status());
        assertEquals(404, get(handler(), "/includes", null).status());
    }

    @Test
    public void NoAddressHasAHandWrittenVersion() throws IOException {
        List<String> found = new ArrayList<>();
        Path root = Path.of("src", "main", "web");
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.filter(p -> p.toString().matches(".*\\.(html|js|css|inc)") && !p.startsWith(root.resolve("js/jquery"))
                    && !p.startsWith(root.resolve("epic-duel"))).toList())
                for (Matcher m = VERSION.matcher(Files.readString(path, StandardCharsets.ISO_8859_1)); m.find(); )
                    found.add(root.relativize(path) + ": " + m.group());
        }
        assertTrue(found.isEmpty(), "Do not write ?v=... behind the address of a script, style or page: the server makes sure that "
                + "browsers have the current file (docs/web-files.md). Run  python3 tools/strip-versions.py  to remove them:\n" + String.join("\n", found));
        // the rule itself
        assertTrue(VERSION.matcher("<script src=\"js/a.js?v=1\">").find() && VERSION.matcher("'../css/b.css?v=2'").find() && VERSION.matcher("'/gemp-swccg/js/a.js?v=2'").find() && VERSION.matcher("load('x.html?v=' + n)").find());
        assertFalse(VERSION.matcher("src=\"/js/swccg-auth.js?v=1\" src=\"https://a.org/x.js?v=1\" src=\"audio/a.wav?v=1\"").find());
    }
}
