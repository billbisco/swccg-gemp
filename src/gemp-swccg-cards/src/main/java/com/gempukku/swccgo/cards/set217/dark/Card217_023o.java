package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.MayBeTargetedByModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 17
 * Type: Effect
 * Title: Tragedy Of Plagueis
 * Text state: o, as first published (21 December 2021) (docs/legacy-versions.md "Text states")
 * <p>
 * While Sidious is alone, Jedi with him are power and defense value -1; no help for Lord Sidious' own text.
 */
public class Card217_023o extends Card217_023 {
    public Card217_023o() {
        super();
        setGameText("Deploy on table. While Sidious alone, Jedi with him are power and defense value -1. If Revenge Of The Sith on table, your Sidious may be targeted by Force Lightning. Once per game, if Sidious with a Dark Jedi, may retrieve a character into hand. [Immune to Alter.]");
        setTextState(new TextState("217_23", "Printed",
                "PC card image, 21 December 2021 (Virtual Set 17)",
                LocalDate.of(2021, 12, 21), LocalDate.of(2022, 4, 21)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        Filter jediWithSidiousAlone = Filters.and(Filters.Jedi, Filters.with(self, Filters.and(Filters.Sidious, Filters.alone)));

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new MayBeTargetedByModifier(self, Filters.and(Filters.your(self), Filters.Sidious), new OnTableCondition(self, Filters.Revenge_Of_The_Sith), Title.Force_Lightning));
        modifiers.add(new PowerModifier(self, jediWithSidiousAlone, -1));
        modifiers.add(new DefenseValueModifier(self, jediWithSidiousAlone, -1));
        return modifiers;
    }
}
