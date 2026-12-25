package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.SatisfyAllBattleDamageEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.ForfeitCardFromTableEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 3
 * Text state: 203_19o1 (docs/legacy-versions.md "Text states")
 * <p>
 * Diplomatic Mission To Alderaan with the errata of 27 July 2016 (which changed only the 7 side): while with Devastator, at
 * any time in the game, Tantive IV may be forfeited to satisfy all battle damage against you.
 */
public class Card203_019o1 extends Card203_019o2 {
    public Card203_019o1() {
        setGameText("Deploy Tatooine (with Tantive IV, non-[Reflections II] R2-D2, and Stolen Data Tapes there) and Dune Sea. For remainder of game, you may not deploy Sandwhirl or [Episode I] Jedi. While this side up, your Force drains at Tatooine system are -1. Once per turn, may [download] Alderaan or a Tatooine battleground site. While with Devastator, Tantive IV may be forfeited to satisfy all battle damage against you. Flip this card if Stolen Data Tapes 'delivered' and Rebels control two battlegrounds (a site and a system).");
        setTextState(new TextState("203_19", "PC-E1",
                "Players Committee Rules Team, Appendix A addition, 27 July 2016 (7 side only)",
                LocalDate.of(2016, 7, 27), LocalDate.of(2017, 9, 25)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, final EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.isResolvingBattleDamageAndAttrition(game, effectResult, playerId)) {
            PhysicalCard tantiveIV = Filters.findFirstActive(game, self, Filters.and(Filters.Tantive_IV, Filters.participatingInBattle, Filters.with(self, Filters.Devastator)));
            if (tantiveIV != null
                    && GameConditions.canForfeitToSatisfyBattleDamage(game, playerId, tantiveIV)) {

                final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
                action.setText("Forfeit Tantive IV to satisfy all battle damage");
                action.setActionMsg("Forfeit " + GameUtils.getCardLink(tantiveIV) + " to satisfy all battle damage");
                // Pay cost(s)
                action.appendCost(
                        new ForfeitCardFromTableEffect(action, tantiveIV));
                // Perform result(s)
                action.appendEffect(
                        new SatisfyAllBattleDamageEffect(action, playerId));
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
