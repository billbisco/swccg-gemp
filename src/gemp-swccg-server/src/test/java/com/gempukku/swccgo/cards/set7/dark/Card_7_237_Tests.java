package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Rebel Base Occupation */
public class Card_7_237_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yavin", "1_135"); // Yavin 4
                    put("ruins", "1_136"); // Yavin 4: Docking Bay
                    put("warroom", "1_139"); // Yavin 4: Massassi War Room
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("t1", "1_194"); // Stormtrooper
                    put("t2", "1_194"); // Stormtrooper
                    put("jungle", "1_298"); // Yavin 4: Jungle
                    put("card", "7_237"); // Rebel Base Occupation
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RebelBaseOccupationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Rebel Base Occupation", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private VirtualTableScenario GetYavin(boolean bothSites) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("ruins"));
        scn.MoveLocationToTable(scn.GetDSCard("jungle"));
        scn.MoveCardsToLocation(scn.GetLSCard("ruins"), scn.GetDSCard("t1"));
        if (bothSites)
            scn.MoveCardsToLocation(scn.GetDSCard("jungle"), scn.GetDSCard("t2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void RebelBaseOccupationDeploysOnlyIfYouOccupyTwoRelatedBattlegroundSites() {
        var one = GetYavin(false);
        one.SkipToPhase(Phase.DEPLOY);
        assertFalse(one.DSDeployAvailable(one.GetDSCard("card")));
        var two = GetYavin(true);
        two.SkipToPhase(Phase.DEPLOY);
        two.DSDeployCard(two.GetDSCard("card"));
        two.DSChooseCard(two.GetLSCard("yavin"));
        two.PassAllResponses();
        assertTrue(two.IsAttachedTo(two.GetLSCard("yavin"), two.GetDSCard("card")));
    }

    @Test
    public void RebelBaseOccupationOpponentLosesOneForceForEachSiteDuringEachOfYourControlPhases() {
        var scn = GetYavin(true);
        scn.AttachCardsTo(scn.GetLSCard("yavin"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        int life = scn.GetLSLifeForceRemaining();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 2, scn.GetLSLifeForceRemaining());
        assertFalse(scn.AwaitingLSForceLossPayment());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void RebelBaseOccupationIsCanceledIfOpponentControlsTheSystem() {
        var scn = GetYavin(true);
        scn.AttachCardsTo(scn.GetLSCard("yavin"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.GetDSCard("card").getZone().isInPlay());
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.LSPass();
        scn.DSChooseAction("Cancel");
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("card").getZone().isInPlay());
    }
}
