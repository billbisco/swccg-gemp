package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Nar Shaddaa */
public class Card_200_058_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_58"); // Nar Shaddaa
                    put("xwing", "1_146"); // X-wing
                    put("toolkit", "4_10"); // Han's Toolkit
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("hutta", "6_168"); // Nal Hutta
                    put("tie", "1_306"); // Vader's Custom TIE
                    put("boba", "5_91"); // Boba Fett
                    put("tie2", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NarShaddaaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Nar Shaddaa", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getParsec());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void NarShaddaaAddsOneToLightSideForceDrainHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("xwing"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.LS), VirtualTableScenario.epsilon);
    }

    @Test
    public void NarShaddaaTakesHansToolkitIntoHandOncePerGameWhenControlling() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("xwing"));
        scn.SkipToLSTurn();
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("toolkit"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take Han's Toolkit into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("toolkit"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("toolkit"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Take"));
    }

    @Test
    public void NarShaddaaAddsOneToPowerOfStarshipsPilotedByBountyHuntersHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("boba"));
        int power = scn.GetPower(scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("tie"));
        assertEquals(power + 1, scn.GetPower(scn.GetDSCard("tie")));
    }

    @Test
    public void NarShaddaaLetsStarshipsMoveFromNalHuttaAsReact() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("hutta"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("xwing"), scn.GetDSCard("tie2"));
        scn.MoveCardsToLocation(scn.GetDSCard("hutta"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("boba"));
        scn.DSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("card"));
        assertTrue(scn.DSActionAvailable("react"));
    }
}
