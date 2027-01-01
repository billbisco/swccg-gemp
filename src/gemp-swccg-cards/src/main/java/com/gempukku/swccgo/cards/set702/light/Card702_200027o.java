package com.gempukku.swccgo.cards.set702.light;

import com.gempukku.swccgo.common.Icon;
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
 * Set: Virtual Modern blanked
 * Type: Defensive Shield
 * Title: Goldenrod
 * Text state: o (Printed; docs/legacy-versions.md "Text states")
 * <p>
 * Original text: does not suspend They Must Never Again Leave This City during opponent's first turn. The end date is an
 * upper bound (GEMP changed by 3 September 2021).
 */
public class Card702_200027o extends Card702_200027 {
    public Card702_200027o() {
        super();
        setGameText("Plays on table. For opponent to deploy a character, starship, or vehicle for free (except by that card's own game text), opponent must first use 2 Force.");
        addIcons(Icon.REFLECTIONS_III);
        setTextState(new TextState("702_200027", "Printed",
                "PC Virtual Set 0 sheet, by 2 August 2016",
                LocalDate.of(2016, 8, 2), LocalDate.of(2021, 9, 3)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ExtraForceCostToDeployCardForFreeExceptByOwnGametextModifier(self, Filters.and(Filters.opponents(self), Filters.or(Filters.character, Filters.starship, Filters.vehicle)), 2));
        return modifiers;
    }
}
