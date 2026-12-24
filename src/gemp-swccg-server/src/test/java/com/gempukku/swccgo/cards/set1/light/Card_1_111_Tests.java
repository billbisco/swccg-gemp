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

public class Card_1_111_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("solo", "1_111");
                    put("han", "1_11");
                    put("momaw", "1_20");
                    put("luke", "1_19");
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
    public void SoloHanStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("solo").getBlueprint();

        assertEquals("Solo Han", card.getTitle());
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
        scn.MoveCardsToLSHand(scn.GetLSCard("solo"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(site, yours);
        if (opponentInitiates) scn.SkipToPhase(Phase.BATTLE); else scn.SkipToLSTurn(Phase.BATTLE);
        if (opponentInitiates) scn.DSStartBattleAndSkipToWeaponsSegment(site); else scn.LSStartBattleAndSkipToWeaponsSegment(site);
        if (opponentInitiates) scn.DSPass();
    }


    @Test
    public void SoloHanAddsTwoBattleDestinyForHanDefendingAlone() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var han = scn.GetLSCard("han");
        battle(scn, true, han);
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(solo, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 2, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, solo);
    }

    @Test
    public void SoloHanAddsOneBattleDestinyForYourAlienDefendingAlone() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var momaw = scn.GetLSCard("momaw");
        battle(scn, true, momaw);
        int destinies = scn.GetLSBattleDestinyCount();
        assertFalse(scn.LSCardPlayAvailable(solo, "Add two battle destiny"));
        scn.LSPlayCard(solo, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void SoloHanCannotBePlayedForSomeoneElse() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        battle(scn, true, luke);
        assertFalse(scn.LSAnyActionsAvailable());
    }

    @Test
    public void SoloHanCannotBePlayedWhenHanIsNotAlone() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSCard("rebel");
        battle(scn, true, han, rebel);
        assertFalse(scn.LSAnyActionsAvailable());
    }

    @Test
    public void SoloHanCannotBePlayedWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var han = scn.GetLSCard("han");
        battle(scn, false, han);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(solo));
    }
}
