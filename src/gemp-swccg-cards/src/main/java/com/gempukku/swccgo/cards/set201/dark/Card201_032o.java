package com.gempukku.swccgo.cards.set201.dark;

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
 * Title: Ng'ok War Beast
 * Text state: o (Virtual Set 1, first PC image (by 25 September 2014); docs/legacy-versions.md "Text states")
 * <p>
 * Saves characters only, not starships and vehicles.
 */
public class Card201_032o extends Card201_032 {
    public Card201_032o() {
        super();
        setGameText("Deploy on table. If your character in battle is about to be lost before the damage segment, it is instead lost at end of battle (if forfeited, forfeit for 0). [Immune to Alter]");
        setTextState(new TextState("201_32", "Printed",
                "Virtual Set 1, first PC image (by 25 September 2014)",
                LocalDate.of(2014, 9, 25), LocalDate.of(2015, 12, 16)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, final int gameTextSourceCardId) {
        return TriggerConditions.isAboutToBeLost(game, effectResult, Filters.character)
                ? super.getGameTextRequiredAfterTriggers(game, effectResult, self, gameTextSourceCardId) : null;
    }
}
