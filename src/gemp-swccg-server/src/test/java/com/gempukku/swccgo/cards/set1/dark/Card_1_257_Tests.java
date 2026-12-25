package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_1_257_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("lone", "1_257");
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("motti", "1_164");
                    put("black", "1_299");
                    put("kessel", "1_288");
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
    public void LonePilotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lone").getBlueprint();

        assertEquals("Lone Pilot", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void battleAtKessel(VirtualTableScenario scn, PhysicalCardImpl... yours) {
        var lone = scn.GetDSCard("lone");
        var kessel = scn.GetDSCard("kessel");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, xwing);
        scn.MoveCardsToLocation(kessel, yours);
        scn.MoveCardsToDSHand(lone);
        scn.LSActivateForceCheat(1);
        scn.DSActivateForceCheat(1);
    }

    private int battleDestinyAdded(VirtualTableScenario scn, String text) {
        var lone = scn.GetDSCard("lone");
        var kessel = scn.GetDSCard("kessel");

        scn.StartBattleAndSkipToWeaponsSegment(kessel);
        scn.LSPass();
        int count = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(lone, text);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, lone);
        return scn.GetDSBattleDestinyCount() - count;
    }

    @Test
    public void LonePilotAddsOneBattleDestinyWhenYourPermanentPilotDefendsAlone() {
        var scn = GetScenario();
        battleAtKessel(scn, scn.GetDSCard("tie"));
        assertEquals(1, battleDestinyAdded(scn, "Add one"));
    }

    @Test
    public void LonePilotAddsTwoBattleDestinyWhenMottiDefendsAlone() {
        var scn = GetScenario();
        var black = scn.GetDSCard("black");
        var motti = scn.GetDSCard("motti");

        battleAtKessel(scn, black);
        scn.BoardAsPilot(black, motti);
        assertEquals(2, battleDestinyAdded(scn, "Add two"));
    }

    @Test
    public void LonePilotMayNotBePlayedWithTwoPilotsDefending() {
        var scn = GetScenario();
        var lone = scn.GetDSCard("lone");
        var kessel = scn.GetDSCard("kessel");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");

        battleAtKessel(scn, tie, tie2);
        scn.StartBattleAndSkipToWeaponsSegment(kessel);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(lone));
    }

    @Test
    public void LonePilotMayNotBePlayedWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var lone = scn.GetDSCard("lone");
        var kessel = scn.GetDSCard("kessel");
        var tie = scn.GetDSCard("tie");

        battleAtKessel(scn, tie);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, kessel);
        assertFalse(scn.DSCardPlayAvailable(lone));
    }
}
