package com.gempukku.swccgo.cards.set2.dark;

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

/** Undercover (Dark) */
public class Card_2_129_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("spy", "1_177"); // Garindan
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("card", "2_129"); // Undercover
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void UndercoverDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Undercover", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Deploy() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("spy"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("spy"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void UndercoverDarkPutsYourSpyUndercoverAndStopsForceDrainsThere() {
        var scn = Deploy();
        assertTrue(scn.GetDSCard("spy").isUndercover());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("spy"), scn.GetDSCard("card")));
        assertFalse(scn.IsCardActive(scn.GetDSCard("spy")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(scn.GetDSStartingLocation()));
    }

    @Test
    public void UndercoverDarkSpyMayBreakCoverInYourDeployPhase() {
        var scn = Deploy();
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("spy"), "cover"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("spy"), "cover");
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("spy").isUndercover());
        assertFalse(scn.GetDSCard("card").getZone().isInPlay());
    }
}
