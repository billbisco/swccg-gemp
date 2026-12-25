package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Warrior's Courage (printed) */
public class Card_1_119o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_119o"); // ?
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                    put("guard", "1_26"); // Rebel Guard
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WarriorsCouragePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Warrior's Courage", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Dark Side battles the given character, alone at Marketplace. */
    private VirtualTableScenario GetDefending(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        return scn;
    }

    @Test
    public void WarriorsCouragePrintedAddsOneBattleDestinyWhenWarriorDefendsAlone() {
        var scn = GetDefending("trooper");
        scn.LSPlayCard(scn.GetLSCard("card"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false));
    }

    @Test
    public void WarriorsCouragePrintedAddsTwoBattleDestinyWhenLeiaDefendsAlone() {
        var scn = GetDefending("leia");
        scn.LSPlayCard(scn.GetLSCard("card"), "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false));
    }

    @Test
    public void WarriorsCouragePrintedMayNotBePlayedForNonWarrior() {
        var scn = GetDefending("guard");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void WarriorsCouragePrintedMayNotBePlayedWhenWarriorInitiatedBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
