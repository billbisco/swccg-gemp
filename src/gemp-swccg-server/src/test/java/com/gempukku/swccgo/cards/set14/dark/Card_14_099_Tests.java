package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Open Fire! */
public class Card_14_099_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "14_99");
                    put("aat", "14_121");
                    put("pilot", "14_74");
                    put("cannon", "14_126");
                    put("walker", "3_156");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OpenFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Open Fire!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OpenFireDeploysOnYourAAT() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aat"), scn.GetDSCard("walker"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("walker")));
        scn.DSChooseCard(scn.GetDSCard("aat"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("aat"), scn.GetDSCard("card")));
    }

    @Test
    public void OpenFireFiresLaserCannonForThreeForceOncePerControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aat"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("aat"), scn.GetDSCard("pilot"));
        scn.AttachCardsTo(scn.GetDSCard("aat"), scn.GetDSCard("cannon"), scn.GetDSCard("card"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(3);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void OpenFireNeedsThreeForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aat"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("aat"), scn.GetDSCard("pilot"));
        scn.AttachCardsTo(scn.GetDSCard("aat"), scn.GetDSCard("cannon"), scn.GetDSCard("card"));
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(2);
        scn.LSDecided(2);
        scn.PassActivateActions();
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(2, scn.GetDSForcePileCount());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void OpenFireMakesTargetedCharacterLost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aat"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("aat"), scn.GetDSCard("pilot"));
        scn.AttachCardsTo(scn.GetDSCard("aat"), scn.GetDSCard("cannon"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
    }
}
