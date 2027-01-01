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

public class Card_8_148_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("oldercode", "8_148");
                    put("cantina", "1_290");
                    put("jawacamp", "1_292");
                    put("wastes", "1_293");
                    put("farm", "1_294");
                    put("interrogation", "7_271");
                    put("dstatooine", "1_289");
                    put("bounty", "4_169");
                    put("ig88", "109_11");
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
    public void ItsAnOlderCodeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("oldercode").getBlueprint();

        assertEquals("It's An Older Code", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The X-wing lands at Marketplace, It's An Older Code is in hand. */
    private void LandXwing(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");
        var oldercode = scn.GetDSCard("oldercode");
        var cantina = scn.GetDSCard("cantina");
        var jawacamp = scn.GetDSCard("jawacamp");
        var wastes = scn.GetDSCard("wastes");
        var farm = scn.GetDSCard("farm");
        var interrogation = scn.GetDSCard("interrogation");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, xwing);
        scn.MoveCardsToDSHand(oldercode);
        scn.MoveCardsToBottomOfDSReserveDeck(cantina, jawacamp, wastes, farm, interrogation);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(xwing, "Land");
        scn.LSChooseCard(scn.GetDSStartingLocation());
    }

    @Test
    public void ItsAnOlderCodeUsedDeploysUpToThreeRelatedSitesWhenOpponentJustLandedStarshipAtExteriorSite() {
        var scn = GetScenario();
        var oldercode = scn.GetDSCard("oldercode");
        var cantina = scn.GetDSCard("cantina");
        var jawacamp = scn.GetDSCard("jawacamp");
        var wastes = scn.GetDSCard("wastes");
        var farm = scn.GetDSCard("farm");
        var interrogation = scn.GetDSCard("interrogation");
        //test1: sites related to Marketplace only
        //test2: up to three
        LandXwing(scn);
        assertTrue(Offered(scn, VirtualTableScenario.DS, oldercode));
        scn.DSPlayUsedInterrupt(oldercode);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(cantina, jawacamp, wastes, farm)); //test1
        assertFalse(Selectable(scn, VirtualTableScenario.DS, interrogation));
        scn.DSChooseCard(cantina);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        scn.DSChooseCard(wastes);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        scn.DSChooseCard(jawacamp);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, jawacamp, wastes, cantina); //test2
        assertInZone(Zone.RESERVE_DECK, farm);
        assertInZone(Zone.TOP_OF_USED_PILE, oldercode);
    }

    @Test
    public void ItsAnOlderCodeUsedIsNotPlayableWhenYouLandStarship() {
        var scn = GetScenario();
        var oldercode = scn.GetDSCard("oldercode");
        var cantina = scn.GetDSCard("cantina");
        var jawacamp = scn.GetDSCard("jawacamp");
        var dstatooine = scn.GetDSCard("dstatooine");
        var bounty = scn.GetDSCard("bounty");
        var ig88 = scn.GetDSCard("ig88");

        scn.StartGame();
        scn.MoveLocationToTable(dstatooine);
        scn.MoveCardsToLocation(dstatooine, bounty);
        scn.BoardAsPilot(bounty, ig88);
        scn.MoveCardsToDSHand(oldercode);
        scn.MoveCardsToBottomOfDSReserveDeck(cantina, jawacamp);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(bounty, "Land");
        scn.DSChooseCard(scn.GetDSStartingLocation());
        assertFalse(Offered(scn, VirtualTableScenario.DS, oldercode));
        assertAtLocation(scn.GetDSStartingLocation(), bounty);
    }

    /** Dark Side plays the Lost function with an X-wing and Luke in Light Side's hand. */
    private void Scan(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        var luke = scn.GetLSCard("luke");
        var oldercode = scn.GetDSCard("oldercode");
        scn.StartGame();
        scn.MoveCardsToDSHand(oldercode);
        scn.MoveCardsToLSHand(xwing, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayLostInterrupt(oldercode);
        scn.PassAllResponses();
        assertEquals(2, force - scn.GetDSForcePileCount());
        scn.DSDismissRevealedCards();
    }

    @Test
    public void ItsAnOlderCodeLostUsesTwoForceAndMayPlaceStarshipFromOpponentsHandInUsedPile() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var luke = scn.GetLSCard("luke");
        var oldercode = scn.GetDSCard("oldercode");

        Scan(scn);
        scn.DSChooseYes();
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, xwing);
        assertInHand(luke);
        assertInZone(Zone.TOP_OF_LOST_PILE, oldercode);
    }

    @Test
    public void ItsAnOlderCodeLostMayLeaveStarshipInOpponentsHand() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var luke = scn.GetLSCard("luke");

        Scan(scn);
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInHand(xwing, luke);
    }

    @Test
    public void ItsAnOlderCodeLostNeedsTwoForce() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var oldercode = scn.GetDSCard("oldercode");

        scn.StartGame();
        scn.MoveCardsToDSHand(oldercode);
        scn.MoveCardsToLSHand(xwing);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(oldercode));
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
