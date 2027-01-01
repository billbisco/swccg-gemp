package com.gempukku.swccgo.cards.set109.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Z-95 Bespin Defense Fighter */
public class Card_109_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "109_5"); // Z-95 Bespin Defense Fighter
                    put("raider", "112_5"); // Palace Raider
                    put("luke", "1_19"); // Luke Skywalker
                    put("carrier", "7_144"); // Medium Bulk Freighter
                }},
                new HashMap<>() {{
                    put("bespin", "5_164"); // Bespin
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Z95BespinDefenseFighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Z-95 Bespin Defense Fighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void Z95BespinDefenseFighterPermanentPilotAddsOneToPowerAndPowerIsTwoMoreAtBespin() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(2 + 1, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(1, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation()));
        scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetLSCard("card"));
        assertEquals(2 + 1 + 2, scn.GetPower(scn.GetLSCard("card")));
    }

    @Test
    public void Z95BespinDefenseFighterAlienPilotSuspendsPermanentPilot() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("raider"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("luke")));
        scn.LSDeployCard(scn.GetLSCard("raider"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("raider")));
        assertEquals(2 + 2, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation()));
    }
}
