package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.ResponseWriter;

import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpRequest;

import java.io.File;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static io.netty.handler.codec.http.HttpHeaderNames.IF_NONE_MATCH;

/**
 * The files of the web folder. Scripts, styles and pages are never out of date in a browser: it asks every time
 * (Cache-Control: no-cache), with the ETag of the copy it has, and gets the file only if that has changed, else an empty
 * 304. The ETag is a hash of the bytes sent, so nobody writes version strings such as x.js?v=1 (docs/web-files.md).
 */
public class WebRequestHandler implements UriRequestHandler {
    private String _root;
    /** Path -> what its content was when it had this date and size, so that a 304 needs no reading. */
    private final Map<String, Known> _known = new ConcurrentHashMap<>();

    public static final String ASK_EVERY_TIME = "no-cache";

    private record Known(long modified, long size, String etag) {
    }

    /** {@code null}: every page is sent as the file has it. */
    private final LinkPreviews _previews;

    public WebRequestHandler(String root) {
        this(root, null);
    }

    /** With previews, a page that somebody can link to carries what other sites show about that link (docs/share-links.md). */
    WebRequestHandler(String root, LinkPreviews previews) {
        _root = root;
        _previews = previews;
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {

        if ("".equals(uri))
            uri = "index.html";

        uri = uri.replace('/', File.separatorChar);

        if ((uri.contains(".."))
                || uri.contains(File.separator + ".")
                || uri.startsWith(".") || uri.endsWith(".")) {
            responseWriter.writeError(403);
            return;
        }

        File file = new File(_root + uri);
        if (!file.getCanonicalPath().startsWith(_root)) {
            responseWriter.writeError(403);
            return;
        }

        if (!file.isFile()) {
            responseWriter.writeError(404);
            return;
        }

        if (_previews != null && LinkPreviews.has(uri.replace(File.separatorChar, '/'))) {
            byte[] page = _previews.addTo(Files.readString(file.toPath()), uri.replace(File.separatorChar, '/'), request.uri()).getBytes(StandardCharsets.UTF_8);
            String etag = etagOf(page);
            if (clientHasCurrentVersion(request, etag))
                responseWriter.writeError(304, Map.of(HttpHeaderNames.ETAG.toString(), etag, HttpHeaderNames.CACHE_CONTROL.toString(), ASK_EVERY_TIME));
            else
                responseWriter.writeFile(file.getName(), page, Map.of(HttpHeaderNames.ETAG.toString(), etag));
            return;
        }

        byte[] bytes = null;
        long modified = file.lastModified(), size = file.length();
        String path = file.getCanonicalPath();
        Known known = _known.get(path);
        if (known == null || known.modified != modified || known.size != size) {
            bytes = Files.readAllBytes(file.toPath());
            known = new Known(modified, size, etagOf(bytes));
            _known.put(path, known);
        }

        if (clientHasCurrentVersion(request, known.etag)) {
            responseWriter.writeError(304, Map.of(HttpHeaderNames.ETAG.toString(), known.etag,
                    HttpHeaderNames.CACHE_CONTROL.toString(), ASK_EVERY_TIME));
            return;
        }

        if (bytes == null)
            bytes = Files.readAllBytes(file.toPath());
        // of these very bytes: a deploy may have replaced the file since
        responseWriter.writeFile(file.getName(), bytes, Map.of(HttpHeaderNames.ETAG.toString(), etagOf(bytes)));
    }

    private static String etagOf(byte[] bytes) throws NoSuchAlgorithmException {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(bytes);
        return "\"" + HexFormat.of().formatHex(hash, 0, 12) + "\"";
    }

    private boolean clientHasCurrentVersion(HttpRequest request, String etag) {
        String ifNoneMatch = request.headers().get(IF_NONE_MATCH);
        if (ifNoneMatch != null) {
            String[] clientKnownVersions = ifNoneMatch.split(",");
            for (String clientKnownVersion : clientKnownVersions) {
                // a proxy that compresses may have marked it as weak: W/"..."
                if (clientKnownVersion.trim().replaceFirst("^W/", "").equals(etag))
                    return true;
            }
        }
        return false;
    }
}
