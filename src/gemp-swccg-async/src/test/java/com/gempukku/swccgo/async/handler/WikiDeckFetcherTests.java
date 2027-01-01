package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.sun.net.httpserver.HttpServer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.Assert.assertTrue;

/** Against a stand-in for the wiki on this machine. */
public class WikiDeckFetcherTests {
    private final List<String> _asked = new CopyOnWriteArrayList<>();
    private final ExecutorService _threads = Executors.newCachedThreadPool();
    private HttpServer _wiki;
    private WikiDeckFetcher _fetcher;

    @Before
    public void startWiki() throws Exception {
        _wiki = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        _wiki.setExecutor(_threads);
        _wiki.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getRawPath();
            _asked.add(path);
            byte[] body = "<deck/>".getBytes(StandardCharsets.UTF_8);
            int status = 200;
            if (path.endsWith("Big.txt")) {
                body = new byte[WikiDeckFetcher.MAX_BYTES + 1];
            } else if (path.endsWith("Gone.txt")) {
                status = 404;
            } else if (path.endsWith("Broken.txt")) {
                status = 500;
            } else if (path.endsWith("Moved.txt")) {
                status = 302;
                exchange.getResponseHeaders().set("Location", "/elsewhere");
            } else if (path.endsWith("Slow.txt")) {
                exchange.sendResponseHeaders(200, 100);
                exchange.getResponseBody().write('<');
                exchange.getResponseBody().flush();
                return;   // the rest never comes
            }
            try {
                exchange.sendResponseHeaders(status, body.length);
                exchange.getResponseBody().write(body);
            } finally {
                exchange.close();
            }
        });
        _wiki.start();
        String site = "http://127.0.0.1:" + _wiki.getAddress().getPort();
        _fetcher = new WikiDeckFetcher(site + "/wiki/images/", site + "/wikidecks/", Duration.ofMillis(1500));
    }

    @After
    public void stopWiki() {
        _wiki.stop(0);
        _threads.shutdownNow();
    }

    private int statusOf(String fileName) {
        ExecutionException failure = assertThrows(ExecutionException.class, () -> _fetcher.fetch(fileName).get(10, TimeUnit.SECONDS));
        return ((HttpProcessingException) failure.getCause()).getStatus();
    }

    @Test
    public void AFileComesFromTheWikisImagesFolder() throws Exception {
        byte[] content = _fetcher.fetch("PANH All Around Perfect Griswold DS 1996.txt").get(10, TimeUnit.SECONDS);
        assertEquals("<deck/>", new String(content, StandardCharsets.UTF_8));
        assertEquals(List.of("/wiki/images/1/13/PANH_All_Around_Perfect_Griswold_DS_1996.txt"), _asked);
    }

    @Test
    public void TheDeckOfAPageComesFromTheNightlyFiles() throws Exception {
        _fetcher.fetch("deck-12345.txt").get(10, TimeUnit.SECONDS);
        _fetcher.fetch("deck-tech.txt").get(10, TimeUnit.SECONDS);
        assertEquals("/wikidecks/deck-12345.txt", _asked.get(0));
        assertTrue(_asked.get(1), _asked.get(1).startsWith("/wiki/images/"));
    }

    @Test
    public void MissingBrokenAndOversizedFilesFail() {
        assertEquals(404, statusOf("Gone.txt"));
        assertEquals(502, statusOf("Broken.txt"));
        assertEquals(502, statusOf("Big.txt"));
    }

    @Test
    public void ARedirectIsNotFollowedAndMeansNoSuchFile() {
        assertEquals(404, statusOf("Moved.txt"));
        assertEquals(1, _asked.size());
    }

    @Test
    public void ABodyThatNeverEndsTimesOutAndFreesItsPlace() throws Exception {
        for (int i = 0; i < 3; i++)
            assertEquals(502, statusOf("Slow.txt"));
        assertTrue(_fetcher.fetch("Fine.txt").get(10, TimeUnit.SECONDS).length > 0);
    }

    @Test
    public void ABadNameNeverReachesTheWiki() {
        assertThrows(IllegalArgumentException.class, () -> _fetcher.fetch("../../LocalSettings.txt"));
        assertTrue(_asked.isEmpty());
    }
}
