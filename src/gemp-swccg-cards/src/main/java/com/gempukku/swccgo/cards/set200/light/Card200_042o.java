package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ImmuneToDeployCostModifiersToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 0
 * Type: Effect
 * Title: K'lor'slug (V)
 * Text state: o, as first published (docs/legacy-versions.md "Text states")
 * <p>
 * Saves your characters only, not starships and vehicles, and has the Bad Feeling Have I sentence of the Original Virtual
 * card (1102_12). The errata of 16 December 2015 changed both.
 */
public class Card200_042o extends Card200_042 {
    public Card200_042o() {
        super();
        setGameText("Deploy on table. If your character in battle is about to be lost before the damage segment, it is instead lost at end of battle (if forfeited, forfeit for 0). Non-Jedi, non-[Permanent Weapon] characters may not have their deploy cost modified by Bad Feeling Have I. (Immune to Alter.)");
        setTextState(new TextState("200_42", "Printed",
                "Players Committee Virtual Set 0 card list, 2014 (Scribd copy of the release sheet)",
                LocalDate.of(2014, 9, 24), LocalDate.of(2015, 12, 16)));
    }

    @Override
    protected Filter protectedCards() {
        return Filters.character;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ImmuneToDeployCostModifiersToLocationModifier(self, Filters.and(Filters.character, Filters.not(Filters.Jedi), Filters.not(Filters.character_with_permanent_character_weapon)), Filters.Bad_Feeling_Have_I, Filters.any));
        return modifiers;
    }
}
