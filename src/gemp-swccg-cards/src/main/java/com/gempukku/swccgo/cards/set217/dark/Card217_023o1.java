package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.IconModifier;
import com.gempukku.swccgo.logic.modifiers.MayBeTargetedByModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 17
 * Type: Effect
 * Title: Tragedy Of Plagueis
 * Text state: o1, PC-E1 (image of 21 April 2022) (docs/legacy-versions.md "Text states")
 * <p>
 * With Revenge Of The Sith on table, opponent's Objective gains [Theed Palace] (so Lord Sidious' "If alone (or a [Theed Palace] objective on table)"
 * works only against an Objective); the current text lets him use his game text as if alone.
 */
public class Card217_023o1 extends Card217_023 {
    public Card217_023o1() {
        super();
        setGameText("Deploy on table. If Revenge Of The Sith on table, your Sidious may be targeted by Force Lightning and opponent's Objective gains [Theed Palace]. Once per game, if Sidious with a Dark Jedi, may retrieve a character into hand. [Immune to Alter.]");
        setTextState(new TextState("217_23", "PC-E1",
                "PC card image marked \"E1\", 21 April 2022",
                LocalDate.of(2022, 4, 21), null));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new MayBeTargetedByModifier(self, Filters.and(Filters.your(self), Filters.Sidious), new OnTableCondition(self, Filters.Revenge_Of_The_Sith), Title.Force_Lightning));
        modifiers.add(new IconModifier(self, Filters.and(Filters.opponents(self), Filters.Objective), new OnTableCondition(self, Filters.Revenge_Of_The_Sith), Icon.THEED_PALACE));
        return modifiers;
    }
}
