package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** DFS Squadron Starfighter */
public class Card_14_115_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "14_115"); // DFS Squadron Starfighter
                    put("battleship", "12_184"); // Trade Federation Battleship
                    put("cannons", "14_127"); // Droid Starfighter Laser Cannons
                    put("cannons2", "14_127"); // Droid Starfighter Laser Cannons
                    put("naboo", "12_169"); // Naboo
                    put("tatooine", "1_289"); // Tatooine
                    put("second", "14_115"); // DFS Squadron Starfighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DFSSquadronStarfighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("DFS Squadron Starfighter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.THEED_PALACE);
            add(Icon.TRADE_FEDERATION);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DFS_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    @Test
    public void DFSSquadronStarfighterDeploysForOneLessToNabooOrBattleshipsSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("battleship"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, GetDeployCost(scn, scn.GetDSCard("naboo")), scn.epsilon);
        assertEquals(0, GetDeployCost(scn, scn.GetDSStartingLocation()), scn.epsilon);
        assertEquals(1, GetDeployCost(scn, scn.GetDSCard("tatooine")), scn.epsilon);
    }

    private float GetDeployCost(VirtualTableScenario scn, PhysicalCardImpl system) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetDSCard("card"), scn.GetDSCard("card"), system, false, null, false, 0, null, false);
    }
    @Test
    public void DFSSquadronStarfighterDeploysLaserCannonsAboardFromReserveDeckWhileAtSameSystemAsYourBattleship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("battleship"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("cannons"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("cannons"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("card"), scn.GetDSCard("cannons")));
    }
    @Test
    public void DFSSquadronStarfighterMayNotDeployLaserCannonsAwayFromYourBattleship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("battleship"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void DFSSquadronStarfighterDeploysOnlyOneLaserCannonsEachDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("battleship"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("cannons"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("cannons"));
        scn.PassAllResponses();
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("cannons2"));
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "from Reserve Deck"));
    }
}
