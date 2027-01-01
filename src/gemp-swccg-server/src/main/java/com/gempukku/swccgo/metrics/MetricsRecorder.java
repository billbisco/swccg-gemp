package com.gempukku.swccgo.metrics;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Counts events without ever slowing or breaking what is counted. {@link #record} only checks the event and puts it in
 * a small queue; one thread of its own writes to the database. When the queue is full, the database is away or the
 * tables are missing, events are lost, and that is logged at most once an hour.
 */
public class MetricsRecorder {
    private static final Logger LOG = LogManager.getLogger(MetricsRecorder.class);
    static final int QUEUE_SIZE = 500;
    static final long LOG_INTERVAL_MS = 60L * 60 * 1000;
    private static final long STOP_WAIT_MS = 2000;

    private final MetricsService _service;
    private final BlockingQueue<MetricsEvent> _queue = new ArrayBlockingQueue<>(QUEUE_SIZE);
    private Thread _writer;
    private volatile boolean _stopped;

    private long _lost;
    private long _nextLogAt;
    private int _timesLogged;

    public MetricsRecorder(MetricsService service) {
        _service = service;
    }

    public synchronized void start() {
        if (_writer != null)
            return;
        _writer = new Thread(this::write, "metrics-writer");
        _writer.setDaemon(true);
        _writer.start();
    }

    /** Writes what still waits, for at most two seconds. */
    public void stop() {
        _stopped = true;
        Thread writer;
        synchronized (this) {
            writer = _writer;
        }
        if (writer == null)
            return;
        try {
            writer.join(STOP_WAIT_MS);
        } catch (InterruptedException exp) {
            Thread.currentThread().interrupt();
        }
    }

    /** Counts one event. Never waits and never throws. */
    public void record(MetricsEventType event, String guestId, String gameId, boolean loggedIn, boolean doNotTrack, Map<String, String> details) {
        try {
            if (!_queue.offer(_service.prepare(new MetricsRecord(event, guestId, gameId, loggedIn, doNotTrack, details))))
                failed("the queue is full", null);
        } catch (RuntimeException exp) {
            failed("an event was refused", exp);
        }
    }

    private void write() {
        while (true) {
            try {
                MetricsEvent event = _queue.poll(500, TimeUnit.MILLISECONDS);
                if (event != null)
                    _service.store(event);
                else if (_stopped)
                    return;
            } catch (InterruptedException exp) {
                return;
            } catch (RuntimeException exp) {
                failed("an event could not be stored", exp);
            }
        }
    }

    synchronized void failed(String what, RuntimeException exp) {
        _lost++;
        long now = System.currentTimeMillis();
        if (now < _nextLogAt)
            return;
        _nextLogAt = now + LOG_INTERVAL_MS;
        _timesLogged++;
        LOG.warn("Statistics: " + what + " (" + _lost + " lost since the last message; the next message is in an hour at the earliest)", exp);
        _lost = 0;
    }

    int waiting() {
        return _queue.size();
    }

    synchronized int timesLogged() {
        return _timesLogged;
    }
}
