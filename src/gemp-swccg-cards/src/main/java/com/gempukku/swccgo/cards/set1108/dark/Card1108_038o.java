package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ScumAndVillainyMayDeployAttachedModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Jabba's Sail Barge (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * No driver; your aliens deploy -1 aboard; immune to attrition while Passenger Deck is on table.
 */
public class Card1108_038o extends Card1108_038 {
    public Card1108_038o() {
        super();
        setGameText("Deploys only on Tatooine. Once per turn, you may [download] Passenger Deck, Jabba, or Pote aboard. May add 8 passengers. Your aliens deploy -1 aboard. Scum And Villainy may deploy here. Immune to attrition while Passenger Deck on table.");
        setDriverCapacity(0);
        setTextState(new TextState("1108_38", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiersEvenIfUnpiloted(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ScumAndVillainyMayDeployAttachedModifier(self, self));
        // no driver may be added, so the barge is always "unpiloted"
        modifiers.add(new ImmuneToAttritionModifier(self, new OnTableCondition(self, Filters.Passenger_Deck)));
        modifiers.add(new DeployCostToTargetModifier(self, Filters.and(Filters.your(self), Filters.alien), -1, Filters.sameCardId(self)));
        return modifiers;
    }
}
