package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Medium Bulk Freighter */
public class Card_7_144_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_144"); // Medium Bulk Freighter
                    put("corvette", "1_140"); // Corellian Corvette
                    put("bay", "1_129"); // Docking Bay 94
                    put("quad", "1_159"); // Quad Laser Cannon
                    put("tatooine", "1_127"); // Tatooine
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MediumBulkFreighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Medium Bulk Freighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertEquals(2, card.getPilotCapacity());
        assertEquals(6, card.getPassengerCapacity());
        assertEquals(1, card.getVehicleCapacity());
    }

    @Test
    public void MediumBulkFreighterDeploysLikeStarfighter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("corvette"));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("tatooine"), scn.GetLSCard("bay")));
        scn.LSChooseCard(scn.GetLSCard("bay"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("bay"), scn.GetLSCard("card"));
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("corvette"));
        if (scn.LSDecisionAvailable("Choose where"))
    assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("bay")));
    }

    @Test
    public void MediumBulkFreighterQuadLaserCannonMayDeployAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("quad"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("quad"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("card"), scn.GetLSCard("quad")));
    }

    @Test
    public void MediumBulkFreighterPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"));
        assertEquals(1, scn.GetLSAbilityAtLocation(scn.GetLSCard("tatooine")));
    }
}
