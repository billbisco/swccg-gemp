package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 4
 * Text state: 204_35o_BACK (docs/legacy-versions.md "Text states")
 * <p>
 * The Falcon, Junkyard Garbage (vehicle side) as first published: without "even if unpiloted" its immunity to Trample and
 * Unsalvageable works only while it is piloted, like any vehicle's game text.
 */
public class Card204_035o_BACK extends Card204_035_BACK {
    public Card204_035o_BACK() {
        setLore("Han's 'special modifications' for Millennium Falcon included security mechanisms, deflector shields, hull plating, faster hyperdrive and enhanced weapons. Enclosed.");
        setGameText("May not be placed in Reserve Deck. If Falcon about to leave table, place it out of play. May add 2 pilots and 2 passengers. Immune to Trample and Unsalvageable. While Finn or Rey aboard, immune to attrition < 4 (< 6 if both). Once during your move phase, if piloted, may flip this card.");
        setTextState(new TextState("204_35_BACK", "Printed",
                "Virtual Set 4, 29 June 2016 (Master List slip); PC card images uploaded by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2016, 6, 29), LocalDate.of(2017, 4, 14)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiersEvenIfUnpiloted(SwccgGame game, final PhysicalCard self) {
        return new LinkedList<>();
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = super.getGameTextWhileActiveInPlayModifiers(game, self);
        modifiers.add(new ImmuneToTitleModifier(self, Title.Trample));
        modifiers.add(new ImmuneToTitleModifier(self, Title.Unsalvageable));
        return modifiers;
    }
}
