package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameModifierEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.SendMessageEffect;
import com.gempukku.swccgo.logic.effects.ShowCardOnScreenEffect;
import com.gempukku.swccgo.logic.effects.ShuffleReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardsFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.IgnoresDeploymentRestrictionsFromCardModifier;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 11
 * Type: Effect
 * Title: Quietly Observing (V)
 * Text state: o (Printed, 2 August 2019; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed: Aurra, Bossk, and Cad are destiny +2; reveals one alien, from hand or Reserve Deck, that is an
 * assassin (not a Black Sun agent) and ignores the deployment restrictions of [Reflections II] and [Theed Palace]
 * objectives.
 */
public class Card211_010o extends Card211_010o1 {
    public Card211_010o() {
        super();
        setGameText("Deploy on table. Aurra, Bossk, and Cad are destiny +2. Once per game, may reveal a unique (•) alien from hand or Reserve Deck (reshuffle); for remainder of game, that card is an assassin and ignores [Reflections II] and [Theed Palace] objective deployment restrictions. [Immune to Alter.]");
        addIcons(Icon.EPISODE_I);
        setTextState(new TextState("211_10", "Printed",
                "PC card image, 2 August 2019 (Virtual Set 11 release); same words on the playtest image of 1 August 2019",
                LocalDate.of(2019, 8, 2), LocalDate.of(2020, 3, 22)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.QUIETLY__OBSERVING_REVEAL;
        final Filter uniqueAlien = Filters.and(Filters.unique, Filters.alien);
        boolean alienInHand = GameConditions.hasInHand(game, playerId, uniqueAlien);

        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && (alienInHand || GameConditions.canSearchReserveDeck(game, playerId, self, gameTextActionId))) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Reveal a unique (•) alien");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerGameEffect(action));
            // Perform result(s)
            if (alienInHand) {
                action.appendEffect(
                        new PlayoutDecisionEffect(action, playerId,
                                new MultipleChoiceAwaitingDecision("Choose where to reveal a unique (•) alien from", new String[]{"Hand", "Reserve Deck"}) {
                                    @Override
                                    protected void validDecisionMade(int index, String result) {
                                        if (index == 0) {
                                            action.appendEffect(
                                                    new ChooseCardFromHandEffect(action, playerId, uniqueAlien) {
                                                        @Override
                                                        protected void cardSelected(SwccgGame game, PhysicalCard selectedCard) {
                                                            appendEffects(game, self, selectedCard, action, false);
                                                        }
                                                    });
                                        }
                                        else {
                                            revealFromReserveDeck(action, playerId, uniqueAlien, self);
                                        }
                                    }
                                }));
            }
            else {
                revealFromReserveDeck(action, playerId, uniqueAlien, self);
            }
            return Collections.singletonList(action);
        }
        return null;
    }

    private void revealFromReserveDeck(final TopLevelGameTextAction action, String playerId, Filter uniqueAlien, final PhysicalCard self) {
        action.appendEffect(
                new ChooseCardsFromReserveDeckEffect(action, playerId, 0, 1, uniqueAlien) {
                    @Override
                    protected void cardsSelected(SwccgGame game, Collection<PhysicalCard> selectedCards) {
                        for (PhysicalCard selectedCard : selectedCards) {
                            appendEffects(game, self, selectedCard, action, true);
                        }
                    }
                });
        action.appendEffect(
                new ShuffleReserveDeckEffect(action));
    }

    @Override
    protected void appendEffects(SwccgGame game, PhysicalCard self, PhysicalCard selectedCard, TopLevelGameTextAction action, boolean fromReserveDeck) {
        Filter sameCard = Filters.and(Filters.your(self), Filters.sameTitleAs(selectedCard, true));
        action.appendEffect(
                new ShowCardOnScreenEffect(action, selectedCard));
        action.appendEffect(
                new SendMessageEffect(action, self.getOwner() + " reveals " + GameUtils.getCardLink(selectedCard) + " from " + (fromReserveDeck ? "Reserve Deck" : "hand")));
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new KeywordModifier(self, sameCard, Keyword.ASSASSIN), GameUtils.getCardLink(selectedCard) + " is an assassin for remainder of game"));
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new IgnoresDeploymentRestrictionsFromCardModifier(self, sameCard, null, self.getOwner(),
                                Filters.and(Filters.Objective, Filters.or(Icon.REFLECTIONS_II, Icon.THEED_PALACE))),
                        GameUtils.getCardLink(selectedCard) + " ignores [Reflections II] and [Theed Palace] objective deployment restrictions for remainder of game"));
    }
}
