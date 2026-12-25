package com.gempukku.swccgo.cards.set8.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Biker Scout Trooper */
public class Card_8_092_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("forest", "8_74"); // Endor: Great Forest
                }},
                new HashMap<>() {{
                    put("bike", "8_169"); // Speeder Bike
                    put("bike2", "8_169"); // Speeder Bike
                    put("tie", "1_304"); // TIE Fighter
                    put("card", "8_92"); // Biker Scout Trooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BikerScoutTrooperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Biker Scout Trooper", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BIKER_SCOUT);
        }});
    }

    @Test
    public void BikerScoutTrooperIsPowerMinusOneAwayFromForestJungleAndEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        var scout = scn.GetDSCard("card");
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scout);
        assertEquals(1, scn.GetPower(scout));
        assertEquals(2, scn.GetForfeit(scout));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout);
        assertEquals(0, scn.GetPower(scout));
    }

    @Test
    public void BikerScoutTrooperAddsThreeToASpeederBikeAndIsForfeitPlusTwoAboard() {
        var scn = GetScenario();
        scn.StartGame();
        var bike = scn.GetDSCard("bike");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bike);
        scn.BoardAsPilot(bike, scn.GetDSCard("card"));
        assertEquals(4, scn.GetPower(bike));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("card")));
    }

    @Test
    public void BikerScoutTrooperDeploysASpeederBikeToTheSameSiteOnceInEachOfYourDeployPhases() {
        var scn = GetScenario();
        scn.StartGame();
        var scout = scn.GetDSCard("card");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        scn.DSUseCardAction(scout);
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("bike"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scout, "Reserve Deck"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(scout, "Reserve Deck"));
    }
}
