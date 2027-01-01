package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToLocationFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.UsedInterruptModifier;

import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 11
 * Type: Device
 * Title: Cyborg Construct (V)
 * Text state: o, as first published (2 August 2019; the pre-release image of 1 August 2019 prints the same words) (docs/legacy-versions.md "Text states")
 * <p>
 * Works while the alien is "at" a Scomp link, so also aboard an enclosed vehicle there; the errata needs it "present with" one.
 */
public class Card211_054o extends Card211_054 {
    public Card211_054o() {
        super();
        setGameText("Deploy on an alien of ability < 3. While at a Scomp link, Computer Interface is a Used Interrupt, and once per turn may use 1 Force to [upload] Computer Interface. Once per turn, if on Lobot, may [download] a trooper here.");
        setTextState(new TextState("211_54", "Printed",
                "PC card image, 2 August 2019 (Virtual Set 11)",
                LocalDate.of(2019, 8, 2), LocalDate.of(2023, 3, 29)));
    }

    private static Filter atScompLink() {
        return Filters.or(Filters.at_Scomp_Link, Filters.at(Filters.icon(Icon.SCOMP_LINK)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        final int permCardId = self.getPermanentCardId();
        Condition atScompLink = new Condition() {
            @Override
            public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                return atScompLink().accepts(gameState, modifiersQuerying, gameState.findCardByPermanentId(permCardId));
            }
        };

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new UsedInterruptModifier(self, Filters.title(Title.Computer_Interface), atScompLink));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();

        GameTextActionId uploadComputerInterface = GameTextActionId.CYBORG_CONSTRUCT_UPLOAD_COMPUTER_INTERFACE;
        if(GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, uploadComputerInterface)
                && atScompLink().accepts(game, self)
                && GameConditions.hasReserveDeck(game, playerId)
                && GameConditions.canUseForce(game, playerId, 1)){
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, uploadComputerInterface);

            action.setText("Upload Computer Interface.");
            action.setActionMsg("Upload Computer Interface.");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action)
            );
            action.appendEffect(
                    new UseForceEffect(action, playerId, 1)
            );
            action.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.title(Title.Computer_Interface), true)
            );

            actions.add(action);
        }

        GameTextActionId downloadTrooper = GameTextActionId.CYBORG_CONSTRUCT_DOWNLOAD_TROOPER;
        if(GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, downloadTrooper)
                && GameConditions.isPhaseForPlayer(game, Phase.DEPLOY, playerId)
                && GameConditions.isAttachedTo(game, self, Filters.Lobot)
                && GameConditions.hasReserveDeck(game, playerId)){
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, downloadTrooper);

            action.setText("Download a trooper.");
            action.setActionMsg("Download a trooper.");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action)
            );
            action.appendEffect(
                    new DeployCardToLocationFromReserveDeckEffect(action,Filters.trooper, Filters.sameLocation(self), true)
            );

            actions.add(action);
        }

        return actions;
    }
}
