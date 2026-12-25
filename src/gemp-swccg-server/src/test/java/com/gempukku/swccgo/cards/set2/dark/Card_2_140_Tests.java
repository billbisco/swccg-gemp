package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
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

/** Stunning Leader */
public class Card_2_140_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("dodonna", "1_10"); // General Dodonna
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("t", "1_194"); // Stormtrooper
                    put("motti", "1_164"); // Admiral Motti
                    put("t2", "1_194"); // Stormtrooper
                    put("officer", "2_91"); // Imperial Commander
                    put("card", "2_140"); // Stunning Leader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void StunningLeaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Stunning Leader", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario Initiate(boolean interior) {
        var scn = GetScenario();
        scn.StartGame();
        var site = interior ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"), scn.GetDSCard("t"), scn.GetDSCard("officer"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(site);
        return scn;
    }

    /** Both players' characters of ability more than two and leaders are out; the troopers fight on. */
    @Test
    public void StunningLeaderExcludesAbilityMoreThanTwoAndLeadersOnBothSides() {
        var scn = Initiate(true);
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("officer")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("trooper"), scn.GetDSCard("t")));
        // One who arrives later is excluded too
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("motti"), scn.GetDSCard("t2"));
        scn.DSPass();
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("motti")));
    }

    @Test
    public void StunningLeaderIsForInteriorSitesOnly() {
        var scn = Initiate(false);
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetDSCard("card")));
    }
}
