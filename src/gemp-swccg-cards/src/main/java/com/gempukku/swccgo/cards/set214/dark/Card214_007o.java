package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;

/**
 * Set: Set 14
 * Type: Character
 * Title: Ochi
 * Text state: o, as first published (docs/legacy-versions.md "Text states")
 * <p>
 * Without "(even from Lost Pile)": only a character just placed out of play from the table costs opponent 1 Force. The
 * errata of 30 December 2024 added those words.
 */
public class Card214_007o extends Card214_007 {
    public Card214_007o() {
        super();
        setGameText("[Pilot] 2. While piloting Bestoon Legacy, it is immune to attrition < 5. While [Episode VII] Emperor on table, your total power here is +3. If opponent's character was just placed out of play, opponent loses 1 Force.");
        setTextState(new TextState("214_7", "Printed",
                "PC card image, 18 March 2021 (Virtual Set 14)",
                LocalDate.of(2021, 3, 18), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected boolean characterJustPlacedOutOfPlay(SwccgGame game, EffectResult effectResult, String playerId) {
        return TriggerConditions.justPlacedOutOfPlayFromTableOrWhileJustLostFromTable(game, effectResult, Filters.and(Filters.opponents(playerId), Filters.character));
    }

    @Override
    protected boolean countsLostPile() {
        return false;
    }
}
