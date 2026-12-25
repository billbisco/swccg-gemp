package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_213_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "213_24");
                    put("executor", "4_167");
                    put("trooper", "1_194");
                    put("alien", "1_190");
                    put("tatooine", "1_289");
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ExecutorControlStationStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();
        assertEquals("Executor: Control Station", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.DAGOBAH);
            add(Icon.INTERIOR_SITE);
            add(Icon.STARSHIP_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private float ExecutorDeployCost(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetDSCard("executor"), scn.GetDSCard("executor"),
                scn.GetDSCard("tatooine"), false, null, false, 0, null, false);
    }

    @Test
    public void ExecutorControlStationReducesExecutorsDeployCostBySevenOnlyWhileYourImperialIsHere() {
        var scn = GetScenario();
        var station = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(station);
        float cost = ExecutorDeployCost(scn);
        scn.MoveCardsToLocation(station, scn.GetDSCard("alien"));
        assertEquals(cost, ExecutorDeployCost(scn), scn.epsilon);
        scn.MoveCardsToLocation(station, scn.GetDSCard("trooper"));
        assertEquals(cost - 7, ExecutorDeployCost(scn), scn.epsilon);
        scn.GetDSCard("trooper").setOwner(scn.LS);
        assertEquals(cost, ExecutorDeployCost(scn), scn.epsilon);
    }

    @Test
    public void ExecutorControlStationReducesLightSideForceDrainAndAddsOneBattleDestinyWhenLightSideInitiates() {
        var scn = GetScenario();
        var station = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(station);
        scn.MoveCardsToLocation(station, scn.GetLSCard("luke"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), station, scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(station, scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSInitiateBattle(station);
        scn.PassAllResponses();
        assertEquals(2, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false));
    }
}
