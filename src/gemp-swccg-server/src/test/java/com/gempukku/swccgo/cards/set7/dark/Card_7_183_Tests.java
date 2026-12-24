package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_183_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("operative", "7_183");
                    put("kashyyyk", "2_146");
                    put("swamp", "7_292");
                    put("forest", "7_284");
                    put("cave", "7_282");
                    put("canyon", "7_293");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("bossk", "4_92");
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
    public void KashyyykOperativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("operative").getBlueprint();

        assertEquals("Kashyyyk Operative", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.OPERATIVE);
        }});
    }

    /** Kashyyyk and the given generic site on it are on table. */
    private void PutSiteOnKashyyyk(VirtualTableScenario scn, PhysicalCardImpl site) {
        var kashyyyk = scn.GetDSCard("kashyyyk");
        if (kashyyyk.getZone() != Zone.LOCATIONS) {
            scn.MoveLocationToTable(kashyyyk);
        }
        scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, "Kashyyyk", null).getFirst());
    }

    @Test
    public void KashyyykOperativeAddsOneToYourForceDrainsAtSameKashyyykSite() {
        var scn = GetScenario();
        //test1: at the Kashyyyk site
        //test2: not elsewhere
        var operative = scn.GetDSCard("operative");
        var swamp = scn.GetDSCard("swamp");
        var forest = scn.GetDSCard("forest");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");

        scn.StartGame();
        PutSiteOnKashyyyk(scn, forest);
        PutSiteOnKashyyyk(scn, swamp);
        scn.MoveCardsToLocation(forest, operative, trooper2);
        scn.MoveCardsToLocation(swamp, trooper1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(forest);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal()); //test1
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSForceDrainAt(swamp);
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal()); //test2
    }

    @Test
    public void KashyyykOperativePowerIsPlusOneAtKashyyykSiteOrPlusTwoWithYourTrandoshanOnKashyyyk() {
        var scn = GetScenario();
        //test1: +1
        //test2: a Trandoshan elsewhere changes nothing
        //test3: a Trandoshan at another Kashyyyk site: +2
        var operative = scn.GetDSCard("operative");
        var swamp = scn.GetDSCard("swamp");
        var forest = scn.GetDSCard("forest");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        PutSiteOnKashyyyk(scn, forest);
        PutSiteOnKashyyyk(scn, swamp);
        scn.MoveCardsToLocation(forest, operative);
        assertEquals(2, scn.GetPower(operative)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bossk);
        assertEquals(2, scn.GetPower(operative)); //test2
        scn.MoveCardsToLocation(swamp, bossk);
        assertEquals(3, scn.GetPower(operative)); //test3
    }

    @Test
    public void KashyyykOperativeHasNoBonusAwayFromKashyyyk() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var forest = scn.GetDSCard("forest");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        PutSiteOnKashyyyk(scn, forest);
        scn.MoveCardsToLocation(forest, bossk);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), operative);
        assertEquals(1, scn.GetPower(operative));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void KashyyykOperativeDeploysSiteToKashyyykFromReserveDeckOnceDuringEachOfYourDeployPhases() {
        var scn = GetScenario();
        //test1: the site is on Kashyyyk
        //test2: once
        var operative = scn.GetDSCard("operative");
        var swamp = scn.GetDSCard("swamp");
        var forest = scn.GetDSCard("forest");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        PutSiteOnKashyyyk(scn, forest);
        scn.MoveCardsToLocation(forest, operative);
        scn.MoveCardsToBottomOfDSReserveDeck(swamp, trooper1);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(operative));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(operative, "Deploy site from Reserve Deck");
        scn.DSChooseCard(swamp);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, swamp); //test1
        assertEquals("Kashyyyk", swamp.getPartOfSystem());
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(operative)); //test2
    }

    @Test
    public void KashyyykOperativeCannotDeploySiteWhileNotAtKashyyykSite() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var forest = scn.GetDSCard("forest");

        scn.StartGame();
        PutSiteOnKashyyyk(scn, forest);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), operative);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(operative));
    }
}
