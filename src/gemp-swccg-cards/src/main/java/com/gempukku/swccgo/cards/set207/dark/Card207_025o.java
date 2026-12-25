package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 7
 * Text state: 207_25o (docs/legacy-versions.md "Text states")
 * <p>
 * Establish Secret Base (V) as first published: your Force generation at Endor system may be canceled.
 */
public class Card207_025o extends Card207_025 {
    public Card207_025o() {
        setGameText("Deploy on Bunker if you control that site. Once per turn, may [download] an Endor site. Place Effect in Used Pile if opponent controls this site. [Immune to Alter.]");
        setTextState(new TextState("207_25", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 7 released 13 July 2017",
                LocalDate.of(2017, 7, 13), LocalDate.of(2018, 9, 11)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        return new LinkedList<>();
    }
}
