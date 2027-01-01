package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

/** Ketwol (V) */
public class Card_216_034_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "216_34"); // Ketwol
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("bay2", "1_136"); // Yavin 4: Docking Bay
                    put("luke", "1_19"); // Luke Skywalker
                    put("ywing", "1_147"); // Y-wing
                    put("kessel", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                    put("tie", "1_303"); // TIE Advanced x1
                    put("cannon", "1_313"); // Boosted TIE Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KetwolVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ketwol", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.PACITHHIP, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.KETWOL);
        }});
    }

    @Test
    public void KetwolVAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("ywing"));
        int power = scn.GetPower(scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("ywing")));
    }

    @Test
    public void KetwolVMakesDockingBayTransitToAndFromSameSiteFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("bay2"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"));
        assertTrue(scn.game().getModifiersQuerying().getDockingBayTransitCost(scn.gameState(), scn.GetLSCard("luke"), scn.GetLSCard("bay"), scn.GetLSCard("bay2"), 0) > 0);
        scn.MoveCardsToLocation(scn.GetLSCard("bay2"), scn.GetLSCard("card"));
        assertEquals(0, scn.game().getModifiersQuerying().getDockingBayTransitCost(scn.gameState(), scn.GetLSCard("luke"), scn.GetLSCard("bay"), scn.GetLSCard("bay2"), 0), VirtualTableScenario.epsilon);
        assertEquals(0, scn.game().getModifiersQuerying().getDockingBayTransitCost(scn.gameState(), scn.GetLSCard("card"), scn.GetLSCard("bay2"), scn.GetLSCard("bay"), 0), VirtualTableScenario.epsilon);
    }

    @Test
    public void KetwolVLosesOneForceToCancelTargetingOfStarfighterHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("ywing"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("tie"), scn.GetDSCard("cannon"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("kessel"));
        scn.EnsureDSForcePile(1);
        scn.PrepareDSDestiny(7);
        int life = scn.GetLSLifeForceRemaining();
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("ywing"));
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Cancel targeting")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Cancel targeting");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("ywing").isHit());
        assertEquals(life - 1, scn.GetLSLifeForceRemaining());
    }
}
