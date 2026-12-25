package com.gempukku.swccgo.cards.set4.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Zuckuss */
public class Card_4_107o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("jawa", "6_9"); // Chadra-Fan
                    put("wookiee", "7_50"); // Wookiee
                    put("leesub", "1_16"); // Leesub Sirln
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "4_107o");
                    put("black2", "1_299"); // Black 2
                    put("walker", "3_157"); // Blizzard Walker
                    put("tatooine", "1_289"); // Tatooine
                    put("camp", "1_292"); // Jawa Camp
                    put("stormtrooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void ZuckussPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Zuckuss", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.DAGOBAH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.SCOUT);
        }});
        assertEquals(Species.GAND, card.getSpecies());
    }

    @Test
    public void ZuckussPrintedAddsTwoToPowerOfStarshipHePilotsButNotOfVehicle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("black2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("black2")));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("card"));
        assertEquals(6, scn.GetPower(scn.GetDSCard("walker")));
    }

    @Test
    public void ZuckussPrintedMayMoveForFreeAsReact() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.LSPass();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()))
    scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("card")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void ZuckussPrintedUsesOneForceOncePerBattleToMakeAlienOfAbilityLessThanThreeForfeitZeroForRemainderOfTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("wookiee"), scn.GetLSCard("jawa"), scn.GetLSCard("leesub"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "forfeit");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("wookiee"), scn.GetLSCard("jawa")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("leesub")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("trooper")));
        scn.DSChooseCard(scn.GetLSCard("wookiee"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("wookiee")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void ZuckussPrintedIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
    }
}
