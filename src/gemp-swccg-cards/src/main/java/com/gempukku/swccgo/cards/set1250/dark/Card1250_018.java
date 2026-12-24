package com.gempukku.swccgo.cards.set1250.dark;

import com.gempukku.swccgo.cards.set1116.dark.Card1116_040;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.List;

/** Legacy Block 5: An Enemy Of The Republic.
 * Text: PC-E3, the Virtual Cards Master List (2013-04-27; the PC card image, PC-E2, came first), which repeats the 2009 release-sheet words ("their participating
 * character", "may ▲ a card"); the PC website card-list text (PC-E1, 2012, "non-droid") is version 2250_1018
 * (Bill 2026-11-11: every publication is a version). */
public class Card1250_018 extends Card1116_040 {
    public Card1250_018() {
        super(ExpansionSet.VIRTUAL_BLOCK_5);
        setGameText("Deploy on Sidious. While at Senate, if battle was just initiated anywhere, opponent must relocate this card to their participating character; during battle here, your destiny draws may not be canceled. If character about to be lost, relocate to Sidious; may ▲ a card.");
        addIcons(Icon.SIDIOUS, Icon.LEGACY_BLOCK_5);
        setAsLegacy(true);
    }

    @Override
    protected boolean isBearerAboutToLeave(SwccgGame game, EffectResult result, PhysicalCard bearer) {
        return TriggerConditions.isAboutToBeLostIncludingAllCardsSituation(game, result, bearer);
    }

    /** Master List (PC-E3) and the 2009 sheet: "their participating character" (the card list, 2250_1018, says "non-droid"). */
    @Override
    protected Filter relocationTargetFilter() {
        return Filters.character;
    }
}
