package com.gempukku.swccgo.cards.set202.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Like My Father Before Me: original text (2018). */
public class Card_202_005_TextStates_Tests {
    @Test
    public void LikeMyFatherBeforeMeOriginalText() {
        info("202_5o", "Printed", LocalDate.of(2018, 7, 8),
                "Deploy on table. [Death Star II] Luke is deploy = 6, may not be Disarmed, and, when in battle, adds 1 to each of your battle destiny draws. Once per turn, may [download] Luke's Lightsaber. During your turn, if Luke is at a battleground, may place a card from hand on Force Pile. [Immune to Alter.]");
    }

    @Test
    public void LikeMyFatherBeforeMeDeploysWithoutAnEndorSite() {
        for (String id : new String[]{"202_5o", "202_5"}) {
            var scn = scenario("L:father=" + id, "D:x=1_194");
            scn.StartGame();
            scn.MoveCardsToLSHand(scn.GetLSCard("father"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(id, id.endsWith("o"), scn.LSDeployAvailable(scn.GetLSCard("father")));
        }
    }

    @Test
    public void LikeMyFatherBeforeMePlacesOneCardOnForcePileEachTurn() {
        for (String id : new String[]{"202_5o", "202_5"}) {
            var scn = scenario("L:father=" + id, "L:luke=1_19", "L:a=1_28", "L:b=1_28", "D:x=1_194");
            var father = scn.GetLSCard("father");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(father);
            scn.MoveCardsToLSHand(scn.GetLSCard("a"), scn.GetLSCard("b"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSUseCardAction(father, "Place card from hand on Force Pile");
            scn.PassAllResponses();
            scn.LSChooseCard(scn.GetLSCard("a"));
            settle(scn);
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(id, scn.LSCardActionAvailable(father, "Place card from hand on Force Pile"));
        }
    }

    @Test
    public void LikeMyFatherBeforeMeDownloadsLukesLightsaberWithNoLukeAtABattleground() {
        for (String id : new String[]{"202_5o", "202_5"}) {
            var scn = scenario("L:father=" + id, "L:luke=9_24", "L:saber=9_90", "L:hut=8_70", "D:x=1_194");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("father"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(id, id.endsWith("o"), scn.LSCardActionAvailable(scn.GetLSCard("father"), "Deploy Luke's Lightsaber"));
        }
    }

    @Test
    public void LikeMyFatherBeforeMeAddsToBattleDestinyOnlyForDeathStarIILukeInBattle() {
        for (String luke : new String[]{"9_24", "1_19"}) {
            var scn = scenario("L:father=202_5o", "L:luke=" + luke, "D:vader=1_168");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("father"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            scn.PrepareLSDestiny(3);
            scn.SkipToEndOfPowerSegment(true);
            assertEquals(luke, luke.equals("9_24") ? 4 : 3, scn.GetLSTotalDestiny());
        }
    }
}
