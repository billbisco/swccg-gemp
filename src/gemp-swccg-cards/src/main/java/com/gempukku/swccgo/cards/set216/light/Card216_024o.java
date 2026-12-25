package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayNotSearchCardPileModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 16
 * Type: Epic Event
 * Title: Communing
 * Text state: o, as first published (3 September 2021) (docs/legacy-versions.md "Text states")
 * <p>
 * Does not stop you from searching your Used Pile.
 */
public class Card216_024o extends Card216_024 {
    public Card216_024o() {
        super();
        setGameText("Deploy on table (only at start of game). You may not deploy Jedi with 'communing' in game text. One With The Force: If a Jedi is about to be lost (or placed out of play) from table, may stack that card here. The Living Force: Jedi stacked here are 'communing' and are considered out of play. Your total Force generation is +1 for each Jedi 'communing.' The Cosmic Force: Once per turn, may peek at the top X cards of your Force Pile or Lost Pile, where X = the number of Jedi 'communing'; may move one of those cards to the bottom of that pile.");
        setTextState(new TextState("216_24", "Printed",
                "PC card image, 3 September 2021 (Virtual Set 16)",
                LocalDate.of(2021, 9, 3), LocalDate.of(2023, 12, 22)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.removeIf(modifier -> modifier instanceof MayNotSearchCardPileModifier);
        return modifiers;
    }
}
