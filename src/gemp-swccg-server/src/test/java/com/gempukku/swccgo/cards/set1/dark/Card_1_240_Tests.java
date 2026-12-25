package com.gempukku.swccgo.cards.set1.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Dark Jedi Presence */
public class Card_1_240_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("t1", "1_194"); // Stormtrooper
                    put("t2", "1_194"); // Stormtrooper
                    put("boba", "5_91"); // Boba Fett
                    put("motti", "1_164"); // Admiral Motti
                    put("card", "1_240"); // Dark Jedi Presence
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DarkJediPresenceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dark Jedi Presence", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario GetBattle(boolean withVader) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("t1"), scn.GetDSCard("t2"), scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        if (withVader)
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    /** Boba Fett is no Imperial, and Vader himself does not battle at double power. */
    @Test
    public void DarkJediPresenceDoublesThePowerOfAllOtherImperials() {
        var scn = GetBattle(true);
        int vader = scn.GetPower(scn.GetDSCard("vader")), boba = scn.GetPower(scn.GetDSCard("boba")), trooper = scn.GetPower(scn.GetDSCard("t1"));
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(2 * trooper, scn.GetPower(scn.GetDSCard("t1")));
        assertEquals(2 * trooper, scn.GetPower(scn.GetDSCard("t2")));
        assertEquals(vader, scn.GetPower(scn.GetDSCard("vader")));
        assertEquals(boba, scn.GetPower(scn.GetDSCard("boba")));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void DarkJediPresenceNeedsYourDarkJediInTheBattle() {
        var scn = GetBattle(false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
