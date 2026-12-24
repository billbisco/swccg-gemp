package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_080_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("take", "6_80");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("rennek", "6_35");
                    put("chamber", "6_81");
                }},
                new HashMap<>() {{
                    put("jabba", "6_109");
                    put("bib", "6_98");
                    put("dungeon", "6_164");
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
    public void YouWillTakeMeToJabbaNowStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("take").getBlueprint();

        assertEquals("You Will Take Me To Jabba Now", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void YouWillTakeMeToJabbaNowRelocatesYourCharacterFromRelatedSiteToJabbasSite() {
        var scn = GetScenario();
        //test1: a character at a related site may be chosen, one at another planet may not
        //test2: relocated for free; Used Interrupt
        var take = scn.GetLSCard("take");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var jabba = scn.GetDSCard("jabba");
        var bib = scn.GetDSCard("bib");
        var dungeon = scn.GetDSCard("dungeon");

        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        scn.MoveCardsToLocation(dungeon, jabba);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, bib);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.MoveCardsToLSHand(take);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(take, "Relocate character to Jabba's site");
        assertTrue(scn.LSHasCardChoiceAvailable(luke)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(trooper, bib));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertAtLocation(dungeon, luke); //test2
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, take);
    }

    @Test
    public void YouWillTakeMeToJabbaNowCannotRelocateWhenJabbaIsNotAtJabbasPalaceSite() {
        var scn = GetScenario();
        var take = scn.GetLSCard("take");
        var luke = scn.GetLSCard("luke");
        var jabba = scn.GetDSCard("jabba");
        var dungeon = scn.GetDSCard("dungeon");

        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jabba);
        scn.MoveCardsToLocation(dungeon, luke);
        scn.MoveCardsToLSHand(take);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(take, "Relocate"));
    }

    @Test
    public void YouWillTakeMeToJabbaNowDeploysAlienFromReserveDeckToAudienceChamberDuringYourDeployPhase() {
        var scn = GetScenario();
        //test1: an alien, not a Rebel or a droid
        //test2: its deploy cost is paid
        var take = scn.GetLSCard("take");
        var rennek = scn.GetLSCard("rennek");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLSHand(take);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(take, "Deploy alien from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(rennek)); //test1
        scn.LSChooseCard(rennek);
        System.out.println("DBG DeploysAlienFromRese DS: " + scn.DescribeDecision(scn.DS) + " | LS: " + scn.DescribeDecision(scn.LS) + " phase " + scn.GetCurrentPhase() + " ACTIONS " + (scn.DSAnyDecisionsAvailable() && scn.DSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.DSGetADParam("actionText")) : "") + (scn.LSAnyDecisionsAvailable() && scn.LSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.LSGetADParam("actionText")) : ""));
        scn.PassAllResponses();
        assertAtLocation(chamber, rennek); //test2
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void YouWillTakeMeToJabbaNowCannotDeployAlienOutsideYourDeployPhase() {
        var scn = GetScenario();
        //test1: your control phase
        //test2: the opponent's deploy phase
        var take = scn.GetLSCard("take");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLSHand(take);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(take)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(take)); //test1
    }

    @Test
    public void YouWillTakeMeToJabbaNowCannotDeployAlienWithoutAudienceChamber() {
        var scn = GetScenario();
        var take = scn.GetLSCard("take");

        scn.StartGame();
        scn.MoveCardsToLSHand(take);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(take));
    }
}
