package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("techs", "2_37");
                    put("radar", "1_104");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("jawa", "1_182");
                    put("tusken", "1_196");
                    put("vader", "1_168");
                    put("motti", "1_164");
                    put("dantooine", "1_282");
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
    public void ScannerTechsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("techs").getBlueprint();

        assertEquals("Scanner Techs", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side holds a Jawa, a Tusken Raider, Motti and enough other cards for this hand size; Light Side plays Radar Scanner. */
    private void PlayRadarScanner(VirtualTableScenario scn, int handSize) {
        var techs = scn.GetLSCard("techs");
        var radar = scn.GetLSCard("radar");
        var xwing = scn.GetLSCard("xwing");
        var jawa = scn.GetDSCard("jawa");
        var tusken = scn.GetDSCard("tusken");
        var motti = scn.GetDSCard("motti");
        var dantooine = scn.GetDSCard("dantooine");
        scn.MoveCardsToLSSideOfTable(techs);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing);
        scn.MoveCardsToLSHand(radar);
        scn.MoveCardsToDSHand(jawa, tusken, motti);
        scn.SkipToLSTurn(Phase.CONTROL);
        for (int i = 1; scn.GetDSHandCount() < handSize; i++) {
            scn.MoveCardsToDSHand(scn.GetDSFiller(i));
        }
        assertEquals(handSize, scn.GetDSHandCount());
        scn.LSPlayCard(radar);
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void ScannerTechsDeploysOnYourSideOfTable() {
        var scn = GetScenario();
        var techs = scn.GetLSCard("techs");

        scn.StartGame();
        scn.MoveCardsToLSHand(techs);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(techs);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, techs);
    }

    @Test
    public void ScannerTechsRadarScannerMakesOpponentWithFourteenCardsLoseJawasTuskenRaidersAndStormtroopers() {
        var scn = GetScenario();
        var jawa = scn.GetDSCard("jawa");
        var tusken = scn.GetDSCard("tusken");
        var motti = scn.GetDSCard("motti");

        scn.StartGame();
        PlayRadarScanner(scn, 14);
        scn.DSChooseCard(jawa); // the order in which the 13 cards are lost
        scn.DSChooseCard(tusken);
        for (int i = 1; i <= 10; i++) {
            scn.DSChooseCard(scn.GetDSFiller(i));
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, jawa, tusken, scn.GetDSFiller(1));
        assertInHand(motti);
        assertEquals(1, scn.GetDSHandCount());
    }

    @Test
    public void ScannerTechsRadarScannerMakesOpponentWithThirteenCardsLoseNothing() {
        var scn = GetScenario();

        scn.StartGame();
        PlayRadarScanner(scn, 13);
        assertEquals(0, scn.GetDSLostPileCount());
        assertEquals(13, scn.GetDSHandCount());
    }

    @Test
    public void ScannerTechsRadarScannerIsImmuneToSense() {
        var scn = GetScenario();
        var techs = scn.GetLSCard("techs");
        var radar = scn.GetLSCard("radar");
        var xwing = scn.GetLSCard("xwing");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(techs);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.MoveCardsToLSHand(radar);
        scn.MoveCardsToDSHand(sense);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(radar);
        assertFalse(scn.DSCardPlayAvailable(sense));
    }
}
