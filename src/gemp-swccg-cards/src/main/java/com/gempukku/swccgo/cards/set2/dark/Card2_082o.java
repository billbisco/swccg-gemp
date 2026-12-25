package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotExistAtLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotExistAtTargetModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: A New Hope
 * Title: Advosze
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Advosze]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed he adds 2 only to power of a starship he pilots (the errata: "anything he pilots"), and the limit is one
 * Advosze per site or starship, not per location (two aboard different starships at a system are allowed).
 */
public class Card2_082o extends Card2_082 {
    public Card2_082o() {
        super();
        setGameText("Whenever you deploy a weapon or device from your hand at same location, immediately activate 1 Force as a 'kickback.' Adds 2 to power of any starship he pilots. Limit of one Advosze per site or starship.");
        setTextState(new TextState("2_82", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    private Filter getOtherAdvoszeFilter(PhysicalCard self) {
        return Filters.and(Filters.other(self), Filters.Advosze);
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotDeployToLocationModifier(self, Filters.and(Filters.site, Filters.sameLocationAs(self, getOtherAdvoszeFilter(self)))));
        modifiers.add(new MayNotDeployToTargetModifier(self, Filters.and(Filters.starship, Filters.hasAboard(self, getOtherAdvoszeFilter(self)))));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 2, Filters.starship));
        modifiers.add(new MayNotExistAtLocationModifier(self, Filters.and(Filters.site, Filters.sameLocationAs(self, getOtherAdvoszeFilter(self)))));
        modifiers.add(new MayNotExistAtTargetModifier(self, Filters.and(Filters.starship, Filters.hasAboard(self, getOtherAdvoszeFilter(self)))));
        return modifiers;
    }
}
