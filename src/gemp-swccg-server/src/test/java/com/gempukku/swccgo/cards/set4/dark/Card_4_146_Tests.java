package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Res Luk Ra'auf */
public class Card_4_146_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "4_146"); // Res Luk Raauf
                    put("bossk", "4_92"); // Bossk
                    put("dengar", "4_100"); // Dengar
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ResLukRaaufStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Res Luk Ra'auf", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetBattle(String player, String... defenders) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        for (String defender : defenders)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(defender));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(player, scn.GetDSStartingLocation());
        if (player.equals(VirtualTableScenario.LS))
            scn.LSPass();
        return scn;
    }

    @Test
    public void ResLukRaaufAddsTwoBattleDestinyWhenBosskDefendsAlone() {
        var scn = GetBattle(VirtualTableScenario.LS, "bossk");
        scn.DSPlayCard(scn.GetDSCard("card"), "two battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void ResLukRaaufAddsOnlyOneBattleDestinyForAnotherBountyHunterDefendingAlone() {
        var scn = GetBattle(VirtualTableScenario.LS, "dengar");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "two battle destiny"));
        scn.DSPlayCard(scn.GetDSCard("card"), "one battle destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void ResLukRaaufRequiresBountyHunterToBeAloneAndDefending() {
        var scn = GetBattle(VirtualTableScenario.LS, "bossk", "trooper");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn = GetBattle(VirtualTableScenario.DS, "bossk");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
