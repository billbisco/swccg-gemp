package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_309_Tests {
    /**
     * Sandcrawler adds 1 to forfeit of each Jawa at the same exterior site.
     * That bonus does not say Cumulatively, so extra copies still add only 1.
     */
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("lsJawa", "1_12");
                    put("dsBay", "1_124");
                    put("yavinBay", "1_136");
                }},
                new HashMap<>() {{
                    put("crawler1", "1_309");
                    put("crawler2", "1_309");
                    put("crawler3", "1_309");
                    put("jawa", "1_182");
                    put("driver1", "1_169");
                    put("driver2", "1_169");
                    put("driver3", "1_169");
                    put("jawa2", "1_182");
                    put("db94", "1_291");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SandcrawlerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("crawler1").getBlueprint();
        
        assertEquals("Sandcrawler", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
            add(Keyword.SANDCRAWLER);
        }});
    }

    /**
     * One Sandcrawler makes a Jawa forfeit 2 (printed 1 plus 1).
     * Three Sandcrawlers at the same exterior site still make that Jawa forfeit 2, not 4.
     */
    @Test
    public void SandcrawlerJawaForfeitBonusDoesNotStackFromMultipleCopies() {
        var scn = GetScenario();

        var crawler1 = scn.GetDSCard("crawler1");
        var crawler2 = scn.GetDSCard("crawler2");
        var crawler3 = scn.GetDSCard("crawler3");
        var jawa = scn.GetDSCard("jawa");
        var driver1 = scn.GetDSCard("driver1");
        var driver2 = scn.GetDSCard("driver2");
        var driver3 = scn.GetDSCard("driver3");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, crawler1, crawler2, crawler3, jawa);
        scn.BoardAsPilot(crawler1, driver1);
        scn.BoardAsPilot(crawler2, driver2);
        scn.BoardAsPilot(crawler3, driver3);

        scn.SkipToPhase(Phase.CONTROL);

        // Jawa printed forfeit 1, plus 1 from Sandcrawler, not plus 3 from three copies
        assertEquals(2, scn.GetForfeit(jawa));
    }

    @Test
    public void SandcrawlerDeploysOnlyToATatooineSite() {
        var scn = GetScenario();

        var crawler1 = scn.GetDSCard("crawler1");
        var tatooine = scn.GetDSStartingLocation();
        var cloudCity = scn.GetLSStartingLocation();
        var db94 = scn.GetDSCard("db94");
        var driver1 = scn.GetDSCard("driver1");

        scn.StartGame();
        scn.MoveCardsToDSHand(crawler1);
        scn.MoveLocationToTable(db94);
        scn.MoveCardsToLocation(cloudCity, driver1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.DSDeployCard(crawler1);
        assertTrue(scn.DSHasCardChoicesAvailable(tatooine, db94));
        assertTrue(scn.DSHasCardChoiceNotAvailable(cloudCity));
        int used = scn.GetDSUsedPileCount();
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();

        assertAtLocation(tatooine, crawler1);
        assertEquals(used + 3, scn.GetDSUsedPileCount());
    }

    @Test
    public void SandcrawlerAddsToForfeitOfEachJawaAtSameSiteOnly() {
        var scn = GetScenario();
        //test1: your Jawa and opponent's Jawa at the same exterior site are forfeit +1
        //test2: a Jawa at another site is not
        //test3: a character that is not a Jawa is not

        var crawler1 = scn.GetDSCard("crawler1");
        var jawa = scn.GetDSCard("jawa");
        var jawa2 = scn.GetDSCard("jawa2");
        var lsJawa = scn.GetLSCard("lsJawa");
        var luke = scn.GetLSCard("luke");
        var db94 = scn.GetDSCard("db94");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(db94);
        scn.MoveCardsToLocation(site, crawler1, jawa, lsJawa, luke);
        scn.MoveCardsToLocation(db94, jawa2);
        scn.BoardAsPilot(crawler1, scn.GetDSCard("driver1"));
        scn.SkipToPhase(Phase.CONTROL);

        assertEquals(2, scn.GetForfeit(jawa)); //test1
        assertEquals(2, scn.GetForfeit(lsJawa)); //test1
        assertEquals(1, scn.GetForfeit(jawa2)); //test2
        assertEquals(luke.getBlueprint().getForfeit(), scn.GetForfeit(luke), scn.epsilon); //test3
    }

    @Test
    public void SandcrawlerCannotMoveToAMobileSite() {
        var scn = GetScenario();

        var crawler1 = scn.GetDSCard("crawler1");
        var driver1 = scn.GetDSCard("driver1");
        var db94 = scn.GetDSCard("db94");
        var deathStarBay = scn.GetLSCard("dsBay");
        var yavinBay = scn.GetLSCard("yavinBay");

        scn.StartGame();
        scn.MoveLocationToTable(db94);
        scn.MoveLocationToTable(deathStarBay);
        scn.MoveLocationToTable(yavinBay);
        scn.MoveCardsToLocation(db94, crawler1);
        scn.BoardAsPilot(crawler1, driver1);
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(4);

        scn.DSUseCardAction(db94);
        scn.DSExpectDecision("Choose docking bay to transit to");
        assertTrue(scn.DSHasCardChoiceAvailable(yavinBay));
        assertTrue(scn.DSHasCardChoiceNotAvailable(deathStarBay));
        scn.DSChooseCard(yavinBay);
        scn.DSChooseCard(crawler1);
        scn.PassAllResponses();
        assertAtLocation(yavinBay, crawler1);
    }

    @Test
    public void SandcrawlerHoldsOneDriverAndSevenPassengers() {
        var scn = GetScenario();

        var crawler1 = scn.GetDSCard("crawler1");
        var driver1 = scn.GetDSCard("driver1");
        var driver2 = scn.GetDSCard("driver2");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, crawler1, driver1, driver2);
        for (int i = 1; i <= 6; ++i)
            scn.BoardAsPassenger(crawler1, scn.GetDSFiller(i));
        scn.SkipToPhase(Phase.MOVE);

        scn.DSUseCardAction(driver1, "Embark");
        scn.DSChoose("Driver");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(crawler1, driver1));
        scn.LSPass();
        scn.DSUseCardAction(driver2, "Embark");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(crawler1, driver2));
        assertEquals(0, scn.GetPassengerCapacity(crawler1));
    }
}
