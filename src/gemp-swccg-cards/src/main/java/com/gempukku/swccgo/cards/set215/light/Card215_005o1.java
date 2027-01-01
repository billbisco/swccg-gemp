package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;

import java.time.LocalDate;
import java.util.List;

/**
 * Set 15: Cell 2187 (V)
 * Text state: o1 (PC-E2) (docs/legacy-versions.md "Text states")
 * Superseded by the Players Committee errata sheet (30 December 2024).
 */
public class Card215_005o1 extends Card215_005 {
    public Card215_005o1() {
        super();
        setGameText("If [Set 20] Leia imprisoned, deploy on table. [Set 8] Luke is a spy and stormtrooper. Chewie, Leia, and stormtroopers are immune to Nevar Yalnal, Physical Choke, and Put All Sections On Alert. Once per turn, may [download] a Death Star site. Immune to This Is Some Rescue! [Immune to Alter.]");
        setTextState(new TextState("215_5", "PC-E2",
                "Players Committee errata sheet, 12 December 2022; the card image is of 11 December 2022 (marked E1)",
                LocalDate.of(2022, 12, 12), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected boolean checkGameTextDeployRequirements(String playerId, SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.canSpot(game, self, SpotOverride.INCLUDE_CAPTIVE, Filters.and(Icon.VIRTUAL_SET_20, Filters.Leia, Filters.imprisoned));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return Card215_005o.downloadDeathStarSite(playerId, game, self, gameTextSourceCardId);
    }
}
