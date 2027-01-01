package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Set 9
 * Type: Effect
 * Title: A Brave Resistance
 * Text state: o3 (PC-E5, 30 September 2023; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E5: plays as the current card (PC, 9 March 2026) except that it needs Jakku, not your [Episode VII]
 * objective, on table at start of game.
 */
public class Card209_016o3 extends Card209_016 {
    public Card209_016o3() {
        super();
        setGameText("If Jakku on table, deploy on table (only at start of game). Twice per game, may [upload] a Resistance leader. Resistance characters with printed forfeit < 6 are forfeit +1. Where you have a Resistance Agent, your total power is +3. Strike Planning is canceled. [Immune to Alter.]");
        setTextState(new TextState("209_16", "PC-E5",
                "PC errata sheet, 30 September 2023; PC card image, 2 October 2023",
                LocalDate.of(2023, 9, 30), LocalDate.of(2026, 3, 9)));
    }

    @Override
    protected boolean checkGameTextDeployRequirements(String playerId, SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return GameConditions.canSpotLocation(game, Filters.Jakku_system) && GameConditions.isDuringStartOfGame(game);
    }
}
