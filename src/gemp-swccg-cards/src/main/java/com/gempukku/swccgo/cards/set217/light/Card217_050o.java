package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.SendMessageEffect;
import com.gempukku.swccgo.logic.effects.ShowCardOnScreenEffect;
import com.gempukku.swccgo.logic.effects.ShuffleReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardsFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalForceGenerationModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.ChoiceMadeResult;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 17
 * Type: Epic Event
 * Title: The Force Is Strong In My Family
 * Text state: o (as first published)
 * <p>
 * Reads the printed words this way: an option may be chosen when its main character (Anakin, [Reflections II] Luke, Rey)
 * is in your Reserve Deck; you then show any number (at least one) of the characters the option names. Only the cards
 * shown may deploy as Jedi, not other copies or versions. If no main character is in Reserve Deck, any option may be
 * chosen and nothing is revealed
 */
public class Card217_050o extends Card217_050 {
    private static final String MY_FATHER_HAS_IT = "My Father Has It";
    private static final String I_HAVE_IT = "I Have It";
    private static final String YOU_HAVE_THAT_POWER_TOO = "You Have That Power, Too";

    public Card217_050o() {
        setGameText("Deploy on table (only at start of game) and choose (reveal corresponding characters from Reserve Deck): My Father Has It: Anakin (and [Episode I] Obi-Wan) I Have It: [Reflections II] Luke (and [Set 1] Obi-Wan) You Have That Power, Too: Rey (and [Episode VII] Luke) Your total Force generation is +1. You may not deploy non-battleground locations (except Saddle and huts) or Jedi (except Yoda and the revealed cards). If you just initiated battle involving a Skywalker (or if opponent's Sidious just lost from table), may retrieve 1 Force.");
        setTextState(new TextState("217_50", "Printed",
                "PC card image, 21 December 2021",
                LocalDate.of(2021, 12, 21), LocalDate.of(2022, 4, 21)));
    }

    private static Filter mainCharacter(String option) {
        switch (option) {
            case MY_FATHER_HAS_IT:
                return Filters.Anakin;
            case I_HAVE_IT:
                return Filters.and(Icon.REFLECTIONS_II, Filters.Luke);
            default:
                return Filters.Rey;
        }
    }

    private static Filter otherCharacter(String option) {
        switch (option) {
            case MY_FATHER_HAS_IT:
                return Filters.and(Icon.EPISODE_I, Filters.ObiWan);
            case I_HAVE_IT:
                return Filters.and(Icon.VIRTUAL_SET_1, Filters.ObiWan);
            default:
                return Filters.and(Icon.EPISODE_VII, Filters.Luke);
        }
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        if (!TriggerConditions.justDeployed(game, effectResult, self))
            return null;

        final String playerId = self.getOwner();
        List<PhysicalCard> reserveDeck = game.getGameState().getReserveDeck(playerId);
        List<String> options = new ArrayList<>();
        for (String option : List.of(MY_FATHER_HAS_IT, I_HAVE_IT, YOU_HAVE_THAT_POWER_TOO)) {
            if (Filters.canSpot(reserveDeck, game, mainCharacter(option)))
                options.add(option);
        }
        final boolean reveals = !options.isEmpty();
        if (!reveals)
            options.addAll(List.of(MY_FATHER_HAS_IT, I_HAVE_IT, YOU_HAVE_THAT_POWER_TOO));

        final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        action.setPerformingPlayer(playerId);
        action.appendEffect(
                new PlayoutDecisionEffect(action, playerId, new MultipleChoiceAwaitingDecision("Choose an option", options.toArray(new String[0])) {
                    @Override
                    protected void validDecisionMade(int index, final String result) {
                        self.setWhileInPlayData(new WhileInPlayData(result, new ArrayList<>()));
                        action.appendEffect(
                                new SendMessageEffect(action, playerId + " chooses " + result));
                        if (reveals) {
                            action.appendEffect(
                                    new ChooseCardsFromReserveDeckEffect(action, playerId, 1, Integer.MAX_VALUE, Filters.or(mainCharacter(result), otherCharacter(result))) {
                                        @Override
                                        public String getChoiceText(int numCardsToChoose) {
                                            return "Choose characters to reveal";
                                        }

                                        @Override
                                        protected void cardsSelected(SwccgGame game, Collection<PhysicalCard> selectedCards) {
                                            self.setWhileInPlayData(new WhileInPlayData(result, new ArrayList<>(selectedCards)));
                                            if (!selectedCards.isEmpty()) {
                                                action.appendEffect(
                                                        new SendMessageEffect(action, playerId + " reveals " + GameUtils.getAppendedNames(selectedCards) + " from Reserve Deck"));
                                                for (PhysicalCard revealed : selectedCards)
                                                    action.appendEffect(
                                                            new ShowCardOnScreenEffect(action, revealed));
                                            }
                                        }
                                    });
                            action.appendEffect(
                                    new ShuffleReserveDeckEffect(action));
                        }
                        action.appendEffect(new PassthruEffect(action) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                game.getActionsEnvironment().emitEffectResult(new ChoiceMadeResult(playerId, self, result));
                                game.getModifiersQuerying().setExtraInformationForArchetypeLabel(playerId,
                                        MY_FATHER_HAS_IT.equals(result) ? "Anakin" : I_HAVE_IT.equals(result) ? "Luke" : "Rey");
                            }
                        });
                    }
                }));
        return Collections.singletonList(action);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        final int permCardId = self.getPermanentCardId();
        Filter revealedCards = new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                WhileInPlayData data = gameState.findCardByPermanentId(permCardId).getWhileInPlayData();
                if (data == null || data.getPhysicalCards() == null)
                    return false;
                for (PhysicalCard revealed : data.getPhysicalCards()) {
                    if (revealed.getPermanentCardId() == physicalCard.getPermanentCardId())
                        return true;
                }
                return false;
            }
        };

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new TotalForceGenerationModifier(self, 1, self.getOwner()));
        modifiers.add(new MayNotDeployModifier(self, Filters.and(Filters.location, Filters.not(Filters.battleground), Filters.not(Filters.or(Filters.AhchTo_Saddle, Filters.hut))), self.getOwner()));
        modifiers.add(new MayNotDeployModifier(self, Filters.and(Filters.Jedi, Filters.not(Filters.or(Filters.Yoda, revealedCards))), self.getOwner()));
        return modifiers;
    }
}
