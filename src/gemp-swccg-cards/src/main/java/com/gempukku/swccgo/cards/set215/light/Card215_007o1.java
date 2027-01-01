package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.AboutToLeaveTableResult;

import java.time.LocalDate;

/**
 * Set 15: Death Star: Detention Block Corridor (V)
 * Text state: o1 (PC-E2) (docs/legacy-versions.md "Text states")
 * Superseded by the Players Committee errata sheet (30 December 2024).
 */
public class Card215_007o1 extends Card215_007o {
    public Card215_007o1() {
        super();
        setLocationDarkSideGameText("If [Set 20] Leia is about to leave table (for any reason, even if inactive), imprison her here instead.");
        setTextState(new TextState("215_7", "PC-E2",
                "Players Committee errata of 12 December 2022; the card image is of 11 December 2022 (marked E1)",
                LocalDate.of(2022, 12, 12), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected boolean isLeiaToImprison(SwccgGame game, EffectResult effectResult) {
        return TriggerConditions.isAboutToLeaveTable(game, effectResult, Filters.and(Icon.VIRTUAL_SET_20, Filters.Leia))
                && ((AboutToLeaveTableResult) effectResult).getPreventableCardEffect() != null;
    }
}
