package com.gempukku.swccgo.cards.set702.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ExtraForceCostToDeployCardForFreeExceptByOwnGametextModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Imperial Detention
 * Text state: o (Virtual Defensive Shields (Players Committee, 24 September 2014); same words on the card image of July 2022; docs/legacy-versions.md "Text states")
 * <p>
 * Does not limit [Jabba's Palace] I Must Be Allowed To Speak.
 */
public class Card702_200098o extends Card702_200098 {
    public Card702_200098o() {
        super();
        setGameText("Plays on table. For opponent to deploy a character, starship, or vehicle for free (except by that card's own game text), opponent must first use 2 Force.");
        setTextState(new TextState("702_200098", "Printed",
                "Virtual Defensive Shields (Players Committee, 24 September 2014); same words on the card image of July 2022",
                LocalDate.of(2014, 9, 24), LocalDate.of(2023, 7, 15)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ExtraForceCostToDeployCardForFreeExceptByOwnGametextModifier(self, Filters.and(Filters.opponents(self), Filters.or(Filters.character, Filters.starship, Filters.vehicle)), 2));
        return modifiers;
    }
}
