package com.gempukku.swccgo.cards.set1.dark;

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

public class Card_1_258_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("lone", "1_258");
                    put("tagge", "1_178");
                    put("vader", "1_168");
                    put("bast", "1_165");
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
    public void LoneWarriorStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lone").getBlueprint();

        assertEquals("Lone Warrior", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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
        scn.MoveCardsToDSHand(scn.GetDSCard("lone"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(site, yours);
        if (opponentInitiates) scn.SkipToPhase(Phase.BATTLE); else scn.SkipToDSTurn(Phase.BATTLE);
        if (opponentInitiates) scn.LSStartBattleAndSkipToWeaponsSegment(site); else scn.DSStartBattleAndSkipToWeaponsSegment(site);
        if (opponentInitiates) scn.LSPass();
    }


    @Test
    public void LoneWarriorAddsTwoBattleDestinyForTaggeDefendingAlone() {
        var scn = GetScenario();
        var lone = scn.GetDSCard("lone");
        var tagge = scn.GetDSCard("tagge");
        battle(scn, true, tagge);
        int destinies = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(lone, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 2, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, lone);
    }

    @Test
    public void LoneWarriorAddsOneBattleDestinyForYourWarriorDefendingAlone() {
        var scn = GetScenario();
        var lone = scn.GetDSCard("lone");
        var vader = scn.GetDSCard("vader");
        battle(scn, true, vader);
        int destinies = scn.GetDSBattleDestinyCount();
        assertFalse(scn.DSCardPlayAvailable(lone, "Add two battle destiny"));
        scn.DSPlayCard(lone, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void LoneWarriorCannotBePlayedForSomeoneWhoIsNotAWarrior() {
        var scn = GetScenario();
        var bast = scn.GetDSCard("bast");
        battle(scn, true, bast);
        assertFalse(scn.DSAnyActionsAvailable());
    }

    @Test
    public void LoneWarriorCannotBePlayedWhenTaggeIsNotAlone() {
        var scn = GetScenario();
        var tagge = scn.GetDSCard("tagge");
        var trooper = scn.GetDSCard("trooper");
        battle(scn, true, tagge, trooper);
        assertFalse(scn.DSAnyActionsAvailable());
    }

    @Test
    public void LoneWarriorCannotBePlayedWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var lone = scn.GetDSCard("lone");
        var tagge = scn.GetDSCard("tagge");
        battle(scn, false, tagge);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(lone));
    }
}
