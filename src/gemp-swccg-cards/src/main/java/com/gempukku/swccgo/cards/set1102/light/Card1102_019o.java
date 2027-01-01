package com.gempukku.swccgo.cards.set1102.light;

import com.gempukku.swccgo.cards.set1102.dark.Card1102_045o;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Virtual Set 2: Our Most Desperate Hour
 * Title: Rebel Trooper (V)
 * Text state: o (first slip, by 4 February 2003; docs/legacy-versions.md "Text states")
 * <p>
 * As Stormtrooper (V) (Card1102_045o): the first slip does not ask that the trooper is present at a site.
 */
public class Card1102_019o extends Card1102_019 {
    public Card1102_019o() {
        super();
        setGameText("Destiny +2 when drawn for weapon or battle destiny. While armed with a Blaster Rifle, forfeit +2 and draws one battle destiny if not able to otherwise.");
        setTextState(new TextState("1102_19", "Printed",
                "Original Virtual Set 2 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        return Card1102_045o.armedWithBlasterRifle(self);
    }
}
