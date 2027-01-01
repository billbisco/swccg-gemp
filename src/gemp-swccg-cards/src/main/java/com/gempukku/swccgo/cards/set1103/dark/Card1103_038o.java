package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Ket Maliss (V)
 * Text state: o (Original Virtual Set 3 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Any Emperor of destiny > 5 on table takes the bonus from the Black Sun agents, not only Emperor Palpatine.
 */
public class Card1103_038o extends Card1103_038 {
    public Card1103_038o() {
        super();
        setGameText("Deploy on table. Once per turn, may [upload] Greedo, Hem Dazon, Dannik Jerriko, Beedo, or Reegesk. During your deploy phase you may [download] one docking bay. While Emperor of destiny > 5 not on table, Black Sun agents are forfeit +2 and defense value +1. [Immune to Alter]");
        setTextState(new TextState("1103_38", "Printed",
                "Original Virtual Set 3 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        Condition noSuchEmperor = new NotCondition(new OnTableCondition(self, Filters.and(Filters.Emperor, Filters.not(Filters.destinyLessThanOrEqualTo(5)))));
        modifiers.add(new DefenseValueModifier(self, Filters.Black_Sun_agent, noSuchEmperor, 1));
        modifiers.add(new ForfeitModifier(self, Filters.Black_Sun_agent, noSuchEmperor, 2));
        return modifiers;
    }
}
