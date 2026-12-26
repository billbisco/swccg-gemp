package com.gempukku.swccgo.cards.set701.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Virtual Modern replaced
 * Type: Character
 * Subtype: Rebel
 * Title: Jabba's Prize (V)
 * Text state: o, as first published (docs/legacy-versions.md "Text states")
 * <p>
 * Subtracts one from the cards you may place under your Starting Effect: Anger, Fear, Aggression (V) as first published
 * (200_35o) then takes 14 cards, not 15. The errata of 16 November 2016 removed both limits.
 */
public class Card701_016o extends Card701_016 {
    public Card701_016o() {
        super();
        setGameText("Jabba's Prize is a Light Side card and does not count towards your deck limit (but subtracts one from the number of cards you may place under your Starting Effect). Reveal to opponent when deploying your Starting Effect. For remainder of game, you may not deploy [Maintenance] Falcon. Deploys only at start of game if Jabba's Prize is at Security Tower (replaces opponent's Jabba's Prize imprisoned in Security Tower); otherwise place out of play. May not be placed in Reserve Deck. Jabba's Prize is a persona of Corran Horn only while on table. If Jabba's Prize was just released or leaves table, place it out of play. While Jabba's Prize is at Audience Chamber, opponent's battle destiny draws there are +1.");
        setTextState(new TextState("701_16", "Printed",
                "Players Committee release sheet Set-0.pdf, Internet Archive capture of 6 August 2016",
                LocalDate.of(2014, 9, 24), LocalDate.of(2016, 11, 16)));
    }
}
