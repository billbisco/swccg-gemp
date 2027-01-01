package com.gempukku.swccgo.cards.set1101.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.modifiers.MayNotPlayModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Black 2 (V)
 * Text state: o (Original Virtual Set 1 slip (5 March 2002); docs/legacy-versions.md "Text states")
 * <p>
 * Organized Attack and All Wings Report In may not be played, by either player (the later slip cancels them).
 */
public class Card1101_008o extends Card1101_008 {
    public Card1101_008o() {
        super();
        setGameText("May add 1 pilot. During your deploy phase, may take one Pride Of The Empire into hand from Reserve Deck; reshuffle. Organized Attack and All Wings Report In may not be played. Immune to attrition < 5 while DS-61-2 piloting.");
        setTextState(new TextState("1101_8", "Printed",
                "Original Virtual Set 1 slip (5 March 2002)",
                LocalDate.of(2002, 3, 5), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.add(new MayNotPlayModifier(self, Filters.or(Filters.Organized_Attack, Filters.All_Wings_Report_In)));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(final SwccgGame game, Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
