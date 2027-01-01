package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Premiere
 * Title: Combined Attack
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Combined Attack]] and its image (Premiere-L-combinedattack-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, the battle must be at a system (sectors came later); the errata allows any battle.
 * Otherwise this state plays as the bare card (Card1_075).
 */
public class Card1_075o extends Card1_075 {
    public Card1_075o() {
        super();
        setGameText("During a battle at any system, target one starship by combining the destiny draws of two or more of your starship weapons at same system.");
        setTextState(new TextState("1_75", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self) {
        if (!GameConditions.isDuringBattleAt(game, Filters.system)) {
            return null;
        }
        return super.getGameTextTopLevelActions(playerId, game, self);
    }
}
