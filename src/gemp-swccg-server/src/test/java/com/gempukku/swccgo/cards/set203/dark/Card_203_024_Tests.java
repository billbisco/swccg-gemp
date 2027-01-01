package com.gempukku.swccgo.cards.set203.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cad Bane */
public class Card_203_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "203_24"); // Cad Bane
                    put("bossk", "4_92"); // Bossk
                    put("trooper", "1_194"); // Stormtrooper
                    put("black3", "1_300"); // Black 3
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CadBaneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Cad Bane", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_3);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
        assertEquals(Species.DUROS, card.getSpecies());
    }

    @Test
    public void CadBaneAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("black3"));
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("black3")));
    }

    @Test
    public void CadBaneAddsOneToPowerOfYourOtherBountyHuntersHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("bossk"), scn.GetDSCard("trooper"));
        assertEquals(4 + 1, scn.GetPower(scn.GetDSCard("bossk")));
        assertEquals(4, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("bossk"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("bossk")));
    }

    @Test
    public void CadBaneDrawsBattleDestinyWhenUnableToOtherwise() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("leia"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    private VirtualTableScenario GetBattleWithJedi(String friend) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard(friend), scn.GetLSCard("obiwan"));
        assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("obiwan")) > 0);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void CadBaneCancelsImmunityToAttritionOfJediWhileWithYourOtherBountyHunter() {
        var scn = GetBattleWithJedi("bossk");
        scn.DSUseCardAction(scn.GetDSCard("card"), "immunity");
        scn.DSChooseCard(scn.GetLSCard("obiwan"));
        scn.PassAllResponses();
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("obiwan")), scn.epsilon);
    }

    @Test
    public void CadBaneMayNotCancelImmunityWithoutYourOtherBountyHunter() {
        var scn = GetBattleWithJedi("trooper");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
