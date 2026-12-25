package com.gempukku.swccgo.cards.set1110.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardFromHandEffect;
import com.gempukku.swccgo.logic.effects.choose.ExchangeCardInHandWithCardInLostPileEffect;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ResetPowerModifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * Title: Insignificant Rebellion (V)
 * Text state: o (Original Virtual Set 10 slip (17 July 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Deploys without the Objective, works on both of its sides, and only makes Ralltiir sites immune to Ounee Ta.
 */
public class Card1110_010o extends Card1110_010 {
    public Card1110_010o() {
        super();
        setGameText("Deploy on table. Your troopers are power = 2. While Ralltiir Operations or In The Hands Of The Empire on table: Ralltiir sites are immune to Ounee Ta; you may activate 3 Force when you deploy a site to Ralltiir; whenever you draw battle destiny, you may exchange one card from hand with one card in your Lost Pile of the same card type. [Immune to Alter]");
        setTextState(new TextState("1110_10", "Printed",
                "Original Virtual Set 10 slip (17 July 2005)",
                LocalDate.of(2005, 7, 17), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        boolean objectiveOnTable = GameConditions.canSpot(game, self, OBJECTIVE);

        if (objectiveOnTable && TriggerConditions.justDeployed(game, effectResult, playerId, Filters.Ralltiir_site)
                && GameConditions.canActivateForce(game, playerId)) {
            final OptionalGameTextTriggerAction activate = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            activate.setText("Activate 3 Force");
            activate.appendEffect(
                    new ActivateForceEffect(activate, playerId, 3));
            actions.add(activate);
        }

        GameTextActionId gameTextActionId = GameTextActionId.INSIGNIFICANT_REBELLION__LOST_PILE_SWAP;
        final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
        // Check condition(s)
        if (objectiveOnTable && TriggerConditions.isBattleDestinyJustDrawnBy(game, effectResult, playerId)
                && GameConditions.hasHand(game, playerId)
                && GameConditions.hasLostPile(game, playerId)) {
            action.setText("Exchange a card in hand with a card in Lost Pile");
            action.appendEffect(
                    new ChooseCardFromHandEffect(action, playerId) {
                        @Override
                        protected void cardSelected(SwccgGame game, PhysicalCard selectedCard) {
                            Set<CardType> cardTypes = game.getModifiersQuerying().getCardTypes(game.getGameState(), selectedCard);
                            Filter filterForCardInLostPile = Filters.none;
                            for (CardType cardType : cardTypes) {
                                filterForCardInLostPile = Filters.or(filterForCardInLostPile, Filters.type(cardType));
                            }
                            action.appendEffect(new ExchangeCardInHandWithCardInLostPileEffect(action, playerId, selectedCard, filterForCardInLostPile));
                        }
                    }
            );
            actions.add(action);
        }
        return actions;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(final SwccgGame game, Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    private static final Filter OBJECTIVE = Filters.or(Filters.Ralltiir_Operations, Filters.title(Title.In_The_Hands_Of_The_Empire));

    @Override
    protected boolean checkGameTextDeployRequirements(String playerId, SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return true;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ResetPowerModifier(self, Filters.and(Filters.your(self), Filters.trooper), 2));
        modifiers.add(new ImmuneToTitleModifier(self, Filters.Ralltiir_site, new OnTableCondition(self, OBJECTIVE), Title.Ounee_Ta));
        return modifiers;
    }
}
