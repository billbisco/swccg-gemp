package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.cards.conditions.InPlayDataSetCondition;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ResetHyperspeedModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Premiere
 * Title: I've Lost Artoo!
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[I've Lost Artoo!]] and its image (Premiere-D-ivelostartoo-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, a successful draw leaves the Effect on the starship and makes its hyperspeed zero; the errata makes the astromech lost or cancels the nav computer instead.
 * Otherwise this state plays as the bare card (Card1_218).
 */
public class Card1_218o extends Card1_218 {
    public Card1_218o() {
        super();
        setGameText("Use 1 Force to attempt to knockout a starship's astromech or nav computer. Draw destiny. If destiny > 1, deploy on starship to reduce hyperspeed to zero.");
        setTextState(new TextState("1_218", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.starship, new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return modifiersQuerying.hasAstromechOrNavComputer(gameState, physicalCard);
            }
        });
    }

    @Override
    protected boolean targetsNavComputerOrAstromech() {
        return false;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        // The in-play data is set when the destiny draw succeeded (Card1_218)
        modifiers.add(new ResetHyperspeedModifier(self, Filters.hasAttached(self), new InPlayDataSetCondition(self), 0));
        return modifiers;
    }
}
