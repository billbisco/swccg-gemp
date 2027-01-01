package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: M'iiyoom Onith
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[M'iiyoom Onith]] and its image (Premiere-D-miiyoomonith-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed there is no once per control phase limit (docs/legacy-versions.md: the limit came with the Glossary 2.0 errata).
 * Otherwise this state plays as the bare card (Card1_187).
 */
public class Card1_187o extends Card1_187 {
    public Card1_187o() {
        super();
        setGameText("During your control phase may cause opponent to reveal entire hand by using X Force, where X = number of cards in opponent's hand. All unique (•) male Rebels or unique (•) male aliens there are lost.");
        setTextState(new TextState("1_187", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected boolean isControlPhaseUseAvailable(SwccgGame game, PhysicalCard self, String playerId, int gameTextSourceCardId) {
        return GameConditions.isDuringYourPhase(game, playerId, Phase.CONTROL);
    }

    @Override
    protected void appendControlPhaseUsageLimit(TopLevelGameTextAction action) {
        // Printed text: no "once during each of your control phases" limit.
    }
}
