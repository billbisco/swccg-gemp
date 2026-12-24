package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: A New Hope
 * Title: Motti Seeker
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Motti Seeker]]; superseded by the Players Committee's Decipher Errata sheet (16 April 2013).
 * As printed it also makes Motti lost whatever his ability ("Motti or pilot of ability < 3"; the current text: ability < 3 for both),
 * and "when at same location", also aboard a vehicle or starship there (the current text: "present with"). It moves during
 * your control phase, not in the opponent's move phase as an Undercover spy does.
 */
public class Card2_080o extends Card2_080 {
    public Card2_080o() {
        super();
        setGameText("Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase (like a character) at normal use of the Force. When at same location as Motti or pilot of ability < 3, choose one to be immediately lost. Seeker also lost.");
        setTextState(new TextState("2_80", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Filter getEligibleSeekerTargetFilter(SwccgGame game, PhysicalCard self) {
        return Filters.or(Filters.Motti, Filters.and(Filters.pilot, Filters.abilityLessThan(3)));
    }

    @Override
    protected Filter getSeekerRangeFilter(PhysicalCard self) {
        return Filters.and(Filters.character, Filters.atSameLocation(self));
    }

    /** As printed: "moves during your control phase (like a character)", not in the opponent's move phase like an Undercover spy. */
    @Override
    protected List<Action> getMoveCardActions(String playerId, SwccgGame game, PhysicalCard self) {
        if (!GameConditions.isPhaseForPlayer(game, Phase.CONTROL, self.getOwner())) {
            return Collections.emptyList();
        }
        Action move = getMoveUsingLandspeedAction(playerId, game, self, false, 0, false, false, true, false, null, Filters.any);
        return move != null ? Collections.singletonList(move) : Collections.<Action>emptyList();
    }
}
