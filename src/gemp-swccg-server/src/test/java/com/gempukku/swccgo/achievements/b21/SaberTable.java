package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Characters taking up a lost lightsaber.
 * <ul>
 *   <li>Light: Qui-Gon Jinn, Jedi Master (13_39): "Once per game, may lose 2 Force to deploy a lightsaber on Qui-Gon from
 *   Lost Pile." Qui-Gon's Lightsaber (13_40, "Deploy on Qui-Gon ...") waits in Light's Lost Pile (or, in the near
 *   miss, in hand). Qui-Gon stands at Light's Cloud City: Chasm Walkway.</li>
 *   <li>Dark: Aurra Sing (11_51, power 4): "Once per turn, may steal a lightsaber from an opponent's character just
 *   lost where present." Aurra and Darth Vader (1_168, power 6) battle Light's Luke Skywalker (1_19, power 3, forfeit
 *   7) carrying Luke's Lightsaber (9_90) at Dark's Tatooine: Marketplace. Nobody draws battle destiny: Light owes 7
 *   and forfeits Luke.</li>
 * </ul>
 */
final class SaberTable {
    private SaberTable() {
    }

    static VirtualTableScenario table() {
        return B21Table.open(
                new HashMap<>() {{
                    put("quigon", "13_39");
                    put("quigonSaber", "13_40");
                    put("luke", "1_19");
                    put("lukeSaber", "9_90");
                }},
                new HashMap<>() {{
                    put("aurra", "11_51");
                    put("vader", "1_168");
                }});
    }

    /** Light's deploy phase: Qui-Gon loses 2 Force (from the Reserve Deck) and deploys his lightsaber from the Lost Pile. */
    static void quiGonTakesUpTheLostSaber(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("quigon"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("quigonSaber"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSUseCardAction(scn.GetLSCard("quigon"), "Deploy lightsaber from Lost Pile");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose card to deploy from Lost Pile");
        assertEquals(reserve - 2, scn.GetLSReserveDeckCount());
        scn.LSChooseCard(scn.GetLSCard("quigonSaber"));
        scn.PassAllResponses();
    }

    /** Light's deploy phase: Qui-Gon's Lightsaber deploys on Qui-Gon from hand. */
    static void quiGonsSaberDeploysFromHand(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("quigon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("quigonSaber"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(scn.GetLSCard("quigonSaber"));
        scn.LSChooseCard(scn.GetLSCard("quigon"));
        scn.PassAllResponses();
    }

    /**
     * Dark's battle at the Marketplace: 10 against 3, Light forfeits Luke (forfeit 7 covers the 7 battle damage).
     * Stops where Dark may respond to Luke being lost.
     */
    static void lukeIsLostWhereAurraIsPresent(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("aurra"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("lukeSaber"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(7, scn.GetUnpaidLSBattleDamage());
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("luke"));
        scn.PassAllResponsesUntil("Choose card to put on Lost Pile");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.DSExpectDecision("Optional responses");
    }

    /** After {@link #lukeIsLostWhereAurraIsPresent}: Aurra steals Luke's Lightsaber from the Lost Pile. */
    static void aurraStealsTheSaber(VirtualTableScenario scn) {
        scn.DSUseCardAction(scn.GetDSCard("aurra"), "Steal");
        scn.PassAllResponsesUntil("Choose card to steal");
        scn.DSChooseCard(scn.GetLSCard("lukeSaber"));
        scn.PassAllResponsesUntil("Choose Battle action");
    }
}
