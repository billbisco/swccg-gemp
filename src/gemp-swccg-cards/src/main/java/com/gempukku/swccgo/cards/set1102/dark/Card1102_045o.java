package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.cards.conditions.ArmedWithCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.DrawsBattleDestinyIfUnableToOtherwiseModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 2: Our Most Desperate Hour
 * Title: Stormtrooper (V)
 * Text state: o (first slip, by 4 February 2003; docs/legacy-versions.md "Text states")
 * <p>
 * The first slip asks only that he is armed with a Blaster Rifle. The 2006 card adds "present at a site", so aboard an
 * enclosed vehicle he no longer has the forfeit bonus or the battle destiny.
 */
public class Card1102_045o extends Card1102_045 {
    public Card1102_045o() {
        super();
        setGameText("Destiny +2 when drawn for weapon or battle destiny. While armed with a Blaster Rifle, forfeit +2 and draws one battle destiny if not able to otherwise.");
        setTextState(new TextState("1102_45", "Printed",
                "Original Virtual Set 2 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        return armedWithBlasterRifle(self);
    }

    /** "While armed with a Blaster Rifle", wherever the trooper is (shared with Rebel Trooper, Card1102_019o). */
    public static List<Modifier> armedWithBlasterRifle(PhysicalCard self) {
        Condition armed = new ArmedWithCondition(self, Filters.blaster_rifle);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ForfeitModifier(self, armed, 2));
        modifiers.add(new DrawsBattleDestinyIfUnableToOtherwiseModifier(self, armed, 1));
        return modifiers;
    }
}
