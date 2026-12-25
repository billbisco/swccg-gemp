package com.gempukku.swccgo.cards.set203.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Agent Kallus */
public class Card_203_022_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "203_22"); // Agent Kallus
                    put("agent", "1263_6"); // Mercenary Shadow Pirate
                    put("vader", "1_168"); // Darth Vader
                    put("evax", "2_98"); // Officer Evax
                    put("black3", "1_300"); // Black 3
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AgentKallusStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Agent Kallus", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void AgentKallusAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("black3"));
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("black3")));
    }

    @Test
    public void AgentKallusTakesOneOfTopTwoCardsIntoHandWhenDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("vader"), scn.GetDSCard("evax"));
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Reveal")); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Reveal");
        scn.PassAllResponses();
        for (int i = 0; i < 4 && !(scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("Choose card to take into hand")); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("vader"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("evax"));
    }

    @Test
    public void AgentKallusAddsBattleDestinyWhileWithISBAgent() {
        for (String friend : new String[]{"agent", "evax"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard(friend), scn.GetLSCard("luke"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(friend.equals("agent") ? 2 : 1, scn.GetDSBattleDestinyCount());
        }
    }
}
