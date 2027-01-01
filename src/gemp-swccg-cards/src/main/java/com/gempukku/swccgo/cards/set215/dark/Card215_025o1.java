package com.gempukku.swccgo.cards.set215.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Set 15
 * Type: Epic Event
 * Title: Emperor's Orders
 * Text state: o1, PC-E2 (9 March 2026; its image prints "E1") (docs/legacy-versions.md "Text states")
 * <p>
 * Another Epic Event does not keep this one from deploying (the errata of 9 October 2026 added "an Epic Event or").
 */
public class Card215_025o1 extends Card215_025 {
    public Card215_025o1() {
        super();
        setGameText("If you did not deploy an Objective, deploy on table. We're Not Going To Attack?: Once per turn, may [download] a battleground system. You may not deploy non-Imperial starships. Unless you occupy a battleground site, Dreaded Imperial Starfleet is suspended. The Alliance Will Die...: Flagship Operations does not require any Executor sites on table to deploy, and does not target squadrons. ...As Will Your Friends: At battleground systems where you have a piloted capital starship/TIE pair, Force drains = 2. During battle at a site related to a system you occupy, may add one destiny to total power and/or re-circulate.");
        setTextState(new TextState("215_25", "PC-E2",
                "Players Committee card data and \"Errata Sheet March 2026\", 9 March 2026; the card image, marked \"E1\", is of 7 March 2026",
                LocalDate.of(2026, 3, 9), LocalDate.of(2026, 10, 9)));
    }

    @Override
    protected boolean checkGameTextDeployRequirements(String playerId, SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return GameConditions.didNotDeployAnObjective(game, playerId);
    }
}
