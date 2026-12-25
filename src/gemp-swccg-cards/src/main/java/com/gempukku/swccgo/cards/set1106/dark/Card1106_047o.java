package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.CancelCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: The Emperor's Prize (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Needs Luke on table; canceled when he is present, or when Bring Him Before Me / Take Your Father's Place is on table.
 */
public class Card1106_047o extends Card1106_047 {
    public Card1106_047o() {
        super();
        setGameText("Deploy on Vader if Luke on table. While Vader is present at a battleground site, opponent loses 1 Force on each of their move phases. Canceled when Luke present or if Bring Him Before Me/Take Your Father's Place on table.");
        setTextState(new TextState("1106_47", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected boolean checkGameTextDeployRequirements(String playerId, SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return GameConditions.canSpot(game, self, Filters.Luke);
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);

        if (TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.canSpot(game, self, Filters.or(Filters.Bring_Him_Before_Me, Filters.Take_Your_Fathers_Place, Filters.and(Filters.Luke, Filters.present(self))))) {
            RequiredGameTextTriggerAction cancel = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            cancel.setSingletonTrigger(true);
            cancel.setText("Cancel");
            cancel.setActionMsg("Cancel " + GameUtils.getCardLink(self));
            cancel.appendEffect(
                    new CancelCardOnTableEffect(cancel, self));
            return Collections.singletonList(cancel);
        }

        if (TriggerConditions.isEndOfOpponentsPhase(game, self, effectResult, Phase.MOVE)
                && GameConditions.isOnceDuringOpponentsPhase(game, self, playerId, gameTextSourceCardId, Phase.MOVE)
                && GameConditions.canSpot(game, self, Filters.personaPresentAt(Filters.Vader, Filters.battleground_site))) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Make opponent lose 1 Force");
            action.appendEffect(
                    new LoseForceEffect(action, opponent, 1));
            return Collections.singletonList(action);
        }
        return null;
    }
}
