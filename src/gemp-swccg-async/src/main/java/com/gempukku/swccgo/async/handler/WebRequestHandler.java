package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.common.ApplicationConfiguration;

import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;

import java.io.File;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Map;

import static io.netty.handler.codec.http.HttpHeaderNames.IF_NONE_MATCH;

public class WebRequestHandler implements UriRequestHandler {
    /** The new Angular front end's folder (swccg-guild/work#1460), served at /gemp-swccg/ng/. */
    private static final String ANGULAR_APP = "ng";

    private String _root;
    private String _uniqueEtag;

    public WebRequestHandler(String root) {
        _root = root;
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {

        if ("".equals(uri))
            uri = "index.html";

        boolean angularRoute = isAngularRoute(uri, request);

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

        // The Angular app's routes (e.g. /gemp-swccg/ng/formats) are not files: they all serve ng/index.html and the
        // app's router picks the page (ported from PlayersCouncil/gemp-lotr PR #1124, WebRequestHandler). Its folder
        // itself (ng/) serves the same index.html.
        if (angularRoute && (!file.exists() || file.isDirectory()))
            file = new File(_root + ANGULAR_APP + File.separator + "index.html");

        if (!file.exists()) {
            responseWriter.writeError(404);
            return;
        }

        final String etag = "\"" + file.lastModified() + "\"";

        if (clientHasCurrentVersion(request, etag)) {
            responseWriter.writeError(304);
            return;
        }

        responseWriter.writeFile(file, Collections.singletonMap(HttpHeaderNames.ETAG.toString(), etag));
    }

    /** A GET under ng/ whose last path segment has no extension: a page of the app, not a missing asset. */
    static boolean isAngularRoute(String uri, HttpRequest request) {
        if (request.method() != HttpMethod.GET || !(uri.equals(ANGULAR_APP) || uri.startsWith(ANGULAR_APP + "/")))
            return false;
        String lastSegment = uri.substring(uri.lastIndexOf('/') + 1);
        return !lastSegment.contains(".");
    }

    private boolean clientHasCurrentVersion(HttpRequest request, String etag) {
        String ifNoneMatch = request.headers().get(IF_NONE_MATCH);
        if (ifNoneMatch != null) {
            String[] clientKnownVersions = ifNoneMatch.split(",");
            for (String clientKnownVersion : clientKnownVersions) {
                if (clientKnownVersion.trim().equals(etag))
                    return true;
            }
        }
        return false;
    }
}
