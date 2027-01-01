package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.forceUsed;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/**
 * Lieutenant Dopheld Mitaka (Virtual Set 8): 208_33o (first printing, 30 November 2017) and 208_33o1 (errata of July 2022, to 8
 * December 2025).
 */
public class Card_208_033_TextStates_Tests {
    @Test
    public void LieutenantDopheldMitakaOlderTexts() {
        var o = assertTextState("208_33o", "[Pilot] 2. When drawn for destiny, use 1 Force or this card is lost. During your deploy phase, may use 3 Force to relocate Kylo from here to same site as a Resistance character.",
                "Printed", "2017-11-30", "2022-07-01");
        var o1 = assertTextState("208_33o1", "When drawn for destiny, use 1 Force or this card is lost. [Pilot] 2. During your deploy phase, may use 3 Force to relocate Kylo from here to same site as a Resistance Agent.",
                "PC-E1", "2022-07-01", "2025-12-08");
        for (var card : List.of(o, o1)) {
            assertEquals(6, card.getDestiny(), 0.001);
            assertEquals(0, card.getDeployCost(), 0.001);
            assertEquals(2, card.getPower(), 0.001);
            assertEquals(2, card.getAbility(), 0.001);
            assertEquals(3, card.getForfeit(), 0.001);
        }
    }

    @Test
    public void LieutenantDopheldMitakaOlderTextsRelocateKyloForThreeForce() {
        //test1: to a Resistance Agent (Lando) in both texts; test2: to Poe (a Resistance character, not an Agent) only in the first; test3: 3 Force
        for (String id : new String[]{"208_33o", "208_33o1"}) {
            for (String resistance : new String[]{"216_35", "204_8"}) {
                var scn = start(Map.of("target", resistance, "dunes", "1_130"), Map.of("mitaka", id, "kylo", "204_43"));
                var mitaka = scn.GetDSCard("mitaka");
                scn.MoveLocationToTable(scn.GetLSCard("dunes"));
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mitaka, scn.GetDSCard("kylo"));
                scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("target"));
                scn.SkipToPhase(Phase.CONTROL);
                scn.DSActivateForceCheat(3);
                scn.SkipToPhase(Phase.DEPLOY);
                boolean may = id.equals("208_33o") || resistance.equals("216_35");
                assertEquals(id + " " + resistance, may, scn.DSCardActionAvailable(mitaka, "Relocate Kylo")); //test1, test2
                if (may) {
                    assertEquals(3, forceUsed(scn, scn.DS, () -> {
                        scn.DSUseCardAction(mitaka, "Relocate Kylo");
                        scn.DSChooseCard(scn.GetDSCard("kylo"));
                        scn.DSChooseCard(scn.GetLSCard("dunes"));
                        scn.PassAllResponses();
                    })); //test3
                    assertAtLocation(scn.GetLSCard("dunes"), scn.GetDSCard("kylo"));
                }
            }
        }
    }

    @Test
    public void LieutenantDopheldMitakaOlderTextsAreLostWhenDrawnForDestinyWithoutForce() {
        for (String id : new String[]{"208_33o", "208_33o1", "208_33"}) {
            var scn = start(Map.of("luke", "1_19"), Map.of("mitaka", id, "vader", "1_168"));
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DrainDSForcePileTo(1); // used to initiate the battle
            scn.SkipToPhase(Phase.BATTLE);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("mitaka"));
            scn.DSInitiateBattle(site);
            stepUntil(scn, () -> isInZone(scn.GetDSCard("mitaka"), Zone.USED_PILE) || isInZone(scn.GetDSCard("mitaka"), Zone.LOST_PILE));
            assertEquals(id, id.equals("208_33"), isInZone(scn.GetDSCard("mitaka"), Zone.USED_PILE));
        }
    }
}
