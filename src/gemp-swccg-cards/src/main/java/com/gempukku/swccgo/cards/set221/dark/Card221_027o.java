package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 21
 * Type: Effect
 * Title: Power Of The Hutt (V)
 * Text state: o (as first published): cancels all of [Reflections III] Leia's game text
 */
public class Card221_027o extends Card221_027 {
    public Card221_027o() {
        setGameText("Deploy on table. While Nal Hutta on table and your alien at Audience Chamber, [Reflections III] Leia's game text is canceled and, once during opponent's turn, may activate 1 Force. Once per turn, may [download] Hutt Influence, Bib, or a barge. [Immune to Alter.]");
        setTextState(new TextState("221_27", "Printed",
                "PC card image, 18 June 2023",
                LocalDate.of(2023, 6, 18), LocalDate.of(2023, 6, 28)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new CancelsGameTextModifier(self, Filters.and(Icon.REFLECTIONS_III, Filters.Leia), new AndCondition(new OnTableCondition(self, Filters.Nal_Hutta_system), new AtCondition(self, Filters.and(Filters.your(self), Filters.alien), Filters.Audience_Chamber))));

        return modifiers;
    }
}
