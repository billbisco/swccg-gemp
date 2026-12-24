package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Tractor Beam
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Tractor Beam]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it may be used at the end of any battle ("at the end of a battle"), not only one at same system or sector.
 */
public class Card2_115o extends Card2_115 {
    public Card2_115o() {
        super();
        setGameText("Use 2 Force to deploy on a Star Destroyer. At the end of a battle, may target a starship present (except Mon Calamari Star Cruiser) using 2 Force. Draw destiny. Starship captured if destiny > armor or maneuver.");
        setTextState(new TextState("2_115", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected boolean isEndOfUsableBattle(SwccgGame game, EffectResult effectResult, PhysicalCard self) {
        return TriggerConditions.battleEnding(game, effectResult);
    }
}
