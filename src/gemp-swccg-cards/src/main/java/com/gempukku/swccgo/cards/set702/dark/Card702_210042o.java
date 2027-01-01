package com.gempukku.swccgo.cards.set702.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerBattleEffect;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.ExchangeCardInHandWithCardInLostPileEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Virtual Modern blanked
 * Type: Objective
 * Former PC id: 210_42 until 15 July 2023
 * Title: Ralltiir Operations / In The Hands Of The Empire (V)
 * Text state: o (Printed, 7 January 2019; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed: as PC-E1 (Card702_210042o1), but spaceport sites are not immune to Always Thinking With Your
 * Stomach (the 7 side cancels it), and once per battle, when you draw battle destiny, a card in hand may be
 * exchanged with one of the same card type in Lost Pile (moved to Insignificant Rebellion (V) by the errata).
 */
public class Card702_210042o extends Card702_210042o1 {
    public Card702_210042o() {
        super();
        setGameText("Deploy Ralltiir system. For remainder of game, spaceport sites are immune to He Hasn't Come Back Yet and Ounee Ta. Your Force generation is +1 at each Ralltiir location. Once per battle, when you draw battle destiny, may exchange a card in hand with a card of same card type in Lost Pile. While this side up, once per turn, may [download] a site (or non-unique Imperial) to Ralltiir. Flip this card if Imperials control at least three Ralltiir sites and opponent controls no Ralltiir locations.");
        setTextState(new TextState("702_210042", "Printed",
                "PC card image, 7 January 2019 (Virtual Set 10, 8 January 2019)",
                LocalDate.of(2019, 1, 7), LocalDate.of(2019, 12, 8)));
    }

    @Override
    protected List<String> titlesSpaceportSitesAreImmuneTo() {
        return List.of(Title.He_Hasnt_Come_Back_Yet, Title.Ounee_Ta);
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        return exchangeWhenYouDrawBattleDestiny(playerId, game, effectResult, self, gameTextSourceCardId);
    }

    /**
     * "For remainder of game: once per battle, when you draw battle destiny, may exchange a card in hand with a card of
     * same card type in Lost Pile." On both sides of the Objective.
     */
    static List<OptionalGameTextTriggerAction> exchangeWhenYouDrawBattleDestiny(final String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.INSIGNIFICANT_REBELLION__LOST_PILE_SWAP;

        // Check condition(s)
        if (TriggerConditions.isBattleDestinyJustDrawnBy(game, effectResult, playerId)
                && GameConditions.isOncePerBattle(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.hasHand(game, playerId)
                && GameConditions.canSearchLostPile(game, playerId, self, gameTextActionId)) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Exchange a card in hand with a card in Lost Pile");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerBattleEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new ChooseCardFromHandEffect(action, playerId) {
                        @Override
                        protected void cardSelected(SwccgGame game, PhysicalCard selectedCard) {
                            Filter sameCardType = Filters.none;
                            for (CardType cardType : game.getModifiersQuerying().getCardTypes(game.getGameState(), selectedCard)) {
                                sameCardType = Filters.or(sameCardType, Filters.type(cardType));
                            }
                            action.appendEffect(
                                    new ExchangeCardInHandWithCardInLostPileEffect(action, playerId, selectedCard, sameCardType));
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }
}
