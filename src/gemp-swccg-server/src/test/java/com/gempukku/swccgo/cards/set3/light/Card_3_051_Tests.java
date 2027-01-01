package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sighting", "3_51");
                    put("camp", "1_132");
                    put("eisley", "1_133");
                    put("hut", "1_134");
                    put("canyon", "7_130");
                    put("cantina", "1_128");
                    put("corridor", "7_114");
                }},
                new HashMap<>() {{
                    put("walker", "104_5");
                    put("stormtrooper", "1_194");
                    put("dscamp", "1_292");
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
    public void WalkerSightingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sighting").getBlueprint();

        assertEquals("Walker Sighting", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side deploys the card to Marketplace. Is the Interrupt offered? */
    private boolean OfferedAfterDeploying(VirtualTableScenario scn, PhysicalCardImpl deployed) {
        var sighting = scn.GetLSCard("sighting");
        var camp = scn.GetLSCard("camp");
        var eisley = scn.GetLSCard("eisley");
        var hut = scn.GetLSCard("hut");
        var cantina = scn.GetLSCard("cantina");
        var corridor = scn.GetLSCard("corridor");
        scn.StartGame();
        scn.MoveCardsToLSHand(sighting);
        scn.MoveCardsToBottomOfLSReserveDeck(camp, eisley, hut, cantina, corridor);
        scn.MoveCardsToDSHand(deployed);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(deployed);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        return Offered(scn, VirtualTableScenario.LS, sighting);
    }

    @Test
    public void WalkerSightingDeploysUpToThreeExteriorSitesOfPlanetWhenOpponentDeploysATAT() {
        var scn = GetScenario();
        var sighting = scn.GetLSCard("sighting");
        var camp = scn.GetLSCard("camp");
        var eisley = scn.GetLSCard("eisley");
        var hut = scn.GetLSCard("hut");
        var canyon = scn.GetLSCard("canyon");
        var cantina = scn.GetLSCard("cantina");
        var corridor = scn.GetLSCard("corridor");
        //test1: exterior Tatooine sites
        //test2: neither the interior Cantina nor a Cloud City site
        //test3: up to three
        assertTrue(OfferedAfterDeploying(scn, scn.GetDSCard("walker")));
        scn.LSPlayCard(sighting);
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, camp)); //test1
        assertTrue(Selectable(scn, VirtualTableScenario.LS, eisley));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, cantina)); //test2
        assertFalse(Selectable(scn, VirtualTableScenario.LS, corridor));
        scn.LSChooseCard(camp);
        scn.LSChoose("Left");
        scn.PassAllResponses();
        scn.LSChooseCard(eisley);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.LSChooseCard(hut);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, camp, eisley, hut);
        assertTrue(scn.GetLSReserveDeck().contains(canyon)); //test3
    }

    @Test
    public void WalkerSightingIsNotPlayableWhenOpponentDeploysAnotherCard() {
        var scn = GetScenario();
        assertFalse(OfferedAfterDeploying(scn, scn.GetDSCard("stormtrooper")));
    }

    @Test
    public void WalkerSightingIsPlayableWhenOpponentMovesATATToPlanetSite() {
        var scn = GetScenario();
        var sighting = scn.GetLSCard("sighting");
        var eisley = scn.GetLSCard("eisley");
        var walker = scn.GetDSCard("walker");
        var dscamp = scn.GetDSCard("dscamp");

        scn.StartGame();
        scn.MoveLocationToTable(dscamp);
        scn.MoveCardsToLSHand(sighting);
        scn.MoveCardsToBottomOfLSReserveDeck(eisley);
        scn.MoveCardsToLocation(dscamp, walker);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(walker, scn.GetDSStartingLocation());
        assertTrue(Offered(scn, VirtualTableScenario.LS, sighting));
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
