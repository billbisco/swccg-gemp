package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_236_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("charming", "1_236");
                    put("tarkin", "1_179");
                    put("vader", "1_168");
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
    public void CharmingToTheLastStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("charming").getBlueprint();

        assertEquals("Charming To The Last", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side battles the Rebel at the Marketplace, holding the Interrupt. */
    private void Battle(VirtualTableScenario scn, PhysicalCardImpl imperial, PhysicalCardImpl... rebels) {
        var charming = scn.GetDSCard("charming");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(charming);
        scn.MoveCardsToLocation(dsLocation, imperial);
        scn.MoveCardsToLocation(dsLocation, rebels);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void CharmingToTheLastAddsOneBattleDestinyWithRebelOfAbilityGreaterThanTwo() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var charming = scn.GetDSCard("charming");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        Battle(scn, tarkin, luke);
        int before = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(charming);
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, charming);
    }

    @Test
    public void CharmingToTheLastAddsTwoBattleDestinyIfRebelIsLeia() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var charming = scn.GetDSCard("charming");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        Battle(scn, tarkin, leia);
        int before = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(charming);
        scn.PassAllResponses();
        assertEquals(before + 2, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void CharmingToTheLastMayNotBePlayedWithRebelOfAbilityTwo() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var charming = scn.GetDSCard("charming");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        Battle(scn, tarkin, wedge);
        assertFalse(scn.DSCardPlayAvailable(charming));
    }

    @Test
    public void CharmingToTheLastMayNotBePlayedWithoutTarkin() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var charming = scn.GetDSCard("charming");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        Battle(scn, vader, luke, leia);
        assertFalse(scn.DSCardPlayAvailable(charming));
    }
}
