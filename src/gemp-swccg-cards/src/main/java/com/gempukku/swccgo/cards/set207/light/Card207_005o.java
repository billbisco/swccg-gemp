package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.SuspendsCardModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 7: General Leia Organa
 * Text state: o (as first published; lore "Leader.") (docs/legacy-versions.md "Text states")
 */
public class Card207_005o extends Card207_005 {
    public Card207_005o() {
        super();
        setLore("Leader.");
        setGameText("While at a war room or battleground, game text of Admiral's Orders is suspended and whenever you initiate a battle with a Resistance character, retrieve 1 Force (2 if initiating against a First Order character). Immune to attrition < 4.");
        // The printed lore has no "Female"
        removeKeyword(Keyword.FEMALE);
        setTextState(new TextState("207_5", "Printed",
                "PC card image by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2018, 7, 8), LocalDate.of(2022, 8, 6)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new SuspendsCardModifier(self, Filters.Admirals_Order, new AtCondition(self, Filters.or(Filters.war_room, Filters.battleground))));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 4));
        return modifiers;
    }
}
