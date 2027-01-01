package com.gempukku.swccgo.logic.story;

import com.gempukku.swccgo.logic.timing.SnapshotData;
import com.gempukku.swccgo.logic.timing.Snapshotable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * What has happened in a story campaign's game. It belongs to the game state, so a revert puts it back and a saved game
 * has it. Cards are kept by their permanent id.
 */
public class StoryState implements Snapshotable<StoryState> {
    /** How the game ended. */
    public static final String WON = "won";
    public static final String LOST = "lost";
    public static final String WITHDREW = "withdrew";

    private StoryScenario _scenario;
    private boolean _begun;
    private int _lightStart;
    private List<Integer> _sites = new ArrayList<>();
    private Integer _ship;
    private boolean _rescued;
    private boolean _reinforced;
    private boolean _shipTaken;
    private String _outcome;
    private List<String> _captured = new ArrayList<>();
    private Set<String> _said = new LinkedHashSet<>();

    /** Needed to generate snapshot. */
    public StoryState() {
    }

    public StoryState(StoryScenario scenario) {
        _scenario = scenario;
    }

    @Override
    public void generateSnapshot(StoryState snapshot, SnapshotData snapshotData) {
        snapshot._scenario = _scenario;
        snapshot._begun = _begun;
        snapshot._lightStart = _lightStart;
        snapshot._sites.addAll(_sites);
        snapshot._ship = _ship;
        snapshot._rescued = _rescued;
        snapshot._reinforced = _reinforced;
        snapshot._shipTaken = _shipTaken;
        snapshot._outcome = _outcome;
        snapshot._captured.addAll(_captured);
        snapshot._said.addAll(_said);
    }

    public StoryScenario getScenario() {
        return _scenario;
    }

    /** True once the table is set up and the hands are drawn. */
    public boolean hasBegun() {
        return _begun;
    }

    /** @param lightLifeForce the Light Side's Life Force after the opening hands */
    void begin(int lightLifeForce) {
        _begun = true;
        _lightStart = lightLifeForce;
    }

    public int getLightStart() {
        return _lightStart;
    }

    List<Integer> getSites() {
        return _sites;
    }

    Integer getShip() {
        return _ship;
    }

    void setShip(Integer permanentCardId) {
        _ship = permanentCardId;
    }

    public boolean isRescued() {
        return _rescued;
    }

    void rescued() {
        _rescued = true;
    }

    boolean isReinforced() {
        return _reinforced;
    }

    void reinforced() {
        _reinforced = true;
    }

    public boolean isShipTaken() {
        return _shipTaken;
    }

    void shipTaken() {
        _shipTaken = true;
    }

    /** {@link #WON}, {@link #LOST} or {@link #WITHDREW} when a rule of the story ended the game, else null. */
    public String getOutcome() {
        return _outcome;
    }

    void setOutcome(String outcome) {
        _outcome = outcome;
    }

    /** Blueprint ids of the Light Side's characters that were captured, in order. */
    public List<String> getCaptured() {
        return _captured;
    }

    /** @return true the first time */
    boolean say(String id) {
        return _said.add(id);
    }
}
