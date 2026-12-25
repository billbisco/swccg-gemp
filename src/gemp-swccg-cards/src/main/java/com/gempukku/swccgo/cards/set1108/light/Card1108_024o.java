package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotBeAttackedModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeFlippedModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Yarna d'al' Gargan (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Deploys without the Objective; what it protects needs Agents In The Court or No Love For The Empire on table.
 */
public class Card1108_024o extends Card1108_024 {
    public Card1108_024o() {
        super();
        setGameText("Deploy on table. While Agents In The Court or No Love For The Empire on table, Bo Shuda may not be canceled, creatures cannot attack your characters at Tatooine sites, and once per deploy phase you may use 1 Force to [download] a Tatooine battleground location. While No Love For The Empire on table, it may not flip.");
        setTextState(new TextState("1108_24", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OVS__YARNA__DEPLOY_TATOOINE_BATTLEGROUND;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canSpot(game, self, Filters.or(Filters.Agents_In_The_Court, Filters.No_Love_For_The_Empire))
                && GameConditions.canUseForce(game, playerId, 1)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy Tatooine battleground from Reserve Deck");
            action.setActionMsg("Deploy a Tatooine battleground location from Reserve Deck");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendCost(
                    new UseForceEffect(action, playerId, 1));
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.and(Filters.Tatooine_location, Filters.battleground), true));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected boolean checkGameTextDeployRequirements(String playerId, SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return true;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        Condition objectiveOnTable = new OnTableCondition(self, Filters.or(Filters.Agents_In_The_Court, Filters.No_Love_For_The_Empire));
        modifiers.add(new MayNotBeFlippedModifier(self, Filters.No_Love_For_The_Empire));
        modifiers.add(new MayNotBeCanceledModifier(self, Filters.Bo_Shuda, objectiveOnTable));
        MayNotBeAttackedModifier mayNotBeAttacked = new MayNotBeAttackedModifier(self, Filters.and(Filters.your(self), Filters.character, Filters.at(Filters.Tatooine_site)));
        mayNotBeAttacked.appendCondition(objectiveOnTable);
        modifiers.add(mayNotBeAttacked);
        return modifiers;
    }
}
