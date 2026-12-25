package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.cards.conditions.HereCondition;
import com.gempukku.swccgo.cards.conditions.InBattleWithCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.UnlessCondition;
import com.gempukku.swccgo.logic.modifiers.EachBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.EachWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 8
 * Text state: 208_34o (docs/legacy-versions.md "Text states")
 * <p>
 * Lord Maul With Lightsaber as first published: your battle and weapon destiny draws are +1 only during battle with a Jedi
 * (unless Obi-Wan here); his lightsaber does not add to Force drains.
 */
public class Card208_034o extends Card208_034 {
    public Card208_034o() {
        setGameText("During battle with a Jedi (unless Obi-Wan here), your battle and weapon destiny draws are +1. Permanent weapon is •Maul's Lightsaber (may target a character for free; draw two destiny; target hit, and its forfeit = 0, if total destiny > defense value).");
        setTextState(new TextState("208_34", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 8 released 30 November 2017",
                LocalDate.of(2017, 11, 30), LocalDate.of(2020, 5, 12)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Condition withJedi = new AndCondition(new InBattleWithCondition(self, Filters.Jedi), new UnlessCondition(new HereCondition(self, Filters.ObiWan)));

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new EachBattleDestinyModifier(self, Filters.here(self), withJedi, 1, self.getOwner()));
        modifiers.add(new EachWeaponDestinyModifier(self, Filters.your(self), withJedi, 1));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
