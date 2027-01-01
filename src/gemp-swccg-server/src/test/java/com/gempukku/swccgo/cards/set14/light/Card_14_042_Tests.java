package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lift", "14_42");
                    put("jarjar", "11_4");
                    put("luke", "1_19");
                    put("cantina", "1_128");
                    put("munchen", "11_16");
                }},
                new HashMap<>() {{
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
    public void GimmeALiftStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lift").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void GimmeALiftRelocatesJarJarToBattleJustInitiatedAtAdjacentSite() {
        var scn = GetScenario();
        //test1: free; he takes part in the battle
        var lift = scn.GetLSCard("lift");
        var jarjar = scn.GetLSCard("jarjar");
        var luke = scn.GetLSCard("luke");
        var cantina = scn.GetLSCard("cantina");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, jarjar);
        scn.MoveCardsToLocation(site, luke, vader);
        scn.MoveCardsToLSHand(lift);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(lift, "Relocate");
        scn.LSChooseCard(jarjar);
        scn.PassAllResponses();
        assertAtLocation(site, jarjar);
        assertTrue(scn.IsParticipatingInBattle(jarjar)); //test1
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, lift);
    }

    @Test
    public void GimmeALiftCannotRelocateJarJarFromASiteThatIsNotAdjacent() {
        var scn = GetScenario();
        var lift = scn.GetLSCard("lift");
        var jarjar = scn.GetLSCard("jarjar");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, jarjar);
        scn.MoveCardsToLocation(site, luke, vader);
        scn.MoveCardsToLSHand(lift);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("ptional responses");
        assertFalse(scn.LSCardPlayAvailable(lift));
    }

    @Test
    public void GimmeALiftAddsOneToJarJarsLandspeedForRemainderOfTurn() {
        var scn = GetScenario();
        var lift = scn.GetLSCard("lift");
        var jarjar = scn.GetLSCard("jarjar");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, jarjar);
        scn.MoveCardsToLSHand(lift);
        scn.SkipToLSTurn(Phase.CONTROL);
        int landspeed = scn.GetLandspeed(jarjar);
        scn.LSPlayCard(lift, "landspeed");
        scn.LSChooseCard(jarjar);
        scn.PassAllResponses();
        assertEquals(landspeed + 1, scn.GetLandspeed(jarjar));
        scn.SkipToDSTurn();
        assertEquals(landspeed, scn.GetLandspeed(jarjar));
    }

    @Test
    public void GimmeALiftTakesJarJarOnBriskyMorningMunchenIntoHand() {
        var scn = GetScenario();
        var lift = scn.GetLSCard("lift");
        var jarjar = scn.GetLSCard("jarjar");
        var munchen = scn.GetLSCard("munchen");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(munchen);
        scn.StackCardsOn(munchen, jarjar);
        scn.MoveCardsToLSHand(lift);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(lift, "into hand");
        scn.LSChooseCard(jarjar);
        scn.PassAllResponses();
        assertInHand(jarjar);
    }
}
