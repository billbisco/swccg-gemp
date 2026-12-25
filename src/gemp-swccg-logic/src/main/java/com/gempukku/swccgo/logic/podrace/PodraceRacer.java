package com.gempukku.swccgo.logic.podrace;

import com.gempukku.swccgo.game.PhysicalCard;

/**
 * One racer in a Podrace: whose seat, which Podracer, and how the race stands for them.
 */
public final class PodraceRacer {
    private final String _seat;
    private final String _racerId;
    private final String _name;
    private final String _podracerBlueprintId;
    private final boolean _ai;

    private PhysicalCard _podracer;
    private boolean _drawsNoneNextLeg;
    private int _lap = 1;
    private boolean _usedCard;
    private boolean _usedAbility;
    private boolean _ready;

    /**
     * @param seat                the player
     * @param racerId             "anakin", "sebulba", "teemto", "dud" or "ben"
     * @param name                the racer's name
     * @param podracerBlueprintId the Podracer card
     * @param ai                  true for the computer's racer
     */
    public PodraceRacer(String seat, String racerId, String name, String podracerBlueprintId, boolean ai) {
        _seat = seat;
        _racerId = racerId;
        _name = name;
        _podracerBlueprintId = podracerBlueprintId;
        _ai = ai;
    }

    public String getSeat() {
        return _seat;
    }

    public String getRacerId() {
        return _racerId;
    }

    public String getName() {
        return _name;
    }

    public String getPodracerBlueprintId() {
        return _podracerBlueprintId;
    }

    public boolean isAi() {
        return _ai;
    }

    /** The Podracer card on the table, or null before the race. */
    public PhysicalCard getPodracer() {
        return _podracer;
    }

    public void setPodracer(PhysicalCard podracer) {
        _podracer = podracer;
    }

    public boolean isDamaged() {
        return _podracer != null && _podracer.isDamaged();
    }

    /** Whether this racer draws no race destiny the next time race destiny is drawn. */
    public boolean isDrawsNoneNextLeg() {
        return _drawsNoneNextLeg;
    }

    public void setDrawsNoneNextLeg(boolean drawsNoneNextLeg) {
        _drawsNoneNextLeg = drawsNoneNextLeg;
    }

    /** The furthest lap reached: 1, 2 or 3. */
    public int getLap() {
        return _lap;
    }

    public void setLap(int lap) {
        _lap = lap;
    }

    /** Whether a pit card was played this leg. */
    public boolean isUsedCard() {
        return _usedCard;
    }

    public void setUsedCard(boolean usedCard) {
        _usedCard = usedCard;
    }

    /** Whether the Podracer's own ability was used this leg. */
    public boolean isUsedAbility() {
        return _usedAbility;
    }

    public void setUsedAbility(boolean usedAbility) {
        _usedAbility = usedAbility;
    }

    /** Whether this racer has chosen what to do for this leg's race destiny. */
    public boolean isReady() {
        return _ready;
    }

    public void setReady(boolean ready) {
        _ready = ready;
    }
}
