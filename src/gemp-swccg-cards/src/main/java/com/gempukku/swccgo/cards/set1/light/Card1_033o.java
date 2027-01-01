package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Wioslea
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Wioslea]] and its image (Premiere-L-wioslea-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, she may target any vehicle (combat and creature vehicles too; a vehicle with characters aboard still may not be taken, by rule), and there is no once per control phase limit (docs/legacy-versions.md: the limit came with the Glossary 2.0 errata).
 * Otherwise this state plays as the bare card (Card1_033).
 */
public class Card1_033o extends Card1_033 {
    public Card1_033o() {
        super();
        setGameText("Where present, during your control phase, may use 1 Force to target an opponent's vehicle or droid for 'purchase.' Draw destiny. If destiny > target's destiny number, 'pay' (use) Force equal to target's deploy number and take target.");
        setTextState(new TextState("1_33", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getPurchasableFilter() {
        return Filters.or(Filters.vehicle, Filters.droid);
    }

    @Override
    protected String getPurchasableText() {
        return "vehicle or droid";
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
