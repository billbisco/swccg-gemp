package com.gempukku.swccgo.cards.set202.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.InBattleCondition;
import com.gempukku.swccgo.logic.effects.PutCardFromHandOnForcePileEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.EachBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeDisarmedModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ResetDeployCostModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 2: Like My Father Before Me
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card202_005o extends Card202_005 {
    public Card202_005o() {
        super();
        setGameText("Deploy on table. [Death Star II] Luke is deploy = 6, may not be Disarmed, and, when in battle, adds 1 to each of your battle destiny draws. Once per turn, may [download] Luke's Lightsaber. During your turn, if Luke is at a battleground, may place a card from hand on Force Pile. [Immune to Alter.]");
        setTextState(new TextState("202_5", "Printed",
                "PC card image by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2018, 7, 8), LocalDate.of(2019, 12, 8)));
    }

    @Override
    protected boolean checkGameTextDeployRequirements(String playerId, SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return true;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        Filter deathStarIILuke = Filters.and(Icon.DEATH_STAR_II, Filters.Luke);

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ResetDeployCostModifier(self, deathStarIILuke, 6));
        modifiers.add(new MayNotBeDisarmedModifier(self, deathStarIILuke));
        modifiers.add(new EachBattleDestinyModifier(self, Filters.sameLocationAs(self, deathStarIILuke), new InBattleCondition(self, deathStarIILuke), 1, playerId));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();

        GameTextActionId gameTextActionId = GameTextActionId.LIKE_MY_FATHER_BEFORE_ME__DOWNLOAD_LUKES_LIGHTSABER_OR_PLACE_CARD_ON_FORCE_PILE;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId, Persona.LUKES_LIGHTSABER)) {
            TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy Luke's Lightsaber from Reserve Deck");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.Lukes_Lightsaber, true));
            actions.add(action);
        }

        // "During your turn, ... may place a card from hand": once per turn (Advanced Rulebook, the One Rule).
        gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOnceDuringYourTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.hasHand(game, playerId)
                && GameConditions.canSpot(game, self, Filters.and(Filters.Luke, Filters.at(Filters.battleground)))) {
            TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Place card from hand on Force Pile");
            action.setActionMsg("Place a card from hand on Force Pile");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new PutCardFromHandOnForcePileEffect(action, playerId));
            actions.add(action);
        }
        return actions;
    }
}
