package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToTargetFromReserveDeckEffect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Princess Leia (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Only her Blaster Rifle and Sporting Blaster among the blasters.
 */
public class Card1106_017o extends Card1106_017 {
    public Card1106_017o() {
        super();
        setGameText("Once per turn, may [download] Leia's Blaster Rifle, Leia's Sporting Blaster, Leia Of Alderaan, or Reflection to her. Adds one battle destiny if with Han or Vader. May deploy or move as a 'react' to same site as any Imperial. Immune to attrition < 4.");
        setTextState(new TextState("1106_17", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__LEIA_V__DEPLOY_EFFECT_OR_BLASTER;

        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            Filter effectFilter = Filters.or(Filters.Leia_Of_Alderaan, Filters.Reflection);
            final TopLevelGameTextAction effectAction = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            effectAction.setText("Deploy Leia Of Alderaan or Reflection");
            effectAction.setActionMsg("Deploy Leia Of Alderaan or Reflection from Reserve Deck");
            effectAction.appendUsage(
                    new OncePerTurnEffect(effectAction));
            effectAction.appendEffect(
                    new DeployCardFromReserveDeckEffect(effectAction, effectFilter, true));
            actions.add(effectAction);

            Filter matchingBlaster = Filters.or(Filters.title(Title.Leias_Blaster_Rifle), Filters.title(Title.Leias_Sporting_Blaster));
            final TopLevelGameTextAction blasterAction = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            blasterAction.setText("Deploy matching blaster on Leia");
            blasterAction.setActionMsg("Deploy a matching blaster on " + GameUtils.getCardLink(self) + " from Reserve Deck");
            blasterAction.appendUsage(
                    new OncePerTurnEffect(blasterAction));
            blasterAction.appendEffect(
                    new DeployCardToTargetFromReserveDeckEffect(blasterAction, matchingBlaster, Filters.sameCardId(self), true));
            actions.add(blasterAction);
        }
        return actions;
    }
}
