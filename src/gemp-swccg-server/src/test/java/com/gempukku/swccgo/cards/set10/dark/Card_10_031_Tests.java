package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("arica", "10_31");
                    put("rifle", "1_317");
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
    public void AricaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("arica").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.MUSICIAN);
            add(Keyword.SPY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MARA_JADE);
        }});
    }

    @Test
    public void AricaDeploysAsAnUndercoverSpyToASite() {
        var scn = GetScenario();
        //test1: she is on Light Side's side of the location and not active
        var luke = scn.GetLSCard("luke");
        var arica = scn.GetDSCard("arica");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToDSHand(arica);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(arica);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, arica);
        assertTrue(arica.isUndercover()); //test1
        assertEquals(force - 5, scn.GetDSForcePileCount());
    }

    @Test
    public void AricaReducesLukesForfeitAndImmunityToAttritionByTwoWhilePresent() {
        var scn = GetScenario();
        //test1: 7 and < 3 with her elsewhere
        //test2: 5 and < 1 with her present
        //test3: Leia keeps hers
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var arica = scn.GetDSCard("arica");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, luke, leia);
        scn.MoveCardsToLocation(chasm, arica);
        assertEquals(7, scn.GetForfeit(luke)); //test1
        assertEquals(3, q.getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon);
        scn.MoveCardsToLocation(site, arica);
        assertEquals(5, scn.GetForfeit(luke)); //test2
        assertEquals(1, q.getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon);
        assertEquals(6, scn.GetForfeit(leia)); //test3
        assertEquals(2, q.getImmunityToAttritionLessThan(scn.gameState(), leia), scn.epsilon);
    }

    @Test
    public void AricaIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var arica = scn.GetDSCard("arica");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, arica);
        assertEquals(4, q.getImmunityToAttritionLessThan(scn.gameState(), arica), scn.epsilon);
    }

    private void AricaUndercoverWithBlaster(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var arica = scn.GetDSCard("arica");
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, arica, luke);
        scn.AttachCardsTo(arica, rifle);
        scn.MakeCardGoUndercover(arica);
    }

    @Test
    public void AricaMayBreakCoverToFireAWeaponForFreeDuringOpponentsControlPhase() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var arica = scn.GetDSCard("arica");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        AricaUndercoverWithBlaster(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(arica.isUndercover());
        scn.LSPass();
        scn.PrepareDSDestiny(7);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(arica);
        scn.DSChooseCard(rifle);
        scn.PassAllResponsesUntil("");
        assertFalse(arica.isUndercover());
        assertEquals(force, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, luke);
    }

    @Test
    public void AricaCannotBreakCoverToFireDuringYourControlPhaseOrOpponentsDeployPhase() {
        var scn = GetScenario();
        var arica = scn.GetDSCard("arica");

        scn.StartGame();
        AricaUndercoverWithBlaster(scn);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardActionAvailable(arica, "fire"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        scn.DSExpectDecision("Choose Deploy action");
        assertFalse(scn.DSCardActionAvailable(arica, "fire"));
    }
}
