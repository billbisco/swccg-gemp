package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

/** Seventh Sister */
public class Card_213_012_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("jedi", "9_24"); // Luke Skywalker, Jedi Knight
                }},
                new HashMap<>() {{
                    put("card", "213_12"); // Seventh Sister
                    put("probot", "200_88"); // Probot
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SeventhSisterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Seventh Sister", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_13);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INQUISITOR);
            add(Keyword.FEMALE);
        }});
        assertEquals(Species.MIRIALAN, card.getSpecies());
    }

    private int GetAttritionAgainstDS(String companion) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard(companion));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(0);
        scn.SkipToEndOfPowerSegment(true);
        return (int) scn.game().getGameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.DS);
    }

    @Test
    public void SeventhSisterSubtractsOneFromAttritionAgainstYouWhileWithJedi() {
        assertEquals(GetAttritionAgainstDS("luke") - 1, GetAttritionAgainstDS("jedi"));
    }

    private int GetForceUsedToDraw(boolean probeDroid) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        if (probeDroid)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("probot"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Draw top card");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetDSHandCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Draw top card"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void SeventhSisterOncePerTurnMayUseOneForceToDrawTopCardFreeIfYourProbeDroidHere() {
        assertEquals(1, GetForceUsedToDraw(false));
        assertEquals(0, GetForceUsedToDraw(true));
    }

    @Test
    public void SeventhSisterYourInquisitorsAndProbeDroidsHereAreImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("probot"), scn.GetDSCard("trooper"));
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(4, modifiers.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
        assertEquals(4, modifiers.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("probot")), scn.epsilon);
        assertFalse(modifiers.hasAnyImmunityToAttrition(scn.gameState(), scn.GetDSCard("trooper")));
    }
}
