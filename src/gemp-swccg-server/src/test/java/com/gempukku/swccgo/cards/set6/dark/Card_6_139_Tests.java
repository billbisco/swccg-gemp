package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_139_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("trooper1", "1_28");
                }},
                new HashMap<>() {{
                    put("rancor", "6_139");
                    put("rancor2", "6_139");
                    put("pit", "6_166");
                    put("malakili", "6_113");
                    put("cantina", "1_290");
                    put("jundland", "1_293");
                    put("carkoon", "6_170");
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

    @Test
    public void RancorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rancor").getBlueprint();

        assertEquals("Rancor", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.CREATURE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.GIGANTIC_PREDATOR);
        }});
    }

    @Test
    public void RancorDeploysToRancorPitForSix() {
        var scn = GetScenario();
        var rancor = scn.GetDSCard("rancor");
        var pit = scn.GetDSCard("pit");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToDSHand(rancor);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(rancor);
        assertTrue(scn.DSHasCardChoiceNotAvailable(dsSite));
        scn.DSChooseCard(pit);
        scn.PassAllResponses();
        assertAtLocation(pit, rancor);
        assertEquals(force - 6, scn.GetDSForcePileCount());
        assertEquals(5, scn.GetDefense(rancor), scn.epsilon);
    }

    @Test
    public void RancorDeploysOutsideThePitOnlyWhereMalakiliIsTheOnlyCharacter() {
        var scn = GetScenario();
        var trooper1 = scn.GetLSCard("trooper1");
        var rancor = scn.GetDSCard("rancor");
        var malakili = scn.GetDSCard("malakili");
        var cantina = scn.GetDSCard("cantina");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, malakili);
        scn.MoveCardsToDSHand(rancor);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLocation(dsSite, malakili, trooper1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(rancor));
        scn.MoveCardsToTopOfOwnLostPile(trooper1);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(rancor);
        assertTrue(scn.DSHasCardChoiceNotAvailable(cantina));
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, rancor);
    }

    @Test
    public void RancorFerocityIsEightPlusDestiny() {
        var scn = GetScenario();
        var obiwan = scn.GetLSCard("obiwan");
        var rancor = scn.GetDSCard("rancor");
        var pit = scn.GetDSCard("pit");

        scn.StartGame();
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(pit, rancor, obiwan);
        assertEquals(8, scn.game().getModifiersQuerying().getFerocity(scn.gameState(), rancor, 0f), scn.epsilon);
        assertEquals(11, scn.game().getModifiersQuerying().getFerocity(scn.gameState(), rancor, 3f), scn.epsilon);
    }

    @Test
    public void RancorMovesTowardAnotherRancorAtEndOfYourMovePhase() {
        var scn = GetScenario();
        var rancor = scn.GetDSCard("rancor");
        var rancor2 = scn.GetDSCard("rancor2");
        var jundland = scn.GetDSCard("jundland");
        var carkoon = scn.GetDSCard("carkoon");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(jundland);
        scn.MoveLocationToTable(carkoon);
        assertTrue(scn.IsAdjacentTo(jundland, carkoon));
        assertTrue(scn.IsAdjacentTo(dsSite, jundland));
        scn.MoveCardsToLocation(jundland, rancor);
        scn.MoveCardsToLocation(carkoon, rancor2);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSCardActionAvailable(rancor, "Move"));
        scn.DSPass();
        scn.LSPass();
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(5);
        scn.DSDecided("0");
        scn.PassAllResponses();
        //they meet, attack each other and only one survives
        var survivor = rancor.getZone() == Zone.AT_LOCATION ? rancor : rancor2;
        var eaten = survivor == rancor ? rancor2 : rancor;
        assertInZone(Zone.AT_LOCATION, survivor);
        assertInZone(Zone.LOST_PILE, eaten);
    }
}
