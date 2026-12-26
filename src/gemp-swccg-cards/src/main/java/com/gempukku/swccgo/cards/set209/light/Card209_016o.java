package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.PutCardFromHandOnUsedPileEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.ForceGenerationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 9
 * Type: Effect
 * Title: A Brave Resistance
 * Text state: o (Printed, 6 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed: deploys with any of your [Episode VII] locations on table at any time, adds 1 to your Force
 * generation at Jakku battlegrounds you occupy, and swaps a Resistance character in hand for any Resistance
 * character in Reserve Deck (once during your deploy phase).
 */
public class Card209_016o extends Card209_016 {
    public Card209_016o() {
        super();
        setGameText("If your [Episode VII] location on table, deploy on table. Your Force generation is +1 at Jakku battlegrounds you occupy. During your deploy phase, may place a Resistance character from hand on top of Used Pile to [upload] a Resistance character. [Immune to Alter.]");
        setTextState(new TextState("209_16", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 9, 6 July 2018)",
                LocalDate.of(2018, 7, 6), LocalDate.of(2019, 12, 8)));
    }

    @Override
    protected boolean checkGameTextDeployRequirements(String playerId, SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return requiredLocationOnTable(playerId, game);
    }

    // Strike Planning is not named by this text state

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        String playerId = self.getOwner();

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ForceGenerationModifier(self, Filters.and(Filters.Jakku_battleground, Filters.occupies(playerId)), 1, playerId));

        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();

        GameTextActionId gameTextActionId = GameTextActionId.A_BRAVE_RESISTANCE__UPLOAD_RESISTANCE_CHARACTER;

        // Check condition(s)
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.isDuringYourPhase(game, self, Phase.DEPLOY)
                && GameConditions.hasHand(game, playerId)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)
                && GameConditions.hasInHand(game, playerId, Filters.Resistance_character)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Place Resistance character from hand on Used Pile");
            action.setActionMsg("Take a Resistance character into hand from Reserve Deck");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendTargeting(
                    new ChooseCardFromHandEffect(action, playerId, Filters.Resistance_character) {
                        @Override
                        protected void cardSelected(SwccgGame game, PhysicalCard selectedCard) {
                            // Pay cost(s)
                            action.appendCost(
                                    new PutCardFromHandOnUsedPileEffect(action, playerId, selectedCard, false));
                            // Perform result(s)
                            action.appendEffect(
                                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.and(Filters.Resistance_character, takenCharacterFilter(game, selectedCard)), true));
                        }
                    }
            );
            actions.add(action);
        }
        return actions;
    }

    /** "If your [Episode VII] location on table". */
    protected boolean requiredLocationOnTable(String playerId, SwccgGame game) {
        return GameConditions.canSpotLocation(game, Filters.and(Filters.your(playerId), Icon.EPISODE_VII));
    }

    /** The character that may be taken into hand, given the one placed on Used Pile: any one as first printed. */
    protected Filter takenCharacterFilter(SwccgGame game, PhysicalCard placedCharacter) {
        return Filters.any;
    }
}
