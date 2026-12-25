package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Babu Frik */
public class Card_219_029_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "219_29"); // Babu Frik
                    put("threepio", "1_5"); // C-3PO (See-Threepio)
                    put("rebel", "1_28"); // Rebel Trooper
                    put("rebel2", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BabuFrikStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Babu Frik", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DROIDSMITH);
            add(Keyword.SPICE_RUNNER);
        }});
        assertEquals(Species.ANZELLAN, card.getSpecies());
    }

    /** Babu Frik deploys with C-3PO beneath a Rebel Trooper in Lost Pile, and moves the given card to the top. */
    private VirtualTableScenario DeployAndChoose(String name) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("threepio"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("rebel"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("rebel2"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        PassUntilActionAvailable(scn, scn.LS, scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Search your Lost Pile");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard(name));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void BabuFrikMovesCardToTopOfLostPileAndMayRetrieveItIntoHandIfDroid() {
        var scn = DeployAndChoose("threepio");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("threepio"));
        scn = DeployAndChoose("threepio");
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("threepio"), scn.GetTopOfLSLostPile());
    }

    @Test
    public void BabuFrikMayNotRetrieveCardThatIsNotDroid() {
        var scn = DeployAndChoose("rebel");
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertEquals("1_28", scn.GetTopOfLSLostPile().getBlueprintId(true));
    }

    @Test

    public void BabuFrikCancelsGameTextOfDroidHereForRemainderOfTurnForTwoForceOncePerGame() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("threepio"), scn.GetLSCard("rebel"));
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        assertFalse(scn.GetLSCard("threepio").isGameTextCanceled());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Cancel a droid's game text");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("rebel")));
        scn.LSChooseCard(scn.GetLSCard("threepio"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("threepio").isGameTextCanceled());
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToPhase(Phase.DRAW);
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(scn.DS, scn.GetCurrentPlayer());
        assertFalse(scn.GetLSCard("threepio").isGameTextCanceled());
    }

    /** Passes optional responses until the player may use the given card. */
    private void PassUntilActionAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        while (!(scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
