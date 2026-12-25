package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.cards.conditions.CommuningCondition;
import com.gempukku.swccgo.cards.evaluators.StackedEvaluator;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DestinyModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalPowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 16
 * Type: Character
 * Subtype: Jedi Master
 * Title: Master Qui-Gon Jinn, An Old Friend
 * Text state: o, as first published (3 September 2021) (docs/legacy-versions.md "Text states")
 * <p>
 * While 'communing' stops only Rebels (not other Jedi), and only Jedi Council members are destiny +1.
 */
public class Card216_037o extends Card216_037 {
    public Card216_037o() {
        super();
        setGameText("While 'communing': You may not deploy Rebels; Jedi Council members are destiny +1; your total power in battles is +1 for each Jedi 'communing'; once per turn, may place a card from hand on Used Pile to draw top card of Force Pile.");
        setTextState(new TextState("216_37", "Printed",
                "PC card image, 3 September 2021 (Virtual Set 16)",
                LocalDate.of(2021, 9, 3), LocalDate.of(2022, 12, 12)));
    }

    @Override
    public List<Modifier> getWhileStackedModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new MayNotDeployModifier(self, Filters.Rebel, new CommuningCondition(self), self.getOwner()));
        modifiers.add(new TotalPowerModifier(self, Filters.battleLocation, new CommuningCondition(self), new StackedEvaluator(self, Filters.Communing, Filters.Jedi), self.getOwner()));
        modifiers.add(new DestinyModifier(self, Filters.Jedi_Council_member, new CommuningCondition(self), 1));
        return modifiers;
    }
}
