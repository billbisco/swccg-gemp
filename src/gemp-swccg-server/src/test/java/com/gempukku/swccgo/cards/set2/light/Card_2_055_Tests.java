package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Quite A Mercenary */
public class Card_2_055_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quiteAMercenary", "2_55");
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("elis", "1_243"); // Elis Helrot
                    put("vader", "1_168"); // Darth Vader
                    put("storm", "1_194"); // Stormtrooper
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("cantina", "1_290"); // Cantina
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
    public void QuiteAMercenaryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("quiteAMercenary").getBlueprint();
        
        assertEquals("Quite A Mercenary", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side transports the two characters with Elis Helrot from the Marketplace to the Cantina. */
    private void DarkSideTransports(VirtualTableScenario scn) {
        var quiteAMercenary = scn.GetLSCard("quiteAMercenary");
        var elis = scn.GetDSCard("elis");
        var storm = scn.GetDSCard("storm");
        var tarkin = scn.GetDSCard("tarkin");
        var cantina = scn.GetDSCard("cantina");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToDSHand(elis);
        scn.MoveCardsToLSHand(quiteAMercenary);
        scn.MoveCardsToLocation(dstart, storm, tarkin);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.EnsureLSForcePile(3);
        scn.PrepareDSDestiny(2);
        scn.DSPlayCard(elis);
        scn.DSChooseCard(dstart);
        scn.DSChooseCard(cantina);
        scn.DSChooseCards(storm, tarkin);
        scn.PassAllResponses();
        scn.DSChooseYes();
        while (scn.LSGetDecision() == null || !scn.LSCardPlayAvailable(quiteAMercenary)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void QuiteAMercenaryMakesElisHelrotAndAllCharactersTransportedLostForTwoForce() {
        var scn = GetScenario();
        var quiteAMercenary = scn.GetLSCard("quiteAMercenary");
        var elis = scn.GetDSCard("elis");
        var storm = scn.GetDSCard("storm");
        var tarkin = scn.GetDSCard("tarkin");
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        DarkSideTransports(scn);
        assertAtLocation(cantina, storm, tarkin);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(quiteAMercenary);
        scn.PassAllResponses();
        scn.DSChooseCard(storm);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, elis, storm, tarkin);
        assertInZone(Zone.USED_PILE, quiteAMercenary);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void QuiteAMercenaryPreventsAJustDeployedSmugglerFromMovingThisTurn() {
        var scn = GetScenario();
        //test1: this turn
        //test2: next turn he may move
        var quiteAMercenary = scn.GetLSCard("quiteAMercenary");
        var han = scn.GetLSCard("han");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(han, quiteAMercenary);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSDeployCard(han);
        scn.LSChooseCard(lstart);
        while (!scn.LSDecisionAvailable("just deployed")) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSPlayCard(quiteAMercenary);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, quiteAMercenary);
        assertTrue(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), han)); //test1
        scn.SkipToDSTurn();
        assertFalse(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), han)); //test2
    }

    @Test
    public void QuiteAMercenaryMayNotTargetAJustDeployedCharacterWhoIsNotASmuggler() {
        var scn = GetScenario();
        var quiteAMercenary = scn.GetLSCard("quiteAMercenary");
        var luke = scn.GetLSCard("luke");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(luke, quiteAMercenary);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(lstart);
        while (!scn.AwaitingDSDeployPhaseActions()) {
            assertFalse(scn.LSGetDecision() != null && scn.LSCardPlayAvailable(quiteAMercenary));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(lstart, luke);
    }
}
