package com.gempukku.swccgo.cards.set7.light;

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

/** Rapid Fire */
public class Card_7_100_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                    put("quad", "1_159"); // Quad Laser Cannon
                    put("quad2", "1_159"); // Quad Laser Cannon
                    put("blaster", "1_152"); // Blaster
                    put("torp", "1_158"); // Proton Torpedoes
                    put("card", "7_100"); // Rapid Fire
                }},
                new HashMap<>() {{
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RapidFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Rapid Fire", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario GetBattleJustInitiated(boolean weaponInHand) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetLSCard("falcon"), scn.GetDSCard("isd"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("blaster"));
        if (weaponInHand)
            scn.MoveCardsToLSHand(scn.GetLSCard("quad"), scn.GetLSCard("quad2"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(system);
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void RapidFireDeploysAWeaponFromHandForFree() {
        var scn = GetBattleJustInitiated(true);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "from hand");
        scn.PassAllResponses();
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("blaster")));
        scn.LSChooseCard(scn.GetLSCard("quad"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("falcon"), scn.GetLSCard("quad")));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void RapidFireDeploysAWeaponFromReserveDeckForFree() {
        var scn = GetBattleJustInitiated(false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "from hand"));
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("quad"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("falcon"), scn.GetLSCard("quad")));
        assertEquals(force, scn.GetLSForcePileCount());
    }
}
