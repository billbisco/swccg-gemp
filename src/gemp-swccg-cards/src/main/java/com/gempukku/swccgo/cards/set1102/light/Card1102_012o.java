package com.gempukku.swccgo.cards.set1102.light;

import com.gempukku.swccgo.cards.ForfeitedAtEndOfBattle;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.modifiers.ImmuneToDeployCostModifiersToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: K'lor'slug (V)
 * Text state: o (Original Virtual Set 2 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Only characters present are kept and are forfeited (for 0) at end of battle; characters with any weapon are not immune to Bad Feeling Have I.
 */
public class Card1102_012o extends Card1102_012 {
    public Card1102_012o() {
        super();
        setGameText("Deploy on table. Your characters present about to be lost during battle (before the damage segment) remain in play and must be forfeited for 0 at end of battle. Non-Jedi characters without weapons are immune to Bad Feeling Have I. [Immune to Alter]");
        setTextState(new TextState("1102_12", "Printed",
                "Original Virtual Set 2 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, final int gameTextSourceCardId) {
        return ForfeitedAtEndOfBattle.actions(game, effectResult, self, gameTextSourceCardId);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        Filter immune = Filters.and(Filters.character, Filters.not(Filters.Jedi), Filters.not(Filters.character_with_permanent_character_weapon), Filters.not(Filters.armedWith(Filters.weapon)));
        modifiers.add(new ImmuneToTitleModifier(self, immune, Title.Bad_Feeling_Have_I));
        modifiers.add(new ImmuneToDeployCostModifiersToLocationModifier(self, immune, Filters.Bad_Feeling_Have_I, Filters.any));
        return modifiers;
    }
}
