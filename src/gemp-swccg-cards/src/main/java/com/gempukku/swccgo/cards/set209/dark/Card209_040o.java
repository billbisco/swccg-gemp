package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 9
 * Type: Character
 * Subtype: Imperial
 * Title: Vaneé
 * Text state: o (Printed, 6 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed: destiny 3, and deploys -3 to any site with 'Vader' in its game text (PC-E1, 30 December 2024:
 * destiny 2, -2 to Holotheatre, Meditation Chamber, or a Vader's Castle site).
 */
public class Card209_040o extends Card209_040 {
    public Card209_040o() {
        super(3);
        setGameText("Deploys -3 to a site with 'Vader' in game text. Once during your turn, may activate 1 Force. Once per game, may [upload] a card with 'Vader' in title.");
        setTextState(new TextState("209_40", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 9, 6 July 2018); same words on the image of 10 July 2022",
                LocalDate.of(2018, 7, 6), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new DeployCostToLocationModifier(self, -3, Filters.and(Filters.site, Filters.gameTextContains("Vader"))));
        return modifiers;
    }
}
