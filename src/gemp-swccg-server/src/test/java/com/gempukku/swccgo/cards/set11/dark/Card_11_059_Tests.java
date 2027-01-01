package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jawa1", "1_12");
                    put("jawa2", "1_12");
                    put("jawa3", "1_12");
                    put("rennek", "6_35");
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("lathe", "11_59");
                    put("scout", "8_172");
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
    public void LatheStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lathe").getBlueprint();

        assertEquals("Lathe", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NIKTO, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.PILOT);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
        }});
    }

    @Test
    public void LatheAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var lathe = scn.GetDSCard("lathe");
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout);
        scn.BoardAsPilot(scout, lathe);
        assertEquals(scout.getBlueprint().getPower().intValue() + 2, scn.GetPower(scout));
    }

    @Test
    public void LatheIsPlacedInLostPileToCauseOpponentsAliensOfSameTitleAtThisSiteToBeLost() {
        var scn = GetScenario();
        //test1: both Jawas here are lost, and Lathe
        //test2: a different alien, two Rebels of the same title and a Jawa at another site stay
        var jawa1 = scn.GetLSCard("jawa1");
        var jawa2 = scn.GetLSCard("jawa2");
        var jawa3 = scn.GetLSCard("jawa3");
        var rennek = scn.GetLSCard("rennek");
        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var lathe = scn.GetDSCard("lathe");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, lathe, jawa1, jawa2, rennek, trooper1, trooper2);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jawa3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(lathe, "Make aliens with same titles lost");
        scn.PassAllResponses();
        scn.DSChooseCard(jawa1);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, lathe); //test1
        assertTrue(scn.GetLSLostPile().contains(jawa1));
        assertTrue(scn.GetLSLostPile().contains(jawa2));
        assertAtLocation(site, rennek, trooper1, trooper2); //test2
        assertAtLocation(scn.GetLSStartingLocation(), jawa3);
    }

    @Test
    public void LatheCannotMakeAliensLostWithoutTwoOfSameTitleAtThisSite() {
        var scn = GetScenario();
        var jawa1 = scn.GetLSCard("jawa1");
        var jawa2 = scn.GetLSCard("jawa2");
        var jawa3 = scn.GetLSCard("jawa3");
        var rennek = scn.GetLSCard("rennek");
        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var lathe = scn.GetDSCard("lathe");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), lathe, jawa1, rennek, trooper1, trooper2);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jawa2, jawa3);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(lathe, "Make aliens"));
    }

    @Test
    public void LatheShufflesOpponentsReserveDeckOncePerTurnForOneForce() {
        var scn = GetScenario();
        //test1: 1 Force
        //test2: once per turn
        //test3: again during the opponent's turn
        var lathe = scn.GetDSCard("lathe");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), lathe);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        int reserve = scn.GetLSReserveDeckCount();
        var top = scn.GetLSReserveDeck().stream().toList();
        scn.DSUseCardAction(lathe, "Shuffle opponent's Reserve Deck");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        assertNotEquals(top, scn.GetLSReserveDeck().stream().toList());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(lathe)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(lathe, "Shuffle opponent's Reserve Deck")); //test3
    }

    @Test
    public void LatheCannotShuffleWithoutForce() {
        var scn = GetScenario();
        var lathe = scn.GetDSCard("lathe");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), lathe);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(lathe));
    }
}
