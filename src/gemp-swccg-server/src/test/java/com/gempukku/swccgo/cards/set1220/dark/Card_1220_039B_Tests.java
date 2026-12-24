package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Battle;
import com.gempukku.swccgo.logic.modifiers.querying.BattleDestiny;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_039B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("domination", "1220_39");
                    put("vader", "1_168");
                    put("bast", "1_165");
                    put("greedoD", "1_177");
                    put("slave", "5_177");
                    put("tie", "1_304");
                    put("tatooine", "1_289");
                    put("stormtrooper", "1_194");
                    put("lost", "1_194");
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
    public void ImperialDominationStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("domination").getBlueprint();

        assertEquals("Imperial Domination", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ImperialDominationDeploysOnTable() {
        var scn = GetScenario();
        var domination = scn.GetDSCard("domination");

        scn.StartGame();
        scn.MoveCardsToDSHand(domination);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(domination));
        scn.DSPlayCard(domination);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, domination);
    }

    private VirtualTableScenario OnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("domination"));
        return scn;
    }

    private void AfterDeploying(String card, Zone expected) {
        var scn = OnTable();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(8);
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(card.equals("tie") ? scn.GetDSCard("tatooine") : scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertInZone(expected, scn.GetDSCard("domination"));
    }

    @Test
    public void ImperialDominationIsLostWhenYouHaveNonImperialCharacter() {
        AfterDeploying("greedoD", Zone.LOST_PILE);
    }

    @Test
    public void ImperialDominationIsLostWhenYouHaveIndependentStarship() {
        var scn = OnTable();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("slave"));
        scn.BoardAsPilot(scn.GetDSCard("slave"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("bast"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("bast"), scn.GetDSStartingLocation());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("domination"));
    }

    @Test
    public void ImperialDominationStaysWithImperialsAndOtherStarships() {
        AfterDeploying("bast", Zone.SIDE_OF_TABLE);
        AfterDeploying("tie", Zone.SIDE_OF_TABLE);
    }

    /** Vader and Luke at one site; opponent occupies that many further locations. */
    private VirtualTableScenario Battle(String initiator, int opponentsOtherLocations) {
        var scn = OnTable();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        if (opponentsOtherLocations > 0)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToTurn(initiator, 1);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"), scn.GetDSCard("slave"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.InitiateBattle(initiator, site);
        return scn;
    }

    private boolean Offered(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("domination"), text))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void ImperialDominationRetrievesAnImperialWhenYouInitiateBattle() {
        var scn = Battle(VirtualTableScenario.DS, 0);
        assertTrue(Offered(scn, "Retrieve an Imperial"));
        scn.DSUseCardAction(scn.GetDSCard("domination"), "Retrieve an Imperial");
        scn.PassAllResponses();
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("slave")));
        scn.DSChooseCard(scn.GetDSCard("lost"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("lost"));
    }

    @Test
    public void ImperialDominationDoesNotRetrieveWhenOpponentInitiatesBattle() {
        var scn = Battle(VirtualTableScenario.LS, 0);
        assertFalse(Offered(scn, "Retrieve an Imperial"));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void ImperialDominationDoesNotRetrieveWhileYouOccupyFewerLocations() {
        var scn = Battle(VirtualTableScenario.DS, 1);
        assertFalse(Offered(scn, "Retrieve an Imperial"));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void ImperialDominationRetrievesAnImperialWhenYouWinBattle() {
        var scn = Battle(VirtualTableScenario.LS, 0);
        scn.SkipToDamageSegment(false);
        assertTrue(Offered(scn, "Retrieve an Imperial"));
    }

    private VirtualTableScenario BattleDestiny(String card, int opponentsOtherLocations) {
        var scn = Battle(VirtualTableScenario.LS, opponentsOtherLocations);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(card));
        scn.PassResponses("power segment");
        scn.PassAllResponsesUntil("battle destiny?");
        scn.DSChooseYes();
        return scn;
    }

    @Test
    public void ImperialDominationTakesImperialJustDrawnForDestinyIntoHandAndRedraws() {
        var scn = BattleDestiny("bast", 0);
        assertTrue(Offered(scn, "Take Imperial into hand"));
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("domination"), "Take Imperial into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("bast"));
        // Vader adds 1 to his side's battle destiny draws
        assertEquals(6 + 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void ImperialDominationDoesNotTakeOtherCardsDrawnForDestiny() {
        assertFalse(Offered(BattleDestiny("tie", 0), "Take Imperial into hand"));
    }

    @Test
    public void ImperialDominationDoesNotTakeDestinyWhileYouOccupyFewerLocations() {
        assertFalse(Offered(BattleDestiny("bast", 1), "Take Imperial into hand"));
    }
}
