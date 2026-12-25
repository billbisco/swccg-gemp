package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.cards.evaluators.CardMatchesEvaluator;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 19: A Great Tactician Creates Plans
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card219_001o extends Card219_001 {
    public Card219_001o() {
        super();
        setGameText("Deploy Lothal system, Advanced Projects Laboratory, Imperial Complex, and Thrawn's Art Collection. " +
                "For remainder of game, you may not deploy [Episode I] (or [Episode VII]) cards with ability or [Presence], or any admiral (except Thrawn). " +
                "While this side up, Imperial Star Destroyers deploy -1 (-3 if Chimaera). Once per turn, may [download] a battleground system (or a site to Lothal). " +
                "Flip this card during any deploy phase if Thrawn at a battleground and two or more artwork cards on table.");
        setTextState(new TextState("219_1", "Printed",
                "PC card image, 10 August 2022",
                LocalDate.of(2022, 8, 10), LocalDate.of(2022, 12, 12)));
    }

    static Filter episodeCards(PhysicalCard self) {
        return Filters.and(Filters.your(self), Filters.or(Icon.EPISODE_I, Icon.EPISODE_VII), Filters.or(Filters.hasAbilityOrHasPermanentPilotWithAbility, Icon.PRESENCE));
    }

    static Modifier mayNotDeployAdmirals(PhysicalCard self) {
        return new MayNotDeployModifier(self, Filters.or(episodeCards(self), Filters.and(Filters.admiral, Filters.not(Filters.Thrawn))), self.getOwner());
    }

    /** Imperial Star Destroyers deploy -1 (-3 if Chimaera), wherever they deploy. */
    static Modifier starDestroyersDeployForLess(PhysicalCard self) {
        return new DeployCostModifier(self, Filters.and(Filters.Imperial_starship, Filters.Star_Destroyer), new CardMatchesEvaluator(-1, -3, Filters.Chimaera));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(mayNotDeployAdmirals(self));
        modifiers.add(starDestroyersDeployForLess(self));
        return modifiers;
    }
}
