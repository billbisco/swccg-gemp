package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.cards.conditions.CommuningCondition;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 16
 * Type: Character
 * Subtype: Jedi Master
 * Title: Master Yoda
 * Text state: o, as first published (3 September 2021) (docs/legacy-versions.md "Text states")
 * <p>
 * While 'communing' allows [Permanent Weapon] cards, does not limit your immunity to attrition, and [Dagobah] Luke is deploy -1 and power and
 * defense value +1.
 */
public class Card216_038o extends Card216_038 {
    public Card216_038o() {
        super();
        setGameText("While 'communing': You may not deploy Jedi Knights or [Maintenance] cards; [Dagobah] Luke is deploy -1 and power and defense value +1; once per turn, may [download] a battleground with two [Dark Side]; once per game, may retrieve 1 Force.");
        setTextState(new TextState("216_38", "Printed",
                "PC card image, 3 September 2021 (Virtual Set 16)",
                LocalDate.of(2021, 9, 3), LocalDate.of(2022, 12, 12)));
    }

    @Override
    public List<Modifier> getWhileStackedModifiers(SwccgGame game, PhysicalCard self) {
        Filter dagobahLuke = Filters.and(Icon.DAGOBAH, Filters.Luke);

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new MayNotDeployModifier(self, Filters.or(Icon.MAINTENANCE, Filters.Jedi_Knight), new CommuningCondition(self), self.getOwner()));
        modifiers.add(new DeployCostModifier(self, dagobahLuke, new CommuningCondition(self), -1));
        modifiers.add(new PowerModifier(self, dagobahLuke, new CommuningCondition(self), 1));
        modifiers.add(new DefenseValueModifier(self, dagobahLuke, new CommuningCondition(self), 1));
        return modifiers;
    }
}
