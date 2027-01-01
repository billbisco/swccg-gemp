package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_152_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("recon", "8_152");
                    put("scout", "7_195");
                    put("igar", "8_94");
                    put("dyer", "8_93");
                    put("grond", "8_102");
                    put("prison", "1113_22");
                    put("vader", "1_168");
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
    public void ScoutReconStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("recon").getBlueprint();

        assertEquals("Scout Recon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ScoutReconAddsOneToLandspeedOfYourScoutAtExteriorPlanetSiteForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: a scout only
        //test2: +1 until the end of this turn
        var recon = scn.GetDSCard("recon");
        var scout = scn.GetDSCard("scout");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(recon);
        scn.MoveCardsToLocation(dsLocation, scout, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(recon);
        assertTrue(scn.DSHasCardChoiceAvailable(scout)); //test1
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scout);
        scn.PassAllResponses();
        assertEquals(2, scn.GetLandspeed(scout)); //test2
        assertEquals(1, scn.GetLandspeed(vader));
        assertInZone(Zone.USED_PILE, recon);
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(2, scn.GetLandspeed(scout));
        scn.SkipToLSTurn();
        assertEquals(1, scn.GetLandspeed(scout));
    }

    @Test
    public void ScoutReconMayNotTargetScoutAtInteriorSite() {
        var scn = GetScenario();
        var recon = scn.GetDSCard("recon");
        var scout = scn.GetDSCard("scout");
        var prison = scn.GetDSCard("prison");

        scn.StartGame();
        scn.MoveCardsToDSHand(recon);
        scn.MoveLocationToTable(prison);
        scn.MoveCardsToLocation(prison, scout);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(recon));
    }

    /** Light Side battles Igar and the companion, drawing 5 for battle destiny. */
    private void BattleToInitialAttrition(VirtualTableScenario scn, PhysicalCardImpl companion) {
        var luke = scn.GetLSCard("luke");
        var obi = scn.GetLSCard("obi");
        var recon = scn.GetDSCard("recon");
        var igar = scn.GetDSCard("igar");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(recon);
        scn.MoveCardsToLocation(dsLocation, igar, companion, luke, obi);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
    }

    @Test
    public void ScoutReconSubtractsDestinyFromAttritionAgainstYouIfIgarIsWithDyerInBattle() {
        var scn = GetScenario();
        var recon = scn.GetDSCard("recon");
        var dyer = scn.GetDSCard("dyer");

        scn.StartGame();
        BattleToInitialAttrition(scn, dyer);
        scn.PrepareDSDestiny(2);
        scn.DSPlayCard(recon);
        scn.PassAllResponses();
        assertEquals(5 - 2, scn.GetUnpaidDSAttrition());
        assertEquals(1, scn.GetUnpaidLSAttrition());
        assertInZone(Zone.USED_PILE, recon);
    }

    @Test
    public void ScoutReconSubtractsDestinyFromAttritionAgainstYouIfIgarIsWithGrondInBattle() {
        var scn = GetScenario();
        var recon = scn.GetDSCard("recon");
        var grond = scn.GetDSCard("grond");

        scn.StartGame();
        BattleToInitialAttrition(scn, grond);
        assertTrue(scn.DSCardPlayAvailable(recon));
    }

    @Test
    public void ScoutReconMayNotReduceAttritionIfIgarIsWithSomeoneElse() {
        var scn = GetScenario();
        var recon = scn.GetDSCard("recon");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        BattleToInitialAttrition(scn, vader);
        scn.DSExpectDecision("INITIAL_ATTRITION_CALCULATED");
        assertFalse(scn.DSCardPlayAvailable(recon));
    }
}
