package com.gempukku.swccgo.cards.set1107.light;

import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.DeploymentRestrictionsOption;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToTargetFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromBottomOfForcePileEffect;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotHaveGameTextCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.MayUseWeaponModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Chewbacca, Protector (V)
 * Text state: o (Original Virtual Set 7 slip (16 July 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Protects Leia, and lets you take the bottom card of Force Pile, from a related site too.
 */
public class Card1107_001o extends Card1107_001 {
    public Card1107_001o() {
        super();
        setGameText("Deploys free to Coruscant and is a spy there. While with Leia (or at a related site), her game text may not be canceled, and, once per turn, you may take the bottom card of your Force Pile into hand. During your deploy phase, you may [download] Boushh or a Vibro-Ax on him.");
        setTextState(new TextState("1107_1", "Printed",
                "Original Virtual Set 7 slip (16 July 2004)",
                LocalDate.of(2004, 7, 16), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new KeywordModifier(self, new AtCondition(self, Filters.Coruscant_location), Keyword.SPY));
        modifiers.add(new MayNotHaveGameTextCanceledModifier(self, Filters.and(Filters.Leia, Filters.or(Filters.with(self), Filters.atSameOrRelatedSite(self))),
                new OnTableCondition(self, Filters.Leia)));
        modifiers.add(new MayUseWeaponModifier(self, Filters.and(Filters.Vibro_Ax, Filters.attachedTo(self))));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();
        GameTextActionId gameTextActionId = GameTextActionId.OVS__CHEWBACCA_PROTECTOR__DEPLOY_BOUSHH_OR_VIBRO_AX;

        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.DEPLOY)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            Filter boushh = Filters.title(Title.Boushh);
            final TopLevelGameTextAction boushhAction = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            boushhAction.setText("Deploy Boushh from Reserve Deck");
            boushhAction.appendUsage(
                    new OncePerPhaseEffect(boushhAction));
            boushhAction.setActionMsg("Deploy Boushh from Reserve Deck");
            boushhAction.appendEffect(
                    new DeployCardFromReserveDeckEffect(boushhAction, boushh, true));
            actions.add(boushhAction);

            final TopLevelGameTextAction axAction = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            axAction.setText("Deploy Vibro-Ax on Chewie");
            axAction.appendUsage(
                    new OncePerPhaseEffect(axAction));
            axAction.setActionMsg("Deploy a Vibro-Ax on " + GameUtils.getCardLink(self) + " from Reserve Deck");
            axAction.appendEffect(
                    new DeployCardToTargetFromReserveDeckEffect(axAction, Filters.and(Filters.weapon, Filters.Vibro_Ax),
                            Filters.sameCardId(self), false, DeploymentRestrictionsOption.ignoreLocationDeploymentRestrictions(), true));
            actions.add(axAction);
        }

        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId)
                && GameConditions.canSpot(game, self, Filters.and(Filters.Leia, Filters.or(Filters.with(self), Filters.atSameOrRelatedSite(self))))
                && GameConditions.hasForcePile(game, playerId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId);
            action.setText("Take bottom card of Force Pile into hand");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new TakeCardIntoHandFromBottomOfForcePileEffect(action, playerId));
            actions.add(action);
        }
        return actions;
    }
}
