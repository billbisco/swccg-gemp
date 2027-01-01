package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** DFS Squadron Starfighter (printed) */
public class Card_14_115o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "14_115o"); // ?
                    put("battleship", "12_184"); // Trade Federation Battleship
                    put("naboo", "12_169"); // Naboo
                    put("tatooine", "1_289"); // Tatooine
                    put("cannons", "14_127"); // Droid Starfighter Laser Cannons
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DFSSquadronStarfighterPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("DFS Squadron Starfighter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.TRADE_FEDERATION);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DFS_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.DROID_STARFIGHTER);
        }});
    }
    /** Dark Side deploys the starfighter to Naboo or Tatooine; returns the Force used. */
    private int GetForceUsed(boolean toNaboo, boolean battleshipThere) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        if (battleshipThere) scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("battleship"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), toNaboo ? scn.GetDSCard("naboo") : scn.GetDSCard("tatooine"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void DFSSquadronStarfighterPrintedDeploysForOneLessToNabooOrSystemWithOwnBattleship() {
        assertEquals(0, GetForceUsed(true, false));
        assertEquals(0, GetForceUsed(false, true));
        assertEquals(1, GetForceUsed(false, false));
    }

    @Test
    public void DFSSquadronStarfighterPrintedDeploysLaserCannonsAboardFromReserveDeckOnlyWithOwnBattleshipHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("card"), scn.GetDSCard("battleship"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("cannons"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("cannons"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("card"), scn.GetDSCard("cannons")));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("battleship"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Deploy card from Reserve Deck"));
    }
}
