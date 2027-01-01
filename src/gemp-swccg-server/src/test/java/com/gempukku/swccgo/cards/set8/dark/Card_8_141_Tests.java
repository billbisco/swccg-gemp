package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Eee Chu Wawa! */
public class Card_8_141_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wicket", "8_32"); // Wicket
                    put("chirpa", "8_3"); // Chief Chirpa
                    put("leia", "1_17"); // Leia Organa
                    put("sound", "8_59"); // Sound The Attack
                }},
                new HashMap<>() {{
                    put("card", "8_141"); // Eee Chu Wawa!
                    put("forest", "8_161"); // Endor: Dark Forest
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EeeChuWawaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Eee Chu Wawa!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Your control phase: Wicket and Leia are at the Dark Forest, and Chief Chirpa is at Chasm Walkway. */
    private VirtualTableScenario GetControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetLSCard("wicket"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chirpa"), scn.GetDSCard("motti"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void EeeChuWawaSubtractsOneFromForfeitOfEachOpponentsEwokForRemainderOfTurn() {
        var scn = GetControlPhase();
        int wicket = scn.GetForfeit(scn.GetLSCard("wicket"));
        int chirpa = scn.GetForfeit(scn.GetLSCard("chirpa"));
        scn.DSPlayCard(scn.GetDSCard("card"), "forfeit -1");
        scn.PassAllResponses();
        assertEquals(wicket - 1, scn.GetForfeit(scn.GetLSCard("wicket")));
        assertEquals(chirpa - 1, scn.GetForfeit(scn.GetLSCard("chirpa")));
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("leia")));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
        scn.SkipToLSTurn();
        assertEquals(wicket, scn.GetForfeit(scn.GetLSCard("wicket")));
    }

    @Test
    public void EeeChuWawaSubtractsTwoFromForfeitOfOneOpponentsCharacterForRemainderOfTurn() {
        var scn = GetControlPhase();
        int wicket = scn.GetForfeit(scn.GetLSCard("wicket"));
        scn.DSPlayCard(scn.GetDSCard("card"), "forfeit -2");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("wicket"), scn.GetLSCard("leia")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("motti")));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertEquals(6 - 2, scn.GetForfeit(scn.GetLSCard("leia")));
        assertEquals(wicket, scn.GetForfeit(scn.GetLSCard("wicket")));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
        scn.SkipToLSTurn();
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("leia")));
    }

    @Test
    public void EeeChuWawaCancelsOneEwoksGameTextForRemainderOfTurnAsLostInterrupt() {
        var scn = GetControlPhase();
        int power = scn.GetPower(scn.GetLSCard("wicket"));
        assertEquals(1 + 1, power);
        scn.DSPlayCard(scn.GetDSCard("card"), "game text");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("wicket"), scn.GetLSCard("chirpa")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("leia")));
        scn.DSChooseCard(scn.GetLSCard("wicket"));
        scn.PassAllResponses();
        assertTrue(scn.GetPower(scn.GetLSCard("wicket")) < power);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSActivatePhaseActions());
        assertEquals(power, scn.GetPower(scn.GetLSCard("wicket")));
    }

    @Test
    public void EeeChuWawaMayNotReduceEwoksOrCancelGameTextWithoutAnEwok() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "forfeit -1"));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "game text"));
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "forfeit -2"));
    }

    @Test
    public void EeeChuWawaCancelsSoundTheAttackAsLostInterrupt() {
        var scn = GetControlPhase();
        scn.MoveCardsToLSHand(scn.GetLSCard("sound"));
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("sound"));
        scn.PassForceUseResponses();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("sound"));
    }
}
