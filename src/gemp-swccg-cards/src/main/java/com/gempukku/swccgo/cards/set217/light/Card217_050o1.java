package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.cards.conditions.InPlayDataEqualsCondition;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalForceGenerationModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 17
 * Type: Epic Event
 * Title: The Force Is Strong In My Family
 * Text state: o1 (Players Committee errata E1): your lightsabers may still be stolen
 */
public class Card217_050o1 extends Card217_050 {
    private static final String MY_FATHER_HAS_IT = "My Father Has It";
    private static final String I_HAVE_IT = "I Have It";
    private static final String YOU_HAVE_THAT_POWER_TOO = "You Have That Power, Too";

    public Card217_050o1() {
        setGameText("Deploy on table (only at start of game) and choose: My Father Has It: Anakin (and [Episode I] Obi-Wan) I Have It: Luke (and [Set 1] Obi-Wan) You Have That Power, Too: Rey (and [Episode VII] Luke) [Set 16] Anakin is deploy -1. Your total Force generation is +1. You may not deploy Boss Nass' Chambers or Jedi (except Yoda and the chosen characters). If you just initiated battle involving a Skywalker (or if opponent's Sidious just lost from table), may retrieve 1 Force.");
        setTextState(new TextState("217_50", "PC-E1",
                "Players Committee errata (E1), 21 April 2022",
                LocalDate.of(2022, 4, 21), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Filter myFatherHasItFilter = Filters.or(Filters.Anakin, Filters.and(Icon.EPISODE_I, Filters.ObiWan));
        Filter iHaveItFilter = Filters.or(Filters.Luke, Filters.and(Icon.VIRTUAL_SET_1, Filters.ObiWan));
        Filter youHaveThatPowerTooFilter = Filters.or(Filters.Rey, Filters.and(Icon.EPISODE_VII, Filters.Luke));

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new TotalForceGenerationModifier(self, 1, self.getOwner()));
        modifiers.add(new MayNotDeployModifier(self, Filters.Boss_Nass_Chambers, self.getOwner()));
        modifiers.add(new MayNotDeployModifier(self, Filters.and(Filters.Jedi, Filters.except(Filters.or(Filters.Yoda, myFatherHasItFilter))), new InPlayDataEqualsCondition(self, MY_FATHER_HAS_IT), self.getOwner()));
        modifiers.add(new MayNotDeployModifier(self, Filters.and(Filters.Jedi, Filters.except(Filters.or(Filters.Yoda, iHaveItFilter))), new InPlayDataEqualsCondition(self, I_HAVE_IT), self.getOwner()));
        modifiers.add(new MayNotDeployModifier(self, Filters.and(Filters.Jedi, Filters.except(Filters.or(Filters.Yoda, youHaveThatPowerTooFilter))), new InPlayDataEqualsCondition(self, YOU_HAVE_THAT_POWER_TOO), self.getOwner()));
        modifiers.add(new DeployCostModifier(self, Filters.and(Icon.VIRTUAL_SET_16, Filters.Anakin), -1));
        return modifiers;
    }
}
