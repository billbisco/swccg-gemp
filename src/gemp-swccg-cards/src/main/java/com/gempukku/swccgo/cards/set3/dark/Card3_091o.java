package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Hoth
 * Title: Snowtrooper
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed he is power -1 only "when at a site other than a Hoth site". Decipher Glossary 2.0 (November 1998)
 * changed it to "when not at a Hoth site" (the current card, Card3_091), which also covers a system or sector
 * (e.g. aboard a starship).
 */
public class Card3_091o extends Card3_091 {
    public Card3_091o() {
        super();
        setGameText("Deploy only on Hoth, but may move elsewhere. Power -1 when at a site other than a Hoth site.");
        setTextState(new TextState("3_91", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new PowerModifier(self, new AtCondition(self, Filters.and(Filters.site, Filters.not(Filters.Hoth_site))), -1));
        return modifiers;
    }
}
