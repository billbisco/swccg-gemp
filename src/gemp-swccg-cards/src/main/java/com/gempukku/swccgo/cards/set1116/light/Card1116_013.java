package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.cards.AbstractRebel;
import com.gempukku.swccgo.cards.conditions.CardsInHandEqualToOrMoreThanCondition;
import com.gempukku.swccgo.cards.conditions.DuringBattleWithParticipantCondition;
import com.gempukku.swccgo.cards.conditions.HitCondition;
import com.gempukku.swccgo.cards.conditions.StackedOnCondition;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.evaluators.ConstantEvaluator;
import com.gempukku.swccgo.logic.modifiers.*;
import java.util.List;

/** Legacy Set 16 Chewbacca Of Kashyyyk, final printed36E. */
public class Card1116_013 extends AbstractRebel {
    public Card1116_013() {
        super(Side.LIGHT, 1, 6, 7, 2, 7, "Chewbacca Of Kashyyyk", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_16, Rarity.V);
        setVirtualSuffix(true);
        setArmor(4); setSpecies(Species.WOOKIEE);
        setLore("Wookiee scout. Volunteered for Han's Endor strike team. Keeps his distance, but doesn't look like he's keeping his distance. Always thinks with his stomach.");
        setGameText("[Pilot] 2. Deploys -2 to Kashyyyk. While stacked on Grrrghrrrgh!, Wookiees are power and forfeit +1. While hit, Chewie's power is doubled. If you have 8 or more cards in hand, add one destiny to total power in any battle involving your Wookiee.");
        addIcons(Icon.ENDOR, Icon.PILOT, Icon.WARRIOR, Icon.EPISODE_I);
        addKeywords(Keyword.SCOUT); addPersona(Persona.CHEWIE);
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        return List.of(new DeployCostToLocationModifier(self, -2, Filters.Kashyyyk_location));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        String playerId = self.getOwner();
        Condition wookieeBattleWithEightCards = new AndCondition(
                new DuringBattleWithParticipantCondition(Filters.and(Filters.your(self), Filters.Wookiee)),
                new CardsInHandEqualToOrMoreThanCondition(playerId, 8));

        return List.of(new AddsPowerToPilotedBySelfModifier(self, 2),
                new PowerMultiplierModifier(self, self, new HitCondition(self), 2),
                new AddsDestinyToPowerModifier(self, wookieeBattleWithEightCards, new ConstantEvaluator(1), playerId, true));
    }

    @Override
    protected List<Modifier> getGameTextWhileStackedModifiers(SwccgGame game, PhysicalCard self) {
        StackedOnCondition stacked = new StackedOnCondition(self, Filters.title("Grrrghrrrgh!"));
        return List.of(new PowerModifier(self, Filters.Wookiee, stacked, 1),
                new ForfeitModifier(self, Filters.Wookiee, stacked, 1));
    }
}
