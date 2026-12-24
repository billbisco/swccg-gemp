package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Colonel Salm */
public class Card_9_009_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "7_298"); // Imperial Occupation
                put("dantooine", "1_282"); // Dantooine
                put("desert", "7_281"); // Desert
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSChooseCard(scn.GetDSCard("desert"));
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_9"); // Colonel Salm
                    put("ywing", "1_147"); // Y-wing
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("op1", "7_174"); // Dantooine Operative
                    put("op2", "7_174"); // Dantooine Operative
                    put("op3", "7_174"); // Dantooine Operative
                    put("forest", "7_284"); // Forest
                    put("jungle", "7_285"); // Jungle
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ColonelSalmStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Colonel Salm", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.GRAY_SQUADRON);
        }});
    }

    @Test
    public void ColonelSalmAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), xwing);
        assertEquals(3, scn.GetPower(xwing));
        scn.BoardAsPilot(xwing, scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(xwing));
    }

    /** Salm pilots this starship with Luke aboard against a Star Destroyer; the first destiny is 1 and the next is 5. */
    private VirtualTableScenario GetDestinyJustDrawnScenario(String starship) {
        var scn = GetScenario();
        var system = scn.GetDSCard("dantooine");
        var ship = scn.GetLSCard(starship);
        scn.StartGame();
        scn.MoveCardsToLocation(system, ship, scn.GetLSCard("falcon"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(ship, scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(1);
        scn.LSInitiateBattle(system);
        scn.SkipToPowerSegment();
        scn.LSExpectDecision("battle destiny?");
        scn.LSChooseYes();
        for (int i = 0; i < 20 && !MayRedraw(scn) && scn.GetCurrentDecision().getText().contains("ptional responses"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private boolean MayRedraw(VirtualTableScenario scn) {
        return scn.LSDecisionAvailable("ptional responses") && scn.LSCardActionAvailable(scn.GetLSCard("card"));
    }

    @Test
    public void ColonelSalmMayCancelAndRedrawYourBattleDestinyWhenPilotingAYwing() {
        var scn = GetDestinyJustDrawnScenario("ywing");
        scn.LSUseCardAction(scn.GetLSCard("card"));
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("ptional responses"); ++i) {
            assertFalse(MayRedraw(scn)); // once per battle
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    @Test
    public void ColonelSalmMayDeclineToRedraw() {
        var scn = GetDestinyJustDrawnScenario("ywing");
        assertTrue(MayRedraw(scn));
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSTotalDestiny());
    }

    @Test
    public void ColonelSalmMayNotRedrawWhenPilotingAnotherStarship() {
        assertFalse(MayRedraw(GetDestinyJustDrawnScenario("xwing")));
    }

    /** Three Dantooine Operatives control three battleground sites on the Renegade planet; the opponent's next turn starts. */
    private VirtualTableScenario GetOccupationScenario(boolean salmOccupies) {
        var scn = GetScenario();
        scn.StartGame();
        for (var name : new String[]{"forest", "jungle"}) {
            var site = scn.GetDSCard(name);
            for (var placement : scn.gameState().getLocationPlacement(scn.game(), site, null, null)) {
                if (Title.Dantooine.equals(placement.getParentSystem())) {
                    scn.MoveLocationToTable(site, placement);
                    break;
                }
            }
        }
        if (salmOccupies)
            PutSalmAtRenegadeSystem(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("desert"), scn.GetDSCard("op1"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("op2"), scn.GetDSFiller(2));
        scn.MoveCardsToLocation(scn.GetDSCard("jungle"), scn.GetDSCard("op3"), scn.GetDSFiller(3));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private void PutSalmAtRenegadeSystem(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
    }

    @Test
    public void ColonelSalmKeepsImperialOccupationFromFlippingWhileHeOccupiesTheRenegadeSystem() {
        assertTrue(GetOccupationScenario(false).GetDSCard("objective").isFlipped());
        assertFalse(GetOccupationScenario(true).GetDSCard("objective").isFlipped());
    }

    @Test
    public void ColonelSalmFlipsImperialControlWhileHeOccupiesTheRenegadeSystem() {
        var scn = GetOccupationScenario(false);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        PutSalmAtRenegadeSystem(scn);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }
}
