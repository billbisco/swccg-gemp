package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.cards.AbstractSith;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.ExchangeCardInHandWithCardInLostPileEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 7
 * Text state: 207_23o (docs/legacy-versions.md "Text states")
 * <p>
 * Savage Opress as first published: deploy 8, -1 for each other Sith character at the location he deploys to (not on
 * table); an assassin.
 */
public class Card207_023o extends AbstractSith {
    public Card207_023o() {
        super(Side.DARK, 1, 8, 8, 4, 5, "Savage Opress", Uniqueness.UNIQUE, ExpansionSet.SET_7, Rarity.V);
        setLore("Dathomirian assassin.");
        setGameText("Deploys -1 for each other Sith character here (limit -4). Once per game, may exchange a card in hand with a Sith character in Lost Pile. Immune to attrition < 3.");
        addIcons(Icon.PILOT, Icon.WARRIOR, Icon.SEPARATIST, Icon.EPISODE_I, Icon.VIRTUAL_SET_7);
        setSpecies(Species.DATHOMIRIAN);
        addKeywords(Keyword.ASSASSIN);
        setTextState(new TextState("207_23", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 7 released 13 July 2017",
                LocalDate.of(2017, 7, 13), LocalDate.of(2022, 4, 21)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        // One modifier for each number of other Sith characters there: they add up to -1 for each (limit -4)
        for (int i = 1; i <= 4; ++i)
            modifiers.add(new DeployCostToLocationModifier(self, -1, withAtLeastOtherSith(self, i)));
        return modifiers;
    }

    private static Filter withAtLeastOtherSith(final PhysicalCard self, final int count) {
        return new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return Filters.location.accepts(gameState, modifiersQuerying, physicalCard)
                        && Filters.countActive(gameState.getGame(), self, Filters.and(Filters.other(self), Filters.Sith, Filters.at(physicalCard))) >= count;
            }
        };
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.SAVAGE_OPRESS__EXCHANGE_CARD_IN_HAND_WITH_SITH_IN_LOST_PILE;

        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.hasHand(game, playerId)
                && GameConditions.hasLostPile(game, playerId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Exchange card in hand with card in Lost Pile");
            action.setActionMsg("Exchange a card in hand with a Sith character in Lost Pile");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerGameEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new ExchangeCardInHandWithCardInLostPileEffect(action, playerId, Filters.any, Filters.Sith));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 3));
        return modifiers;
    }
}
