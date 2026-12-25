package com.gempukku.swccgo.cards.set1108.light;

import java.util.List;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1108_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("table", "1108_4");
                    put("attark", "6_4");
                    put("ghoel", "6_16");
                    put("crell", "6_2");
                    put("laudica", "6_25");
                    put("leslomy", "6_26");
                    put("loje", "6_27");
                    put("vul", "6_45");
                    put("han", "102_2");
                    put("murr", "12_18");
                    put("wookiee", "7_50");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("jabba", "6_109");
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
    public void BargainingTableStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("table").getBlueprint();
        assertEquals("Bargaining Table", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BargainingTableDeploysUniqueAliensFromReserveDeckDuringDeployPhase() {
        var scn = GetScenario();
        var table = scn.GetLSCard("table");
        var attark = scn.GetLSCard("attark");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(table);
        scn.MoveCardsToTopOfLSReserveDeck(attark);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(table, "Deploy alien from Reserve Deck"));
    }

    @Test
    public void BargainingTableRaisesForfeitOfYourUniqueAliensOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("table"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ghoel"), scn.GetLSCard("wookiee"), scn.GetLSCard("luke"), scn.GetDSCard("jabba"));
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("ghoel")));
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("wookiee")));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
        assertEquals(7, scn.GetForfeit(scn.GetDSCard("jabba")));
    }

    @Test
    public void BargainingTableRaisesForfeitByTwoWhenPrintedDeployIsAtLeastPrintedForfeit() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("table"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("vul"), scn.GetLSCard("murr"));
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("han")));
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("vul")));
        // a smuggler with deploy 3 and forfeit 3
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("murr")));
    }

    private void DeployForCost(String card, int cost) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("table"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void BargainingTableMakesCostlyNonSmugglerAlienDeployMinusOne() {
        DeployForCost("han", 3);
    }

    @Test
    public void BargainingTableDoesNotReduceSmugglersDeployCost() {
        DeployForCost("murr", 3);
    }

    @Test
    public void BargainingTableDoesNotReduceDeployCostBelowPrintedForfeit() {
        DeployForCost("ghoel", 2);
    }

    @Test
    public void BargainingTableDeploysOneNamedAlienFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("table"));
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("attark"), scn.GetLSCard("crell"), scn.GetLSCard("ghoel"), scn.GetLSCard("laudica"),
                scn.GetLSCard("leslomy"), scn.GetLSCard("loje"), scn.GetLSCard("vul"), scn.GetLSCard("han"), scn.GetLSCard("luke"));
        scn.LSUseCardAction(scn.GetLSCard("table"), "Deploy alien");
        scn.PassAllResponses();
        assertEquals(7, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("vul"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("vul"));
    }

    @Test
    public void BargainingTableDeploysAnotherNamedAlienInTheSameDeployPhase() {
        var scn = GetScenario();
        var table = scn.GetLSCard("table");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(table);
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("attark"), scn.GetLSCard("vul"));
        for (var alien : List.of(scn.GetLSCard("vul"), scn.GetLSCard("attark"))) {
            assertTrue(scn.LSCardActionAvailable(table, "Deploy alien"));
            scn.LSUseCardAction(table, "Deploy alien");
            scn.PassAllResponses();
            scn.LSChooseCard(alien);
            scn.LSChooseCard(site);
            scn.PassAllResponses();
            assertAtLocation(site, alien);
            scn.DSPass();
        }
    }

    @Test
    public void BargainingTableMayNotBeUsedAgainAfterAnUnsuccessfulSearch() {
        var scn = GetScenario();
        var table = scn.GetLSCard("table");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(table);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLSHand(scn.GetLSCard("attark"), scn.GetLSCard("crell"), scn.GetLSCard("ghoel"), scn.GetLSCard("laudica"),
                scn.GetLSCard("leslomy"), scn.GetLSCard("loje"), scn.GetLSCard("vul"));
        scn.LSUseCardAction(table, "Deploy alien");
        scn.PassAllResponses();
        assertEquals(0, scn.LSGetSelectableCount());
        scn.LSPass();
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(table));
    }

    @Test
    public void BargainingTableMayNotBeUsedOutsideYourDeployPhase() {
        var scn = GetScenario();
        var table = scn.GetLSCard("table");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(table);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(table));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(table));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCardActionAvailable(table));
    }
}
