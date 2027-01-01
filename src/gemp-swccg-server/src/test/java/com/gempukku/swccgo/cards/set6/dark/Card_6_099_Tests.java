package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_099_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("chevin", "6_99");
                    put("ephant", "6_101");
                    put("chamber", "6_162");
                    put("bib", "6_98");
                    put("motti", "1_164");
                    put("myo", "1_189");
                }},
                20, 20,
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
    public void ChevinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("chevin").getBlueprint();

        assertEquals("Chevin", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.CHEVIN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MERCENARY);
        }});
    }

    @Test
    public void ChevinHasPowerPlusTwoAndForfeitPlusOneWhileEphantMonAtAudienceChamber() {
        var scn = GetScenario();
        //test1: Ephant Mon at another site changes nothing
        //test2: at the Audience Chamber, wherever Chevin is
        var chevin = scn.GetDSCard("chevin");
        var ephant = scn.GetDSCard("ephant");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(dsLocation, chevin, ephant);
        assertEquals(2, scn.GetPower(chevin)); //test1
        assertEquals(2, scn.GetForfeit(chevin));
        scn.MoveCardsToLocation(chamber, ephant);
        assertEquals(4, scn.GetPower(chevin)); //test2
        assertEquals(3, scn.GetForfeit(chevin));
    }

    @Test
    public void ChevinIsNotBoostedByAnotherAlienAtAudienceChamber() {
        var scn = GetScenario();
        var chevin = scn.GetDSCard("chevin");
        var chamber = scn.GetDSCard("chamber");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, chevin, bib);
        assertEquals(2, scn.GetPower(chevin));
        assertEquals(2, scn.GetForfeit(chevin));
    }

    /** Light Side battles Chevin and the companion at the Marketplace, drawing 7 for battle destiny. */
    private void BattleToDamageSegment(VirtualTableScenario scn, PhysicalCardImpl companion, PhysicalCardImpl companionLocation) {
        var luke = scn.GetLSCard("luke");
        var obi = scn.GetLSCard("obi");
        var chevin = scn.GetDSCard("chevin");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, chevin, luke, obi);
        scn.MoveCardsToLocation(companionLocation, companion);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(7);
        scn.PrepareDSDestiny(0);
        scn.SkipToDamageSegment(true);
        assertEquals(7, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void ChevinMaySatisfyAllAttritionWhenForfeitedAtSameSiteAsYourAlienLeader() {
        var scn = GetScenario();
        var chevin = scn.GetDSCard("chevin");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        BattleToDamageSegment(scn, bib, dsLocation);
        scn.DSUseCardAction(chevin, "Forfeit to satisfy all attrition");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, chevin);
        assertEquals(0, scn.GetUnpaidDSAttrition());
        assertTrue(scn.GetUnpaidDSBattleDamage() > 0);
        assertAtLocation(dsLocation, bib);
    }

    @Test
    public void ChevinMayDeclineToSatisfyAllAttrition() {
        var scn = GetScenario();
        //forfeited in the ordinary way he satisfies only his forfeit value of 2
        var chevin = scn.GetDSCard("chevin");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        BattleToDamageSegment(scn, bib, dsLocation);
        assertTrue(scn.DSCardActionAvailable(chevin, "Forfeit to satisfy all attrition"));
        scn.DSPass();
        scn.DSPayAttritionFromCardInPlay(chevin);
        assertEquals(5, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void ChevinMayNotSatisfyAllAttritionWithLeaderWhoIsNotAlien() {
        var scn = GetScenario();
        var motti = scn.GetDSCard("motti");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        BattleToDamageSegment(scn, motti, dsLocation);
        assertTrue(scn.AwaitingDSAttritionPayment());
    }

    @Test
    public void ChevinMayNotSatisfyAllAttritionWithAlienLeaderAtAnotherSite() {
        var scn = GetScenario();
        var chamber = scn.GetDSCard("chamber");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        BattleToDamageSegment(scn, bib, chamber);
        assertTrue(scn.AwaitingDSAttritionPayment());
    }

    @Test
    public void ChevinMayNotSatisfyAllAttritionWithAlienWhoIsNotLeader() {
        var scn = GetScenario();
        var myo = scn.GetDSCard("myo");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        BattleToDamageSegment(scn, myo, dsLocation);
        assertTrue(scn.AwaitingDSAttritionPayment());
    }
}
