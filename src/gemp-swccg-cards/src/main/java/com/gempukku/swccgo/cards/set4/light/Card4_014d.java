package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.modifiers.ConsideredMatchingPilotModifier;
import com.gempukku.swccgo.logic.modifiers.DrawsBattleDestinyIfUnableToOtherwiseModifier;
import com.gempukku.swccgo.logic.modifiers.ManeuverModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Dagobah
 * Title: Rebel Flight Suit
 * Text state: d (Decipher errata; docs/legacy-versions.md "Text states")
 * <p>
 * Decipher Glossary 2.0 (November 1998): the pilot "adds at least 2 to maneuver", so a pilot who already adds 2 or
 * more keeps what they add. The Players Committee changed it to "adds 2 to maneuver (limit +2)" (the current card,
 * Card4_014).
 */
public class Card4_014d extends Card4_014 {
    private static final String AT_LEAST_TWO = "REBEL_FLIGHT_SUIT_AT_LEAST_TWO";

    public Card4_014d() {
        super();
        setGameText("Deploy on your pilot character. While piloting any starfighter, combat vehicle or shuttle vehicle, that character is considered to be the \"matching pilot\" (pilot adds at least 2 to maneuver and draws one battle destiny if not able to otherwise).");
        setTextState(new TextState("4_14", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2013, 4, 16)));
    }

    /**
     * Gets the filter for the cards that the pilot is considered to be the matching pilot of.
     */
    protected Filter getMatchingFilter() {
        return Filters.or(Filters.starfighter, Filters.combat_vehicle, Filters.shuttle_vehicle);
    }

    /**
     * Gets the condition for when the character is considered to be the matching pilot.
     */
    protected Condition getMatchingPilotCondition(PhysicalCard self) {
        return new OnTableCondition(self, Filters.and(Filters.samePermanentCardId(self.getAttachedTo()), Filters.piloting(getMatchingFilter())));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        final PhysicalCard pilot = self.getAttachedTo();
        if (pilot == null) {
            return modifiers;
        }
        final Integer permPilotId = pilot.getPermanentCardId();
        Condition pilotMatches = new OnTableCondition(self, Filters.and(Filters.hasMatchingPilotAboard(self), Filters.hasPiloting(pilot), getMatchingFilter()));

        modifiers.add(new ConsideredMatchingPilotModifier(self, Filters.hasAttached(self), getMatchingPilotCondition(self)));

        // "adds at least 2 to maneuver": raises what the pilot adds to maneuver to 2, and does not limit it
        ManeuverModifier atLeastTwo = new ManeuverModifier(pilot, Filters.hasPiloting(self, Filters.hasAttached(self)), pilotMatches,
                new BaseEvaluator() {
                    @Override
                    public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard starshipOrVehicle) {
                        float addedByPilot = 0;
                        for (Modifier modifier : modifiersQuerying.getModifiersAffectingCard(gameState, ModifierType.MANEUVER, starshipOrVehicle)) {
                            PhysicalCard source = modifier.getSource(gameState);
                            if (source != null && permPilotId.equals(source.getPermanentCardId())
                                    && !AT_LEAST_TWO.equals(modifier.getClauseIdentity())) {
                                addedByPilot += modifier.getManeuverModifier(gameState, modifiersQuerying, starshipOrVehicle);
                            }
                        }
                        return Math.max(0, 2 - addedByPilot);
                    }
                }, false);
        atLeastTwo.setClauseIdentity(AT_LEAST_TWO);
        modifiers.add(atLeastTwo);

        modifiers.add(new DrawsBattleDestinyIfUnableToOtherwiseModifier(self, pilot, pilotMatches, 1));
        return modifiers;
    }
}
