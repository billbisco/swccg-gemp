package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeploysFreeToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 4
 * Text state: 204_40o1 (docs/legacy-versions.md "Text states")
 * <p>
 * First Order Stormtrooper with the errata of 16 November 2016: deploys free (not -1) to same site as a First Order leader.
 */
public class Card204_040o1 extends Card204_040 {
    public Card204_040o1() {
        setGameText("Deploys free to same site as a First Order leader. Opponent's characters here are cumulatively defense value -1 (limit -3).");
        setTextState(new TextState("204_40", "PC-E1",
                "Players Committee errata, 16 November 2016; PC card image uploaded by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2016, 11, 16), LocalDate.of(2019, 12, 9)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new DeploysFreeToLocationModifier(self, Filters.sameSiteAs(self, Filters.First_Order_leader)));
        return modifiers;
    }
}
