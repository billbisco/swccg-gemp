package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.ResponseWriter;
import io.netty.handler.codec.http.DefaultHttpRequest;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.HttpVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * The new Angular front end (swccg-guild/work#1460) is served from web/ng/: its pages are routes, not files, so every
 * GET under ng/ whose last segment has no extension gets ng/index.html. Adapted from PlayersCouncil/gemp-lotr PR #1124
 * (WebRequestHandlerTest).
 */
public class WebRequestHandlerAngularTests {
    @TempDir
    Path webRoot;

    private WebRequestHandler handler;
    private File ngIndex;

    @BeforeEach
    public void setUp() throws Exception {
        File root = webRoot.toFile().getCanonicalFile();
        Files.writeString(new File(root, "index.html").toPath(), "classic");
        Files.writeString(new File(root, "hall.html").toPath(), "hall");
        File appDir = new File(root, "ng");
        appDir.mkdirs();
        ngIndex = new File(appDir, "index.html").getCanonicalFile();
        Files.writeString(ngIndex.toPath(), "angular");
        Files.writeString(new File(appDir, "main-ABC123.js").toPath(), "js");
        handler = new WebRequestHandler(root.getPath() + File.separator);
    }

    private static final class Result {
        File file;
        int status;
    }

    private Result serve(String uri, HttpMethod method) throws Exception {
        AtomicReference<File> written = new AtomicReference<>();
        AtomicInteger status = new AtomicInteger();
        ResponseWriter writer = (ResponseWriter) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{ResponseWriter.class}, (proxy, m, args) -> {
                    if (m.getName().equals("writeFile"))
                        written.set((File) args[0]);
                    if (m.getName().equals("writeError"))
                        status.set((Integer) args[0]);
                    return null;
                });
        HttpRequest request = new DefaultHttpRequest(HttpVersion.HTTP_1_1, method, "/gemp-swccg/" + uri);
        handler.handleRequest(uri, request, new HashMap<>(), writer, "127.0.0.1");
        Result result = new Result();
        result.file = written.get() == null ? null : written.get().getCanonicalFile();
        result.status = status.get();
        return result;
    }

    private Result get(String uri) throws Exception {
        return serve(uri, HttpMethod.GET);
    }

    @Test
    public void appFolderServesItsIndex() throws Exception {
        assertEquals(ngIndex, get("ng/").file);
        assertEquals(ngIndex, get("ng").file);
    }

    @Test
    public void pageRoutesServeTheAppIndex() throws Exception {
        assertEquals(ngIndex, get("ng/formats").file);
        assertEquals(ngIndex, get("ng/formats/").file);
        assertEquals(ngIndex, get("ng/hall/tables/42").file);
    }

    @Test
    public void appFilesAreServedDirectly() throws Exception {
        assertEquals("main-ABC123.js", get("ng/main-ABC123.js").file.getName());
    }

    @Test
    public void missingAppAssetIsNotFound() throws Exception {
        Result result = get("ng/main-MISSING.js");
        assertNull(result.file);
        assertEquals(404, result.status);
    }

    @Test
    public void routeFallbackIsOnlyForGet() throws Exception {
        Result result = serve("ng/formats", HttpMethod.POST);
        assertNull(result.file);
        assertEquals(404, result.status);
    }

    @Test
    public void classicPagesAreUnchanged() throws Exception {
        assertEquals("hall.html", get("hall.html").file.getName());
        assertEquals("index.html", get("").file.getName());
        assertEquals(404, get("formats").status);
        assertEquals(404, get("ngx/formats").status);
    }

    @Test
    public void pathEscapesAreStillRefused() throws Exception {
        assertEquals(403, get("ng/../hall.html").status);
    }
}
