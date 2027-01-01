package com.gempukku.swccgo.cards.set213.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Executor: Control Station */
public class Card_213_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "213_24"); // Control Station
                    put("executor", "4_167"); // Executor
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("tatooine", "12_175"); // Tatooine
                    put("fondor", "7_283"); // Fondor
                    put("boba", "7_167"); // Boba Fett
                }},
                20, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ExecutorControlStationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Executor: Control Station", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP_SITE);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetForceUsedToDeployExecutor(String character, String system) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("fondor"));
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard(character));
        scn.MoveCardsToDSHand(scn.GetDSCard("executor"));
        scn.DSActivateForceCheat(18);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("executor"));
        scn.DSChooseCard(scn.GetDSCard(system));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(system), scn.GetDSCard("executor"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void ExecutorControlStationDagobahExecutorIsDeployMinusSevenExceptToFondorWhileYourImperialHere() {
        assertEquals(GetForceUsedToDeployExecutor("boba", "tatooine") - 7, GetForceUsedToDeployExecutor("trooper", "tatooine"));
        assertEquals(GetForceUsedToDeployExecutor("boba", "fondor"), GetForceUsedToDeployExecutor("trooper", "fondor"));
    }

    @Test
    public void ExecutorControlStationLightSideForceDrainIsMinusOneHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        assertEquals(2 - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), VirtualTableScenario.LS), scn.epsilon);
    }

    private int GetLSBattleDestinyCount(String initiator) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(initiator, scn.GetDSCard("card"));
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void ExecutorControlStationLightSideAddsOneBattleDestinyIfItInitiatesBattleHere() {
        assertEquals(1 + 1, GetLSBattleDestinyCount(VirtualTableScenario.LS));
        assertEquals(1, GetLSBattleDestinyCount(VirtualTableScenario.DS));
    }
}
