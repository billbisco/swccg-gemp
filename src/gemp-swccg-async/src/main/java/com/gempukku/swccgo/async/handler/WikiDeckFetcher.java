package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.common.ApplicationConfiguration;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Flow;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Reads a deck file from our own wiki, and from nowhere else: the address is fixed here (or in the server's settings,
 * wikiFiles.baseUrl), a request can only name the file, and redirects are not followed. Never blocks the caller.
 */
class WikiDeckFetcher {
    static final String DEFAULT_BASE_URL = "https://swccg.com/wiki/images/";
    /** The largest deck file on the wiki is under 12 KB. */
    static final int MAX_BYTES = 64 * 1024;
    private static final int MAX_AT_ONCE = 8;

    private final String _baseUrl;
    private final Duration _timeout;
    private final Semaphore _slots = new Semaphore(MAX_AT_ONCE);
    private final HttpClient _http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3))
            .followRedirects(HttpClient.Redirect.NEVER).build();

    WikiDeckFetcher(String baseUrl, Duration timeout) {
        _baseUrl = baseUrl;
        _timeout = timeout;
    }

    static WikiDeckFetcher fromSettings() {
        String baseUrl = ApplicationConfiguration.getProperty("wikiFiles.baseUrl");
        return new WikiDeckFetcher(baseUrl == null || baseUrl.trim().isEmpty() ? DEFAULT_BASE_URL : baseUrl.trim(),
                Duration.ofSeconds(8));
    }

    /** The file's bytes; fails with an {@link HttpProcessingException}: 404 no such file, 503 busy, 502 anything else. */
    CompletableFuture<byte[]> fetch(String fileName) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(_baseUrl + WikiDeckFile.pathOf(fileName)))
                .timeout(_timeout).header("User-Agent", "gemp-swccg").GET().build();
        if (!_slots.tryAcquire())
            return CompletableFuture.failedFuture(new HttpProcessingException(503));
        CompletableFuture<HttpResponse<byte[]>> sent;
        try {
            sent = _http.sendAsync(request, info -> info.statusCode() == 200
                    ? new LimitedBody(MAX_BYTES) : HttpResponse.BodySubscribers.replacing(new byte[0]));
        } catch (RuntimeException e) {
            _slots.release();
            throw e;
        }
        // The request's own timeout ends with the headers; this one also covers a body that never finishes.
        CompletableFuture<byte[]> result = new CompletableFuture<>();
        sent.orTimeout(_timeout.toMillis() + 1000, TimeUnit.MILLISECONDS).whenComplete((response, failure) -> {
            _slots.release();
            if (failure != null)
                result.completeExceptionally(new HttpProcessingException(502));
            else if (response.statusCode() == 404 || response.statusCode() / 100 == 3)   // the wiki sends a missing file to a wiki page
                result.completeExceptionally(new HttpProcessingException(404));
            else if (response.statusCode() != 200)
                result.completeExceptionally(new HttpProcessingException(502));
            else
                result.complete(response.body());
        });
        return result;
    }

    /** Collects a body up to a limit; past the limit it fails. */
    private static final class LimitedBody implements HttpResponse.BodySubscriber<byte[]> {
        private final int _limit;
        private final ByteArrayOutputStream _bytes = new ByteArrayOutputStream();
        private final CompletableFuture<byte[]> _body = new CompletableFuture<>();
        private Flow.Subscription _subscription;

        private LimitedBody(int limit) {
            _limit = limit;
        }

        @Override
        public CompletionStage<byte[]> getBody() {
            return _body;
        }

        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            _subscription = subscription;
            subscription.request(Long.MAX_VALUE);
        }

        @Override
        public void onNext(List<ByteBuffer> buffers) {
            if (_body.isDone())
                return;
            for (ByteBuffer buffer : buffers) {
                if (_bytes.size() + buffer.remaining() > _limit) {
                    _subscription.cancel();
                    _body.completeExceptionally(new IOException("deck file too large"));
                    return;
                }
                byte[] part = new byte[buffer.remaining()];
                buffer.get(part);
                _bytes.write(part, 0, part.length);
            }
        }

        @Override
        public void onError(Throwable failure) {
            _body.completeExceptionally(failure);
        }

        @Override
        public void onComplete() {
            _body.complete(_bytes.toByteArray());
        }
    }
}
