package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_9_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tycho", "9_30");
                    put("green", "9_72");
                    put("xwing", "2_72");
                    put("corvette", "1_140");
                    put("tatooine", "1_127");
                    put("ywing", "1_147");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TychoCelchuStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tycho").getBlueprint();

        assertEquals("Tycho Celchu", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.DEATH_STAR_II);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.ROGUE_SQUADRON);
            add(Keyword.GREEN_SQUADRON);
        }});
    }

    @Test
    public void TychoCelchuDeploysMinusTwoOnlyAboardGreenSquadronThree() {
        for (String starship : new String[]{"green", "xwing"}) {
            var scn = GetScenario();
            var tycho = scn.GetLSCard("tycho");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard(starship));
            scn.MoveCardsToLSHand(tycho);
            scn.EnsureLSForcePile(5);
            scn.SkipToLSTurn(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(tycho, scn.GetLSCard(starship));
            assertTrue(scn.IsAboardAsPilot(scn.GetLSCard(starship), tycho));
            assertEquals(force - (starship.equals("green") ? 1 : 3), scn.GetLSForcePileCount());
        }
    }

    /** Tycho piloting the starship in a battle at Tatooine. */
    private VirtualTableScenario BattleWithTychoPiloting(String starship) {
        var scn = GetScenario();
        var system = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard(starship), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard(starship), scn.GetLSCard("tycho"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void TychoCelchuAddsThreeToPowerOfStarfighterOnly() {
        var starfighter = BattleWithTychoPiloting("ywing");
        assertEquals(5, starfighter.game().getModifiersQuerying().getPower(starfighter.gameState(), starfighter.GetLSCard("ywing")), starfighter.epsilon);
        var capital = BattleWithTychoPiloting("corvette");
        assertEquals(5, capital.game().getModifiersQuerying().getPower(capital.gameState(), capital.GetLSCard("corvette")), capital.epsilon);
    }

    @Test
    public void TychoCelchuDrawsBattleDestinyWhenPilotingGreenSquadronThreeOrXWing() {
        assertEquals(1, BattleWithTychoPiloting("green").GetLSBattleDestinyCount());
        assertEquals(1, BattleWithTychoPiloting("xwing").GetLSBattleDestinyCount());
        assertEquals(0, BattleWithTychoPiloting("ywing").GetLSBattleDestinyCount());
    }
}
