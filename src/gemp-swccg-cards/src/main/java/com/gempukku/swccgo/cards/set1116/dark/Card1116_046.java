package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.cards.AbstractDarkJediMaster;
import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.cards.conditions.HereCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToCardMatchingFilterModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotHaveGameTextCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PoliticsModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToLostPileFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToLostPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToUsedPileFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToUsedPileFromTableResult;

import java.util.List;

/**
 * Set: Virtual Set 16: Revenge Of The Sith
 * Type: Character
 * Subtype: Dark Jedi Master
 * Title: Lord Sidious (V)
 */
public class Card1116_046 extends AbstractDarkJediMaster {
    public Card1116_046() {
        this(ExpansionSet.VIRTUAL_ORIGINAL_SET_16);
        setVirtualSuffix(true);
    }

    /** The same card in another set (the Virtual Block 5 printing 1250_7). */
    protected Card1116_046(ExpansionSet expansionSet) {
        super(Side.DARK, 1, 6, 5, 7, 8, "Lord Sidious", Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setLore("Leader. Trade Federation.");
        setGameText("Whenever a Jedi is forfeited and you have exactly two Dark Jedi on table, retrieve 2 Force. While at your Senate and you have no senators here, Sidious is politics +4 and his game text may not be canceled. Immune to [Virtual Set 3] Leia and attrition.");
        addIcons(Icon.DEATH_STAR_II, Icon.EPISODE_I, Icon.WARRIOR);
        addKeywords(Keyword.LEADER, Keyword.TRADE_FEDERATION);
        addPersona(Persona.SIDIOUS);
    }

    /** The Leia that this printing is immune to: [Virtual Set 3] Leia. */
    protected Filter leiaImmuneTo() {
        return Filters.and(Filters.Leia, new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().getExpansionSet() == ExpansionSet.VIRTUAL_ORIGINAL_SET_3;
            }
        });
    }

    private Condition senateWithoutOwnSenator(PhysicalCard self) {
        return new AndCondition(new AtCondition(self, Filters.and(Filters.your(self), Filters.Galactic_Senate)),
                new NotCondition(new HereCondition(self, Filters.and(Filters.your(self), Filters.senator))));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        return List.of(new PoliticsModifier(self, self, senateWithoutOwnSenator(self), 4),
                new ImmuneToCardMatchingFilterModifier(self, self, leiaImmuneTo()),
                new ImmuneToAttritionModifier(self));
    }

    @Override
    protected List<Modifier> getGameTextWhileInPlayEvenIfGameTextCanceledModifiers(SwccgGame game, PhysicalCard self) {
        return List.of(new MayNotHaveGameTextCanceledModifier(self, senateWithoutOwnSenator(self)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult result,
                                                                                  PhysicalCard self, int sourceId) {
        PhysicalCard forfeited = switch (result) {
            case ForfeitedCardToLostPileFromTableResult event -> event.getCard();
            case ForfeitedCardToUsedPileFromTableResult event -> event.getCard();
            case ForfeitedCardToLostPileFromOffTableResult event -> event.getCard();
            case ForfeitedCardToUsedPileFromOffTableResult event -> event.getCard();
            default -> null;
        };
        if (forfeited == null || !Filters.Jedi.accepts(game, forfeited)
                || Filters.filterAllOnTable(game, Filters.and(Filters.your(self), Filters.Dark_Jedi)).size() != 2) {
            return null;
        }
        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, sourceId);
        action.setText("Retrieve 2 Force");
        action.appendEffect(new RetrieveForceEffect(action, self.getOwner(), 2));
        return List.of(action);
    }
}
