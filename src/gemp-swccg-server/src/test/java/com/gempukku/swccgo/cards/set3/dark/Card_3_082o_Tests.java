package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Admiral Ozzel */
public class Card_3_082o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("scout", "3_16"); // Rebel Scout
                }},
                new HashMap<>() {{
                    put("card", "3_82o");
                    put("black2", "1_299"); // Black 2
                    put("walker", "3_157"); // Blizzard Walker
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tatooine", "1_289"); // Tatooine
                    put("raithal", "4_164"); // Raithal
                    put("vader", "1_168"); // Darth Vader
                    put("camp", "1_292"); // Jawa Camp
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void AdmiralOzzelPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Admiral Ozzel", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(0, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
            add(Keyword.DEATH_SQUADRON);
        }});
    }

    @Test
    public void AdmiralOzzelPrintedAddsTwoToPowerOfStarshipHePilotsButNotOfVehicle() {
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

    private int GetForceUsedToDeployDestroyer(String system) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("raithal"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("black2"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("destroyer"));
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("destroyer"), scn.GetDSCard(system));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void AdmiralOzzelPrintedYourCapitalStarshipsDeployForOneLessToSameSystem() {
        assertEquals(8 - 1, GetForceUsedToDeployDestroyer("tatooine"));
        assertEquals(8, GetForceUsedToDeployDestroyer("raithal"));
    }

    private Zone GetZoneAfterOpponentReactsHere(boolean vaderOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetLSCard("scout"));
        if (vaderOnTable)
    scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        if (!scn.LSAnyDecisionsAvailable())
    scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("scout"));
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()))
    scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("scout"));
        return scn.GetDSCard("card").getZone();
    }

    @Test
    public void AdmiralOzzelPrintedIsLostIfVaderOnTableAndOpponentReactsToSameLocation() {
        assertEquals(Zone.TOP_OF_LOST_PILE, GetZoneAfterOpponentReactsHere(true));
        assertEquals(Zone.AT_LOCATION, GetZoneAfterOpponentReactsHere(false));
    }
}
