package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Obi-Wan Kenobi, Padawan Learner */
public class Card_11_007_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "11_7");
                    put("trooper", "1_28"); // Rebel Trooper
                    put("cantina", "1_128"); // Cantina
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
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
    public void ObiWanKenobiPadawanLearnerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("obiwan").getBlueprint();
        
        assertEquals("Obi-Wan Kenobi, Padawan Learner", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PADAWAN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.OBIWAN);
        }});
    }

    @Test
    public void ObiWanKenobiPadawanLearnerDeploysMinusTwoToTatooine() {
        var scn = GetScenario();
        var obiwan = scn.GetLSCard("obiwan");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(obiwan);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.DrainLSForcePileTo(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(obiwan);
        assertTrue(scn.LSHasCardChoiceAvailable(dstart));
        assertTrue(scn.LSHasCardChoiceNotAvailable(lstart));
        scn.LSChooseCard(dstart);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
    }

    private void BattleAtMarketplace(VirtualTableScenario scn, String initiator, PhysicalCardImpl from) {
        var obiwan = scn.GetLSCard("obiwan");
        var trooper = scn.GetLSCard("trooper");
        var cantina = scn.GetLSCard("cantina");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(from, obiwan);
        scn.MoveCardsToLocation(dstart, trooper, storm);
        scn.SkipToTurn(initiator, 1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.InitiateBattle(initiator, dstart);
    }

    @Test
    public void ObiWanKenobiPadawanLearnerMayRelocateForTwoForceToABattleOpponentJustInitiatedAtARelatedTatooineSite() {
        var scn = GetScenario();
        var obiwan = scn.GetLSCard("obiwan");
        var cantina = scn.GetLSCard("cantina");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        BattleAtMarketplace(scn, scn.DS, cantina);
        while (!scn.LSDecisionAvailable("Optional responses") || !scn.LSCardActionAvailable(obiwan)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(obiwan);
        scn.PassAllResponses();
        assertAtLocation(dstart, obiwan);
        assertTrue(scn.IsParticipatingInBattle(obiwan));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void ObiWanKenobiPadawanLearnerMayNotRelocateToABattleYouInitiate() {
        var scn = GetScenario();
        var obiwan = scn.GetLSCard("obiwan");
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        BattleAtMarketplace(scn, scn.LS, cantina);
        while (!(scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions())) {
            assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(obiwan));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(cantina, obiwan);
    }

    @Test
    public void ObiWanKenobiPadawanLearnerMayNotRelocateFromAnUnrelatedSite() {
        var scn = GetScenario();
        var obiwan = scn.GetLSCard("obiwan");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        BattleAtMarketplace(scn, scn.DS, lstart);
        while (!(scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions())) {
            assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(obiwan));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(lstart, obiwan);
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void ObiWanKenobiPadawanLearnerIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var obiwan = scn.GetLSCard("obiwan");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(lstart, obiwan);
        assertEquals(4, GetImmunity(scn, obiwan), scn.epsilon);
    }
}
