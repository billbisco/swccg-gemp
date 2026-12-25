package com.gempukku.swccgo.cards.set9.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("order", "9_1");
                    put("cruiser", "1_140");
                    put("ywing", "1_147");
                    put("frigate", "9_80");
                    put("biggs", "1_3");
                    put("ackbar", "9_6");
                    put("tatooine", "1_127");
                    put("dodonna", "1_10");
                }},
                new HashMap<>(),
                15,
                15,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CapitalSupportStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("order").getBlueprint();

        assertEquals("Capital Support", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ADMIRALS_ORDER);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
    private int CostToDeployAboard(String pilot, String ship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(ship));
        scn.MoveCardsToLSHand(scn.GetLSCard(pilot));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(pilot));
        scn.LSChooseCard(scn.GetLSCard(ship));
        if (scn.LSDecisionAvailable("Choose capacity slot"))
            scn.LSChooseOption("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetLSCard(ship), scn.GetLSCard(pilot)));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void CapitalSupportPilotsDeployForLessAboardCapitalStarships() {
        var scn = GetScenario();

        //test1: pilot -1
        //test2: admiral -2
        //test3: no change aboard a starfighter
        assertEquals(1, CostToDeployAboard("biggs", "cruiser")); //test1
        assertEquals(2, CostToDeployAboard("ackbar", "cruiser")); //test2
        assertEquals(2, CostToDeployAboard("biggs", "ywing")); //test3
    }

    @Test
    public void CapitalSupportCapitalStarshipsWithPilotCharacterAboardGainImmunity() {
        var scn = GetScenario();
        var order = scn.GetLSCard("order");
        var frigate = scn.GetLSCard("frigate");
        var cruiser = scn.GetLSCard("cruiser");
        var ywing = scn.GetLSCard("ywing");
        var biggs = scn.GetLSCard("biggs");
        var ackbar = scn.GetLSCard("ackbar");

        //test1: a permanent pilot is not a character aboard
        //test2: with a pilot character immune to attrition < 4
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(order);
        scn.MoveCardsToLocation(system, frigate, cruiser, ywing);
        scn.BoardAsPilot(cruiser, biggs);
        assertEquals(0, Immunity(scn, frigate), scn.epsilon); //test1
        assertEquals(0, Immunity(scn, ywing), scn.epsilon);
        assertEquals(4, Immunity(scn, cruiser), scn.epsilon); //test2
        scn.BoardAsPilot(frigate, ackbar);
        assertEquals(4, Immunity(scn, frigate), scn.epsilon);
    }

    @Test
    public void CapitalSupportOpponentLosesForceForBattlegroundSitesControlledByGeneral() {
        var scn = GetScenario();
        var order = scn.GetLSCard("order");
        var dodonna = scn.GetLSCard("dodonna");
        var tatooine = scn.GetLSCard("tatooine");
        var ywing = scn.GetLSCard("ywing");

        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLSSideOfTable(order);
        scn.MoveCardsToLocation(site, dodonna);
        scn.MoveCardsToLocation(tatooine, ywing);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(order);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(order));
    }

    @Test
    public void CapitalSupportNoForceLossWithoutOccupyingRelatedSystem() {
        var scn = GetScenario();
        var order = scn.GetLSCard("order");
        var dodonna = scn.GetLSCard("dodonna");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLSSideOfTable(order);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dodonna);
        scn.SkipToLSTurn(Phase.CONTROL);

        assertFalse(scn.LSCardActionAvailable(order));
    }

    @Test
    public void CapitalSupportNoForceLossWithoutGeneralAtSite() {
        var scn = GetScenario();
        var order = scn.GetLSCard("order");
        var biggs = scn.GetLSCard("biggs");
        var tatooine = scn.GetLSCard("tatooine");
        var ywing = scn.GetLSCard("ywing");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLSSideOfTable(order);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), biggs);
        scn.MoveCardsToLocation(tatooine, ywing);
        scn.SkipToLSTurn(Phase.CONTROL);

        assertFalse(scn.LSCardActionAvailable(order));
    }
}
