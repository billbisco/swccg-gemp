package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_1_102o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nowhere", "1_102o");
                    put("xwing", "1_146");
                    put("gold5", "1_142");
                    put("pops", "1_23");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void OutOfNowhereStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("nowhere").getBlueprint();

        assertEquals("Out Of Nowhere", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void OutOfNowhereAddsOneBattleDestinyForOneForce() {
        var scn = GetScenario();
        var nowhere = scn.GetLSCard("nowhere");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, xwing, tie);
        scn.MoveCardsToLSHand(nowhere);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassForceUseResponses();
        int force = scn.GetLSForcePileCount();
        scn.DSPass();
        scn.LSPlayCard(nowhere);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void OutOfNowhereMayNotBePlayedWithManeuverThreeOnly() {
        var scn = GetScenario();
        var nowhere = scn.GetLSCard("nowhere");
        var gold5 = scn.GetLSCard("gold5");
        var pops = scn.GetLSCard("pops");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, gold5, tie);
        scn.BoardAsPassenger(gold5, pops);
        scn.MoveCardsToLSHand(nowhere);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassForceUseResponses();
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(nowhere));
    }

    @Test
    public void OutOfNowhereMayNotBePlayedWhenOwnerInitiates() {
        var scn = GetScenario();
        var nowhere = scn.GetLSCard("nowhere");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, xwing, tie);
        scn.MoveCardsToLSHand(nowhere);
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        assertFalse(scn.LSCardPlayAvailable(nowhere));
    }
}
