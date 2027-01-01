package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CaptureWithImprisonmentEffect;
import com.gempukku.swccgo.logic.effects.RestoreCardToNormalEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.AboutToLeaveTableResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set 15: Death Star: Detention Block Corridor (V)
 * Text state: o (as first published; the playtest image of 22 June 2021 prints the same words) (docs/legacy-versions.md "Text states")
 * Superseded by the Players Committee errata sheet (12 December 2022).
 */
public class Card215_007o extends Card215_007 {
    public Card215_007o() {
        super();
        setLocationDarkSideGameText("If Leia is about to be lost from a Death Star site, imprison her here instead (even if inactive).");
        setTextState(new TextState("215_7", "Printed",
                "PC card image, 23 June 2021 (same words on the playtest image, 22 June 2021)",
                LocalDate.of(2021, 6, 23), LocalDate.of(2022, 12, 12)));
    }

    protected boolean isLeiaToImprison(SwccgGame game, EffectResult effectResult) {
        Filter leiaAtDeathStarSite = Filters.and(Filters.Leia, Filters.at(Filters.Death_Star_site));
        return TriggerConditions.isAboutToBeLostIncludingAllCardsSituation(game, effectResult, leiaAtDeathStarSite)
                || TriggerConditions.isAboutToBeForfeitedToLostPile(game, effectResult, leiaAtDeathStarSite);
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextDarkSideTopLevelActions(String playerOnDarkSideOfLocation, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextDarkSideRequiredAfterTriggers(String playerOnDarkSideOfLocation, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        if (isLeiaToImprison(game, effectResult)) {
            final AboutToLeaveTableResult result = (AboutToLeaveTableResult) effectResult;
            final PhysicalCard leia = result.getCardAboutToLeaveTable();
            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setPerformingPlayer(playerOnDarkSideOfLocation);
            action.setText("Imprison Leia");
            action.setActionMsg("Imprison " + GameUtils.getCardLink(leia) + " in " + GameUtils.getCardLink(self));
            action.appendEffect(
                    new PassthruEffect(action) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {
                            result.getPreventableCardEffect().preventEffectOnCard(leia);
                            action.appendEffect(
                                    new RestoreCardToNormalEffect(action, leia));
                            action.appendEffect(
                                    new CaptureWithImprisonmentEffect(action, leia, self, leia.isUndercover(), leia.isMissing()));
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }
}
