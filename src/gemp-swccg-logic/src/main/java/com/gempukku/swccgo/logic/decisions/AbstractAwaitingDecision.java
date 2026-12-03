package com.gempukku.swccgo.logic.decisions;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The abstract class that defines the based implementation for a decision a player need to make.
 */
public abstract class AbstractAwaitingDecision implements AwaitingDecision {
    // Every decision gets its own id (server-wide counter), so an answer meant for an earlier decision is never taken
    // for the current one. Ported from PlayersCommittee/gemp-swccg PR #3427 (psoetens).
    private static final AtomicInteger _nextId = new AtomicInteger(1);

    private final int _id;
    private final String _text;
    private final AwaitingDecisionType _decisionType;
    private final Map<String, String[]> _params = new HashMap<>();

    /**
     * Creates an awaiting decision of the specified type, and with the specified text. Every decision gets its own id,
     * so an answer meant for an earlier decision is not taken for the current one.
     * @param id ignored (kept so existing callers compile); the id comes from a server-wide counter
     * @param text the text to show the player making the decision
     * @param decisionType the decision type
     */
    public AbstractAwaitingDecision(int id, String text, AwaitingDecisionType decisionType) {
        _id = _nextId.getAndIncrement();
        _text = text;
        _decisionType = decisionType;
    }

    /**
     * Sets the specified parameter to the specified string value.
     * @param name the parameter name
     * @param value the value
     */
    protected void setParam(String name, String value) {
        _params.put(name, new String[] {value});
    }

    /**
     * Sets the specified parameter to the specified string array value.
     * @param name the parameter name
     * @param value the value
     */
    protected void setParam(String name, String[] value) {
        _params.put(name, value);
    }

    @Override
    public int getAwaitingDecisionId() {
        return _id;
    }

    @Override
    public String getText() {
        return _text;
    }

    @Override
    public AwaitingDecisionType getDecisionType() {
        return _decisionType;
    }

    @Override
    public Map<String, String[]> getDecisionParameters() {
        return _params;
    }
}
