package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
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
import static org.junit.Assert.assertTrue;

/** Presence Of The Force */
public class Card_1_227_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "1_227"); // Presence Of The Force
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PresenceOfTheForceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Presence Of The Force", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void PresenceOfTheForceAddsOneIconOfEachSideToAnyLocation() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        int light = scn.GetIconCount(scn.GetDSStartingLocation(), Icon.LIGHT_FORCE);
        int dark = scn.GetIconCount(scn.GetDSStartingLocation(), Icon.DARK_FORCE);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("card")));
        assertEquals(light + 1, scn.GetIconCount(scn.GetDSStartingLocation(), Icon.LIGHT_FORCE));
        assertEquals(dark + 1, scn.GetIconCount(scn.GetDSStartingLocation(), Icon.DARK_FORCE));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(dark + 1, scn.GetForceDrainTotal());
    }
}
