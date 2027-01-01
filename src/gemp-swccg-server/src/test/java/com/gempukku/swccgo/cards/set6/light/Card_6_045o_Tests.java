package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Vul Tazaene */
public class Card_6_045o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_45o");
                    put("xwing", "1_146");
                    put("speeder", "1_149");
                    put("yavin", "1_135");
                    put("luke", "1_19");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("sisters", "1_195");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void VulTazaenePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Vul Tazaene", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.VUL);
        }});
    }

    @Test
    public void VulTazaenePrintedAddsTwoToPowerOfStarshipHePilotsOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("xwing")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("card"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("speeder")));
    }

    /** Vul and Luke pilot the Falcon against a TIE and Light Side draws this battle destiny; says whether his action is offered. */
    private boolean IsOffered(VirtualTableScenario scn, int destiny) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("falcon"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.LSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("yavin"));
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(destiny);
        scn.LSChooseYes();
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"));
            if (offeredNow)
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void VulTazaenePrintedMayUseTwoForceToAddTwoToDestinyOfTwoDuringBattle() {
        var scn = GetScenario();
        assertTrue(IsOffered(scn, 2));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add 2");
        scn.PassAllResponses();
        assertEquals(2 + 2, scn.GetLSTotalDestiny());
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertFalse(IsOffered(GetScenario(), 3));
    }

    @Test
    public void VulTazaenePrintedIsLostWithTonnikaSistersIfPresentWithThem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("sisters"));
        scn.DSPass();
        scn.LSPass();
        scn.DSChooseCard(scn.GetDSCard("sisters"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("sisters")));
    }
}
