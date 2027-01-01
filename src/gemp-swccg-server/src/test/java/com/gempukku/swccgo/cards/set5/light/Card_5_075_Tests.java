package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.Icon;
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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Wookiee Strangle */
public class Card_5_075_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "2_3"); // Chewbacca
                    put("wook", "7_50"); // Wookiee
                    put("card", "5_75"); // Wookiee Strangle
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("droid", "3_90"); // Probe Droid
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WookieeStrangleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Wookiee Strangle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario Play(int lsDestiny, int dsDestiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"), scn.GetDSCard("vader"), scn.GetDSCard("droid"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(lsDestiny);
        scn.PrepareDSDestiny(dsDestiny);
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("droid")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.LSChooseCard(scn.GetLSCard("chewie"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return scn;
    }

    /** Chewbacca has power 6 and ability 2, Darth Vader power 6 and ability 6. */
    @Test
    public void WookieeStrangleTargetIsLostOnlyIfTheWookieesTotalIsHigher() {
        assertInZone(Zone.TOP_OF_LOST_PILE, Play(6, 1).GetDSCard("vader"));
        var tie = Play(5, 1);
        assertAtLocation(tie.GetLSStartingLocation(), tie.GetDSCard("vader"));
    }

    @Test
    public void WookieeStrangleNeedsTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.LSPass();
        scn.DrainLSForcePileTo(1);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
