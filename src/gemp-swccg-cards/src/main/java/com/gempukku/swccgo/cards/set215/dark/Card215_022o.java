package com.gempukku.swccgo.cards.set215.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotAttachModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 15
 * Type: Character
 * Subtype: Imperial
 * Title: Admiral Piett (V)
 * Text state: o, as first published (22 June 2021) (docs/legacy-versions.md "Text states")
 * <p>
 * Only Landing Claw may not attach here; starfighters that 'attach' some other way are not stopped.
 */
public class Card215_022o extends Card215_022 {
    public Card215_022o() {
        super();
        setGameText("[Pilot] 3: Executor. Deploys -1 for each of your starship sites on table. Landing Claw may not attach here. Once per game, if piloting Executor, may [upload] Emperor's Orders.");
        setTextState(new TextState("215_22", "Printed",
                "PC card image, 22 June 2021 (Virtual Set 15)",
                LocalDate.of(2021, 6, 22), LocalDate.of(2022, 4, 20)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 3, Filters.Executor));
        modifiers.add(new MayNotAttachModifier(self, Filters.and(Filters.starfighter, Filters.here(self), Filters.hasAttached(Filters.Landing_Claw))));
        return modifiers;
    }
}
