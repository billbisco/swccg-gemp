package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.common.Side;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A board somebody should look at: which cards are where, what to do, and what should be seen.
 * A JUnit test plays every look check, so the written steps and the game cannot drift apart.
 */
public final class LookCheck {
    /** One numbered instruction and the moves that carry it out. */
    public record Step(String text, List<LookMove> moves) {
    }

    private final String _id;
    private final String _title;
    private final List<String> _cardIds;
    private String _why = "";
    private Side _side = Side.DARK;
    private String _lightStart = "5_79"; // Cloud City: Chasm Walkway
    private String _darkStart = "12_176"; // Tatooine: Marketplace
    private final Map<String, String> _light = new LinkedHashMap<>();
    private final Map<String, String> _dark = new LinkedHashMap<>();
    private Consumer<LookTable> _arrange = table -> { };
    private final List<Step> _steps = new ArrayList<>();
    private final List<String> _shouldSee = new ArrayList<>();

    private LookCheck(String id, String title, String... cardIds) {
        _id = id;
        _title = title;
        _cardIds = List.of(cardIds);
    }

    public static LookCheck of(String id, String title, String... cardIds) {
        return new LookCheck(id, title, cardIds);
    }

    /** Why a person should look, in plain words. */
    public LookCheck why(String why) {
        _why = why;
        return this;
    }

    /** The seat a person gets unless they ask for the other one. */
    public LookCheck playedBy(Side side) {
        _side = side;
        return this;
    }

    public LookCheck startingLocations(String lightBlueprintId, String darkBlueprintId) {
        _lightStart = lightBlueprintId;
        _darkStart = darkBlueprintId;
        return this;
    }

    public LookCheck light(String name, String blueprintId) {
        _light.put(name, blueprintId);
        return this;
    }

    public LookCheck dark(String name, String blueprintId) {
        _dark.put(name, blueprintId);
        return this;
    }

    /** Puts the cards where they belong and plays on to the right phase. */
    public LookCheck arrange(Consumer<LookTable> arrange) {
        _arrange = arrange;
        return this;
    }

    public LookCheck step(String text, LookMove... moves) {
        _steps.add(new Step(text, List.of(moves)));
        return this;
    }

    public LookCheck shouldSee(String... lines) {
        _shouldSee.addAll(Arrays.asList(lines));
        return this;
    }

    public String id() {
        return _id;
    }

    public String title() {
        return _title;
    }

    public List<String> cardIds() {
        return _cardIds;
    }

    public String why() {
        return _why;
    }

    public Side side() {
        return _side;
    }

    public List<Step> steps() {
        return Collections.unmodifiableList(_steps);
    }

    public List<String> shouldSee() {
        return Collections.unmodifiableList(_shouldSee);
    }

    String startingLocation(Side side) {
        return side == Side.DARK ? _darkStart : _lightStart;
    }

    Map<String, String> cards(Side side) {
        return side == Side.DARK ? _dark : _light;
    }

    void arrange(LookTable table) {
        _arrange.accept(table);
    }
}
