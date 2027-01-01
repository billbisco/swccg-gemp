package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployStackedCardEffect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Premiere
 * Title: Blaster Rack
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Blaster Rack]] and its image (Premiere-D-blasterrack-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, the weapon is re-deployed from the Blaster Rack (a normal deployment, with the weapon's own deploy rules and "just deployed" responses); the errata transfers it.
 * Otherwise this state plays as the bare card (Card1_211).
 */
public class Card1_211o extends Card1_211 {
    public Card1_211o() {
        super();
        setGameText("Deploy on your side of table. At any time, you may move one of your character weapons from any site to the Blaster Rack. During your deploy phase, weapon may be re-deployed for an expenditure of Force equal to the weapon's deploy cost.");
        setTextState(new TextState("1_211", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected boolean redeploysWeapons() {
        return true;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>(super.getGameTextTopLevelActions(playerId, game, self, gameTextSourceCardId));

        // Check condition(s)
        if (GameConditions.isDuringYourPhase(game, self, Phase.DEPLOY)
                && GameConditions.hasStackedCards(game, self, Filters.and(Filters.weapon, Filters.deployable(self, null, false, 0)))) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId);
            action.setText("Re-deploy stacked weapon");
            // Perform result(s)
            action.appendEffect(
                    new DeployStackedCardEffect(action, self, Filters.weapon, false));
            actions.add(action);
        }
        return actions;
    }
}
