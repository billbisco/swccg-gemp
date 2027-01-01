package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("generators", "3_61");
                    put("trench", "3_63");
                    put("droid", "7_3");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("jquille", "1108_40");
                    put("stormtrooper", "1_194");
                    put("alien", "6_103");
                }},
                40, 40,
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
    public void JQuilleStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("jquille").getBlueprint();

        assertEquals("J'Quille", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void readyToDeploy(VirtualTableScenario scn, PhysicalCardImpl... hand) {
        scn.MoveCardsToDSHand(hand);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int forceLost(VirtualTableScenario scn) {
        scn.PassAllResponses();
        int lost = scn.GetLSLostPileCount();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void JQuilleMakesOpponentLoseOneForceForEachLightSideCharacterPresentWhenDeployed() {
        var scn = GetScenario();
        var jquille = scn.GetDSCard("jquille");
        var alien = scn.GetDSCard("alien");
        var han = scn.GetLSCard("han");
        var droid = scn.GetLSCard("droid");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, han, droid, alien);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        readyToDeploy(scn, jquille);
        scn.DSDeployCard(jquille);
        scn.DSChooseCard(site);
        assertEquals(2, forceLost(scn));
    }

    @Test
    public void JQuilleMakesOpponentLoseNoForceWhenNoLightSideCharacterPresent() {
        var scn = GetScenario();
        var jquille = scn.GetDSCard("jquille");
        var alien = scn.GetDSCard("alien");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, alien);
        readyToDeploy(scn, jquille);
        scn.DSDeployCard(jquille);
        scn.DSChooseCard(site);
        assertEquals(0, forceLost(scn));
        assertAtLocation(site, jquille);
    }

    @Test
    public void JQuilleMakesOpponentLoseForceOnlyOncePerGame() {
        var scn = GetScenario();
        var jquille = scn.GetDSCard("jquille");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, han);
        readyToDeploy(scn, jquille);
        scn.DSDeployCard(jquille);
        scn.DSChooseCard(site);
        assertEquals(1, forceLost(scn));

        scn.SkipToLSTurn();
        scn.MoveCardsToDSHand(jquille);
        scn.SkipToDSTurn();
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(jquille);
        scn.DSChooseCard(site);
        assertEquals(0, forceLost(scn));
        assertAtLocation(site, jquille);
    }

    @Test
    public void JQuilleMayDeployToAShieldedSiteAndSuspendsTheShieldThereForTheTurn() {
        var scn = GetScenario();
        var jquille = scn.GetDSCard("jquille");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var generators = scn.GetLSCard("generators");
        var trench = scn.GetLSCard("trench");

        scn.StartGame();
        scn.MoveLocationToTable(generators);
        scn.MoveLocationToTable(trench);
        readyToDeploy(scn, jquille, stormtrooper);

        //test1: others may not deploy to the shielded site
        scn.DSDeployCard(stormtrooper);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(trench)); //test1
        scn.DSPass();

        //test2: J'Quille may
        scn.DSDeployCard(jquille);
        assertTrue(scn.DSHasCardChoiceAvailable(trench));
        scn.DSChooseCard(trench);
        scn.PassAllResponses();
        assertAtLocation(trench, jquille); //test2
        scn.LSPass();

        //test3: now others may too, at his site only
        scn.DSDeployCard(stormtrooper);
        assertTrue(scn.DSHasCardChoiceAvailable(trench)); //test3
        assertFalse(scn.DSHasCardChoiceAvailable(generators)); //test3
        scn.DSPass();

        //test4: the shield is back next turn
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(stormtrooper);
        assertFalse(scn.DSHasCardChoiceAvailable(trench)); //test4
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("generators", "3_61");
                    put("trench", "3_63");
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("jquille", "1108_40");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("barrier", "1_249");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void Deploy(VirtualTableScenario scn) {
        scn.DSDeployCard(scn.GetDSCard("jquille"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
    }

    @Test
    public void JQuilleWithNoLightSideCharacterPresentKeepsTheForceLossForLater() {
        var scn = GetScenarioWithOtherCards();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("jquille"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        Deploy(scn);
        assertFalse(scn.AwaitingLSForceLossPayment());

        scn.MoveCardsToDSHand(scn.GetDSCard("jquille"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        Deploy(scn);
        assertTrue(scn.AwaitingLSForceLossPayment());
    }
}
