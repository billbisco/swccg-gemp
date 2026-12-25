package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 19: A Great Tactician Creates Plans
 * Text state: o1 (PC-E1) (docs/legacy-versions.md "Text states")
 */
public class Card219_001o1 extends Card219_001 {
    public Card219_001o1() {
        super();
        setGameText("Deploy Lothal system, Advanced Projects Laboratory, Imperial Complex, and Thrawn's Art Collection. " +
                "For remainder of game, you may not deploy Chiraneau or [Episode I] (or [Episode VII]) cards with ability or [Presence]. Once per turn, may [download] a battleground system (or a site to Lothal). " +
                "While this side up, Imperial Star Destroyers deploy -1 (-3 if Chimaera). " +
                "Flip this card during any deploy phase if Thrawn at a battleground and two artwork cards on table.");
        setTextState(new TextState("219_1", "PC-E1",
                "PC card image, 12 December 2022",
                LocalDate.of(2022, 12, 12), LocalDate.of(2024, 12, 30)));
    }

    static Modifier mayNotDeployChiraneau(PhysicalCard self) {
        return new MayNotDeployModifier(self, Filters.or(Filters.Chiraneau, Card219_001o.episodeCards(self)), self.getOwner());
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(mayNotDeployChiraneau(self));
        modifiers.add(Card219_001o.starDestroyersDeployForLess(self));
        return modifiers;
    }
}
