package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertTrue;

public class Card_1_119_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("courage", "1_119");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("beru", "1_2");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void WarriorsCourageStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("courage").getBlueprint();

        assertEquals("Warrior's Courage", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
    }

    private void battle(VirtualTableScenario scn, boolean opponentInitiates, PhysicalCardImpl... yours) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("courage"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(site, yours);
        if (opponentInitiates) scn.SkipToPhase(Phase.BATTLE); else scn.SkipToLSTurn(Phase.BATTLE);
        if (opponentInitiates) scn.DSStartBattleAndSkipToWeaponsSegment(site); else scn.LSStartBattleAndSkipToWeaponsSegment(site);
        if (opponentInitiates) scn.DSPass();
    }


    @Test
    public void WarriorsCourageAddsTwoBattleDestinyForLeiaDefendingAlone() {
        var scn = GetScenario();
        var courage = scn.GetLSCard("courage");
        var leia = scn.GetLSCard("leia");
        battle(scn, true, leia);
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(courage, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 2, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, courage);
    }

    @Test
    public void WarriorsCourageAddsOneBattleDestinyForYourWarriorDefendingAlone() {
        var scn = GetScenario();
        var courage = scn.GetLSCard("courage");
        var luke = scn.GetLSCard("luke");
        battle(scn, true, luke);
        int destinies = scn.GetLSBattleDestinyCount();
        assertFalse(scn.LSCardPlayAvailable(courage, "Add two battle destiny"));
        scn.LSPlayCard(courage, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void WarriorsCourageCannotBePlayedForSomeoneWhoIsNotAWarrior() {
        var scn = GetScenario();
        var beru = scn.GetLSCard("beru");
        battle(scn, true, beru);
        assertFalse(scn.LSAnyActionsAvailable());
    }

    @Test
    public void WarriorsCourageCannotBePlayedWhenLeiaIsNotAlone() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var rebel = scn.GetLSCard("rebel");
        battle(scn, true, leia, rebel);
        assertFalse(scn.LSAnyActionsAvailable());
    }

    @Test
    public void WarriorsCourageCannotBePlayedWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var courage = scn.GetLSCard("courage");
        var leia = scn.GetLSCard("leia");
        battle(scn, false, leia);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(courage));
    }
}
