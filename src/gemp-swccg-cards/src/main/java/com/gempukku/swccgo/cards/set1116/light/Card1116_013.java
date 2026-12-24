package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.cards.AbstractRebel;
import com.gempukku.swccgo.cards.conditions.CardsInHandEqualToOrMoreThanCondition;
import com.gempukku.swccgo.cards.conditions.HitCondition;
import com.gempukku.swccgo.cards.conditions.StackedOnCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.InBattleCondition;
import com.gempukku.swccgo.logic.evaluators.ConstantEvaluator;
import com.gempukku.swccgo.logic.modifiers.*;

import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 16: Revenge Of The Sith
 * Type: Character
 * Subtype: Rebel
 * Title: Chewbacca Of Kashyyyk (V)
 */
public class Card1116_013 extends AbstractRebel {
    public Card1116_013() {
        super(Side.LIGHT, 1, 6, 7, 2, 7, "Chewbacca Of Kashyyyk", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_16, Rarity.V);
        setVirtualSuffix(true);
        setArmor(4);
        setSpecies(Species.WOOKIEE);
        setLore("Wookiee scout. Volunteered for Han's Endor strike team. Keeps his distance, but doesn't look like he's keeping his distance. Always thinks with his stomach.");
        setGameText("Adds 2 to power of anything he pilots. Deploys -2 to Kashyyyk. While stacked on Grrrghrrrgh!, Wookiees are power and forfeit +1. While hit, Chewie's power is doubled. If you have 8 or more cards in hand, add one destiny to total power in any battle involving your Wookiee.");
        addIcons(Icon.ENDOR, Icon.PILOT, Icon.WARRIOR, Icon.EPISODE_I);
        addKeywords(Keyword.SCOUT);
        addPersona(Persona.CHEWIE);
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DeployCostToLocationModifier(self, -2, Filters.Kashyyyk_location));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        String playerId = self.getOwner();
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 2));
        modifiers.add(new PowerMultiplierModifier(self, self, new HitCondition(self), 2));
        modifiers.add(new AddsDestinyToPowerModifier(self, new AndCondition(new CardsInHandEqualToOrMoreThanCondition(playerId, 8),
                new InBattleCondition(self, Filters.and(Filters.your(self), Filters.Wookiee))), new ConstantEvaluator(1), playerId, true));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileStackedModifiers(SwccgGame game, PhysicalCard self) {
        StackedOnCondition stackedOnRoar = new StackedOnCondition(self, Filters.title("Grrrghrrrgh!"));
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new PowerModifier(self, Filters.Wookiee, stackedOnRoar, 1));
        modifiers.add(new ForfeitModifier(self, Filters.Wookiee, stackedOnRoar, 1));
        return modifiers;
    }
}
