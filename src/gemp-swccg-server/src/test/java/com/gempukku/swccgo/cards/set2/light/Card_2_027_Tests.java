package com.gempukku.swccgo.cards.set2.light;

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

public class Card_2_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rectenna", "2_27");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                    put("xwing2", "1_146");
                }},
                new HashMap<>() {{
                    put("star", "1_302");
                    put("star2", "1_302");
                    put("bespin", "5_166");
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
    public void RectennaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rectenna").getBlueprint();

        assertEquals("Rectenna", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RectennaDeploysOnYourStarshipForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("corvette"), scn.GetDSCard("star"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rectenna"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("rectenna"));
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("corvette"))) {
            assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("star")));
            scn.LSChooseCard(scn.GetLSCard("corvette"));
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("corvette"), scn.GetLSCard("rectenna")));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    /** Dark Side initiates a battle at Tatooine; the Rectenna is on a Corellian Corvette there or at Bespin. */
    private VirtualTableScenario Battle(boolean here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing2"), scn.GetDSCard("star"));
        scn.MoveCardsToLocation(here ? scn.GetLSCard("tatooine") : scn.GetDSCard("bespin"), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(scn.GetLSCard("corvette"), scn.GetLSCard("rectenna"));
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing"));
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSCard("tatooine"), "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        return scn;
    }

    @Test
    public void RectennaLetsYouDeployCardAsReactToBattleAtSameSystem() {
        var scn = Battle(true);
        scn.LSUseCardAction(scn.GetLSCard("rectenna"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("xwing")));
    }

    @Test
    public void RectennaDoesNotReactToBattleAtAnotherSystem() {
        var scn = Battle(false);
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("rectenna")));
    }
}
