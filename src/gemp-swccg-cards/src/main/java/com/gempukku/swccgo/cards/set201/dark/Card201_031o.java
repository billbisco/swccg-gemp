package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 1
 * Text state: 201_31o (docs/legacy-versions.md "Text states")
 * <p>
 * Jabba's Haven as first published: deploys if any Jabba's Palace site is on table (not only a [Jabba's Palace] site you
 * deployed), and does not stop you from deploying systems.
 */
public class Card201_031o extends Card201_031 {
    public Card201_031o() {
        setGameText("If a Jabba's Palace site on table, deploy on table. The Camp is canceled. May [download] Nal Hutta. Once per battle, may lose 1 Force; your battle destiny modifiers affect your total battle destiny instead. Once per game, may retrieve a non-[Maintenance] alien or [Independent] starship into hand. [Immune to Alter.]");
        setTextState(new TextState("201_31", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 1 released 27 March 2015",
                LocalDate.of(2015, 3, 27), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected boolean checkGameTextDeployRequirements(String playerId, SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return GameConditions.canSpotLocation(game, Filters.Jabbas_Palace_site);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        return new LinkedList<>();
    }
}
