package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_197_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("operative", "7_197");
                    put("raithal", "4_164");
                    put("street", "7_291");
                    put("swamp", "7_292");
                    put("bay", "7_289");
                    put("gambler", "1_176");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("canyon", "7_293");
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
    public void RaithalOperativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("operative").getBlueprint();

        assertEquals("Raithal Operative", card.getTitle());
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
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.OPERATIVE);
        }});
    }

    /** Raithal and the given generic site on it are on table. */
    private void PutSiteOnRaithal(VirtualTableScenario scn, PhysicalCardImpl site) {
        if (scn.GetDSCard("raithal").getZone() != Zone.LOCATIONS) {
            scn.MoveLocationToTable(scn.GetDSCard("raithal"));
        }
        scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, "Raithal", null).getFirst());
    }

    @Test
    public void RaithalOperativeAddsOneToYourForceDrainsAtSameRaithalSite() {
        var scn = GetScenario();
        //test1: at his Raithal site
        //test2: not at another Raithal site
        var operative = scn.GetDSCard("operative");
        var street = scn.GetDSCard("street");
        var swamp = scn.GetDSCard("swamp");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");

        scn.StartGame();
        PutSiteOnRaithal(scn, street);
        PutSiteOnRaithal(scn, swamp);
        scn.MoveCardsToLocation(street, operative, trooper2);
        scn.MoveCardsToLocation(swamp, trooper1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(street);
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
    public void RaithalOperativeCannotForceDrainAloneAtRaithalSite() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var street = scn.GetDSCard("street");

        scn.StartGame();
        PutSiteOnRaithal(scn, street);
        scn.MoveCardsToLocation(street, operative);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSForceDrainAvailable(street));
    }

    @Test
    public void RaithalOperativeDoesNotAddToForceDrainAtSiteOnAnotherPlanet() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), operative);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal());
        assertEquals(1, scn.GetPower(operative));
    }

    @Test
    public void RaithalOperativePowerIsPlusOneAtRaithalSiteOrPlusTwoWithYourGamblerOnRaithal() {
        var scn = GetScenario();
        //test1: +1
        //test2: a gambler elsewhere changes nothing
        //test3: your gambler at another Raithal site: +2
        var operative = scn.GetDSCard("operative");
        var street = scn.GetDSCard("street");
        var swamp = scn.GetDSCard("swamp");
        var gambler = scn.GetDSCard("gambler");

        scn.StartGame();
        PutSiteOnRaithal(scn, street);
        PutSiteOnRaithal(scn, swamp);
        scn.MoveCardsToLocation(street, operative);
        assertEquals(2, scn.GetPower(operative)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gambler);
        assertEquals(2, scn.GetPower(operative)); //test2
        scn.MoveCardsToLocation(swamp, gambler);
        assertEquals(3, scn.GetPower(operative)); //test3
    }

    @Test
    public void RaithalOperativeOpponentsGamblerDoesNotAddToPower() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var operative = scn.GetDSCard("operative");
        var street = scn.GetDSCard("street");

        scn.StartGame();
        PutSiteOnRaithal(scn, street);
        scn.MoveCardsToLocation(street, operative, han);
        assertEquals(2, scn.GetPower(operative));
    }

    @Test
    public void RaithalOperativeDeploysSiteToRaithalFromReserveDeckOnceDuringEachOfYourDeployPhases() {
        var scn = GetScenario();
        //test1: a site that may deploy to Raithal; a Tatooine site may not
        //test2: the site is on Raithal
        //test3: once
        var operative = scn.GetDSCard("operative");
        var street = scn.GetDSCard("street");
        var swamp = scn.GetDSCard("swamp");
        var bay = scn.GetDSCard("bay");
        var canyon = scn.GetDSCard("canyon");

        scn.StartGame();
        PutSiteOnRaithal(scn, street);
        scn.MoveCardsToLocation(street, operative);
        scn.MoveCardsToBottomOfDSReserveDeck(swamp, canyon, bay);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(operative, "Deploy site from Reserve Deck");
        assertTrue(scn.DSHasCardChoiceAvailable(swamp)); //test1
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(swamp);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, swamp); //test2
        assertEquals("Raithal", swamp.getPartOfSystem());
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(operative)); //test3
    }

    @Test
    public void RaithalOperativeCannotDeploySiteWhileNotAtRaithalSite() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var street = scn.GetDSCard("street");

        scn.StartGame();
        PutSiteOnRaithal(scn, street);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), operative);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(operative));
    }

    @Test
    public void RaithalOperativeCannotDeploySiteDuringControlPhase() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var street = scn.GetDSCard("street");

        scn.StartGame();
        PutSiteOnRaithal(scn, street);
        scn.MoveCardsToLocation(street, operative);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(operative));
    }
}
