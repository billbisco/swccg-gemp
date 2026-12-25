package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_227_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yaddle", "227_28");
                    put("jedi", "1_21");
                    put("xwing", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("emperor", "9_109");
                    put("vader", "1_168");
                    put("destroyer", "1_302");
                    put("system", "1_289");
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YaddleStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("yaddle").getBlueprint();
        assertEquals("Yaddle", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** A battle at the system with Obi-Wan or Luke piloting; may Dark Side cancel battle destiny there? */
    private boolean DarkMayCancelBattleDestiny(String pilot) {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("yaddle"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard(pilot));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        return !scn.game().getModifiersQuerying().mayNotCancelBattleDestinyDraws(scn.gameState(), scn.LS, scn.DS, false);
    }

    @Test
    public void YaddleProtectsBattleDestinyDrawsWhereYourJediPilotsAStarship() {
        assertFalse(DarkMayCancelBattleDestiny("jedi"));
    }

    @Test
    public void YaddleDoesNotProtectBattleDestinyDrawsWhereYouHaveNoJedi() {
        assertTrue(DarkMayCancelBattleDestiny("luke"));
    }

    @Test
    public void YaddleCancelsAllImmunityToAttritionHereWhileWithADarkJediMaster() {
        var scn = GetScenario();
        var yaddle = scn.GetLSCard("yaddle");
        var emperor = scn.GetDSCard("emperor");
        var mods = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), yaddle, scn.GetDSCard("vader"));
        assertEquals(6, mods.getImmunityToAttritionLessThan(scn.gameState(), yaddle), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), emperor);
        assertEquals(0, mods.getImmunityToAttritionLessThan(scn.gameState(), yaddle), scn.epsilon);
        assertFalse(scn.IsImmuneToAttrition(emperor));
    }
}
