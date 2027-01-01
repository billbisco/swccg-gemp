package com.gempukku.swccgo.cards.set101.light;

import com.gempukku.swccgo.cards.conditions.ControlsCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Death Star: Level 6 Core Shaft Corridor
 * Text state: o (Premiere Two-Player Introductory Game (Decipher, February 1996); docs/legacy-versions.md "Text states")
 * <p>
 * The power bonus counts only while Luke or Obi-Wan is on Death Star; the 1998 Glossary dropped those words.
 */
public class Card101_001o extends Card101_001 {
    public Card101_001o() {
        super();
        setLocationLightSideGameText("If you control, Luke and Obi-Wan are power +2 on Death Star.");
        setTextState(new TextState("101_1", "Printed",
                "Premiere Two-Player Introductory Game (Decipher, February 1996)",
                LocalDate.of(1996, 2, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new PowerModifier(self, Filters.and(Filters.or(Filters.Luke, Filters.ObiWan), Filters.on(Title.Death_Star)),
                new ControlsCondition(playerOnLightSideOfLocation, self), 2));
        return modifiers;
    }
}
