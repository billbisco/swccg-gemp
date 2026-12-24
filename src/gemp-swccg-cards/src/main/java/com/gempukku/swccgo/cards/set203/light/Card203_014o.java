package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Set 3
 * Text state: 203_14o (docs/legacy-versions.md "Text states")
 * <p>
 * Stolen Data Tapes as first published: relocates to Dune Sea "even from Overwhelmed", but not otherwise while inactive
 * (for example when R2-D2 is missing).
 */
public class Card203_014o extends Card203_014 {
    public Card203_014o() {
        setGameText("Deploy on R2-D2. If about to leave table (even from Overwhelmed), relocate to Dune Sea (if possible). If at Dune Sea, may relocate to your character there. If at Alderaan (or a 'blown away' system), tapes 'delivered;' relocate this Effect to table and may [upload] any card. [Immune to Alter.]");
        setTextState(new TextState("203_14", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 3 released 4 December 2015",
                LocalDate.of(2015, 12, 4), LocalDate.of(2022, 10, 8)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggersWhenInactiveInPlay(SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // Inactive game text does not work, except that the card says "even from Overwhelmed"
        if (TriggerConditions.isAboutToLeaveTable(game, effectResult, self)
                && !TriggerConditions.isAboutToLeaveTableExceptFromSourceCard(game, effectResult, self, Filters.Overwhelmed))
            return super.getGameTextRequiredAfterTriggersWhenInactiveInPlay(game, effectResult, self, gameTextSourceCardId);
        return null;
    }
}
