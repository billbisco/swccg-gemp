package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.conditions.InPlayDataSetCondition;
import com.gempukku.swccgo.cards.conditions.UndercoverCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: A New Hope
 * Title: U-3PO (Yoo-Threepio)
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[U-3PO (Yoo-Threepio)]]; superseded by the Players Committee errata (1 February 2023).
 * As printed his game text is canceled once his cover is broken: if he goes Undercover again he adds no power to the Light
 * Side. Otherwise he plays as the current card (Undercover spies deploy only to sites).
 */
public class Card2_107o extends Card2_107 {
    public Card2_107o() {
        super();
        setGameText("Deploy on opponent's side as an Undercover spy (except that if present during a battle at a site, adds its power to Light Side). If spy's 'cover is broken,' the above 'game text' is canceled and Light Side may use as if 'stolen'.");
        setTextState(new TextState("2_107", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(2023, 2, 1)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = super.getGameTextRequiredAfterTriggers(game, effectResult, self, gameTextSourceCardId);
        if (TriggerConditions.coverBroken(game, effectResult, self)) {
            self.setWhileInPlayData(new WhileInPlayData(true));
        }
        return actions;
    }

    /** Game text is canceled after his cover was broken. */
    @Override
    protected Condition getAddsPowerCondition(PhysicalCard self) {
        return new AndCondition(new UndercoverCondition(self), new NotCondition(new InPlayDataSetCondition(self)));
    }
}
