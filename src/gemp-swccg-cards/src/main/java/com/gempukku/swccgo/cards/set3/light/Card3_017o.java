package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.EachWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Hoth
 * Title: Rogue Gunner
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Rogue Gunner]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed he adds to weapon destiny only aboard a starship (the errata: "anything he is aboard").
 */
public class Card3_017o extends Card3_017 {
    public Card3_017o() {
        super();
        setGameText("If aboard a starship as a passenger, adds 1 to starship's weapon destiny draws.");
        setTextState(new TextState("3_17", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new EachWeaponDestinyModifier(self, Filters.any, Filters.and(Filters.starship, Filters.hasPassenger(self)), 1));
        return modifiers;
    }
}
