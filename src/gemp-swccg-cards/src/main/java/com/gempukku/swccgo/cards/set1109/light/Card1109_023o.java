package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.conditions.PilotedCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.modifiers.DeployCostToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployToTargetWithoutPresenceOrForceIconsModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.NoBattleDamageModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Tydirium (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Scout pilots deploy -2 aboard, and you take no battle damage at a system where it is your only starship.
 */
public class Card1109_023o extends Card1109_023 {
    public Card1109_023o() {
        super();
        setGameText("May deploy (and your characters may deploy aboard) to any system. May add 2 pilots and 6 passengers. Your scout pilots deploy -2 aboard. While piloted at a system where you have no other starships, you take no battle damage there.");
        setTextState(new TextState("1109_23", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiersEvenIfUnpiloted(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        // "your characters may deploy aboard" at any system
        modifiers.add(new MayDeployToTargetWithoutPresenceOrForceIconsModifier(self, Filters.and(Filters.your(self), Filters.character), self));
        modifiers.add(new DeployCostToTargetModifier(self, Filters.and(Filters.your(self), Filters.scout, Filters.pilot), -2, Filters.sameCardId(self)));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new NoBattleDamageModifier(self, Filters.and(Filters.sameSystem(self), Filters.not(Filters.sameLocationAs(self, Filters.and(Filters.your(self), Filters.starship, Filters.other(self))))), new PilotedCondition(self), playerId));
        return modifiers;
    }
}
