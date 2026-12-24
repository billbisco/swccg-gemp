package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Something Hit Us! */
public class Card_4_148_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("somethingHitUs", "4_148");
                    put("self2", "4_148");
                    put("motti", "1_164"); // Admiral Motti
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
    public void SomethingHitUsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("somethingHitUs").getBlueprint();
        
        assertEquals("Something Hit Us!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SomethingHitUsLosesOneForceToAddOneToAttritionCumulatively() {
        var scn = GetScenario();
        //test1: first copy
        //test2: second copy
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var somethingHitUs = scn.GetDSCard("somethingHitUs");
        var self2 = scn.GetDSCard("self2");
        var motti = scn.GetDSCard("motti");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(somethingHitUs, self2);
        scn.MoveCardsToLocation(dstart, motti, storm, trooper, trooper2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(2);
        scn.PassPowerSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw");
        scn.DSChooseYes();
        while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardPlayAvailable(somethingHitUs)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(somethingHitUs);
        while (!(scn.AwaitingDSForceLossPayment())) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPayForceLossFromReserveDeck();
        while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardPlayAvailable(self2)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        scn.DSPlayCard(self2);
        while (!(scn.AwaitingDSForceLossPayment())) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPayForceLossFromReserveDeck();
        while (!(scn.AwaitingLSAttritionPayment() || scn.AwaitingLSBattleDamagePayment())) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(2 + 1 + 1, scn.GetUnpaidLSAttrition());
        assertInZone(Zone.USED_PILE, somethingHitUs, self2);
    }
}
