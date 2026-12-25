package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Cardo */
public class Card_225_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DefaultLSGroundLocation);
    }

    protected VirtualTableScenario GetScenario(StartingSetup lightSideStart) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("ship", "1_302"); // Imperial-Class Star Destroyer
                    put("kessel", "1_288"); // Kessel
                    put("card", "225_14"); // Cardo
                }},
                20, 20,
                lightSideStart,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CardoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Cardo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_VII);
            add(Icon.FIRST_ORDER);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_25);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.KNIGHT_OF_REN);
        }});
    }
    private VirtualTableScenario FireAt(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard(target));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void CardoAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("ship"));
        int power = scn.GetPower(scn.GetDSCard("ship"));
        scn.BoardAsPilot(scn.GetDSCard("ship"), scn.GetDSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("ship")));
    }

    /** Light Side starts with an [Episode VII] objective. */
    private static final StartingSetup EPISODE_VII_OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                    put("objective", "211_36"); // The Galaxy May Need A Legend
                    put("saddle", "210_1"); // Ahch-To: Saddle
                    put("niima", "204_27"); // Jakku: Niima Outpost Shipyard
                }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    @Test
    public void CardoHitsTargetAndMakesItsForfeitZeroIfDestinyPlusOneIsMoreThanDefenseValue() {
        var scn = FireAt("luke", 4);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("luke")));
        scn = FireAt("luke", 3);
        assertFalse(scn.GetLSCard("luke").isHit());
        assertTrue(scn.GetForfeit(scn.GetLSCard("luke")) > 0);
    }
    private int BattleDestinies(boolean objective) {
        var scn = objective ? GetScenario(EPISODE_VII_OBJECTIVE) : GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        return scn.GetDSBattleDestinyCount();
    }
    @Test
    public void CardoDrawsBattleDestinyOnlyWhileEpisodeSevenObjectiveOnTable() {
        assertEquals(1, BattleDestinies(true));
        assertEquals(0, BattleDestinies(false));
    }
}
