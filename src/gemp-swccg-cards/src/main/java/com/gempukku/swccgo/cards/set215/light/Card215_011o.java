package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.DestinyModifier;
import com.gempukku.swccgo.logic.modifiers.MayBeRevealedAsResistanceAgentModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 15
 * Type: Character
 * Subtype: Rebel
 * Title: Han Solo, Optimistic General
 * Text state: o, as first published (22 June 2021) (docs/legacy-versions.md "Text states")
 * <p>
 * May be the Resistance Agent for I Want That Map; [Endor] scouts of both players are destiny +1; no reveal when deployed and no battle destiny
 * if unable to otherwise.
 */
public class Card215_011o extends Card215_011 {
    public Card215_011o() {
        super();
        setGameText("May be targeted instead of a Resistance character by I Want That Map. [Pilot] 3. [Endor] scouts are destiny +1. Cancels Kylo's game text here. During battle with Chewie or [Endor] Leia, may add one destiny to total power.");
        setTextState(new TextState("215_11", "Printed",
                "PC card image, 22 June 2021 (Virtual Set 15)",
                LocalDate.of(2021, 6, 22), LocalDate.of(2021, 11, 27)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new MayBeRevealedAsResistanceAgentModifier(self, self));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 3));
        modifiers.add(new CancelsGameTextModifier(self, Filters.and(Filters.Kylo, Filters.here(self))));
        modifiers.add(new DestinyModifier(self, Filters.and(Icon.ENDOR, Filters.scout), 1));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // This text has no "When deployed, may reveal the top two cards of your Reserve Deck"
        return null;
    }
}
