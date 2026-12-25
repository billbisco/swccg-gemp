package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Down With The Emperor! (V) */
public class Card_200_038_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_38"); // Down With The Emperor!
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("tup", "209_3"); // CT-5385 (Tup)
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DownWithTheEmperorVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Down With The Emperor!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DownWithTheEmperorVReducesAllImmunityToAttritionByThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.ApplyAdHocModifier(new ImmuneToAttritionLessThanModifier(scn.GetDSCard("vader"), 5));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("vader")), VirtualTableScenario.epsilon);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        assertEquals(2, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("vader")), VirtualTableScenario.epsilon);
    }

    @Test
    public void DownWithTheEmperorVKeepsOwnPermanentWeaponsFromBeingFired() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("tup"), scn.GetDSCard("trooper"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("tup"), "Fire"));
    }

    @Test
    public void DownWithTheEmperorVMakesOpponentLoseOneForceWhenTheyLoseBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("trooper"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int life = scn.GetDSLifeForceRemaining();
        scn.SkipToPowerSegment();
        scn.SkipBattleDestinyDraws(false);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        assertEquals(life - 1, scn.GetDSLifeForceRemaining());
    }

    @Test
    public void DownWithTheEmperorVUsesThreeForceDuringOwnDrawPhaseToStay() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.DRAW);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Use 3 Force");
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void DownWithTheEmperorVMayBePlacedInUsedPileDuringOwnDrawPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Place in Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }
}
