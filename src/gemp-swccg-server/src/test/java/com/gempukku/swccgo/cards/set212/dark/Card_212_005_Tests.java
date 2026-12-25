package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Admiral Trench */
public class Card_212_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kessel", "1_126"); // Kessel
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "212_5"); // Admiral Trench
                    put("ship", "12_184"); // Trade Federation Battleship
                    put("tie", "1_306"); // Vader's Custom TIE
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AdmiralTrenchStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Admiral Trench", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.HARCH, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.VIRTUAL_SET_12);
            add(Icon.SEPARATIST);
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void AdmiralTrenchMakesOpponentsStarshipsDeployForOneMoreAtOpponentsSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("tie"));
        float cost = scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("xwing"), scn.GetLSCard("xwing"), scn.GetLSCard("kessel"), false, null, false, 0, null, false);
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("card"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("tie"))); // the starship has power 2
        assertEquals(cost + 1, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("xwing"), scn.GetLSCard("xwing"), scn.GetLSCard("kessel"), false, null, false, 0, null, false), VirtualTableScenario.epsilon);
    }

    @Test
    public void AdmiralTrenchGoesToUsedPileToMakeEpisodeOneStarshipImmuneToAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("ship"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("ship"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Place character in Used Pile");
        scn.DSChooseCard(scn.GetDSCard("ship"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
        assertTrue(scn.IsImmuneToAttrition(scn.GetDSCard("ship")));
    }
}
