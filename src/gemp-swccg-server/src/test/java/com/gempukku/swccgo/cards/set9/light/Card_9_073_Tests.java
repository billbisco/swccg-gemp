package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Green Squadron A-wing */
public class Card_9_073_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_73"); // Green Squadron A-wing
                    put("leader", "9_16"); // Green Leader
                    put("falcon", "1_143"); // Millennium Falcon
                    put("sullust", "9_60"); // Sullust
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("avenger", "4_172"); // TIE Avenger
                    put("ig2000", "4_169"); // IG-2000
                    put("ig88", "4_101"); // IG-88
                    put("pilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GreenSquadronAWingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Green Squadron A-wing", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GREEN_SQUADRON);
        }});
    }

    @Test
    public void GreenSquadronAWingPermanentPilotAddsTwoToPowerAndProvidesAbilityOfTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation()));
    }
    @Test
    public void GreenSquadronAWingDeploysForTwoLessToSullustOrToGreenLeadersSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("sullust"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("leader"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(4 - 2, GetDeployCost(scn, scn.GetLSCard("sullust")), scn.epsilon);
        assertEquals(4 - 2, GetDeployCost(scn, scn.GetDSStartingLocation()), scn.epsilon);
        assertEquals(4, GetDeployCost(scn, scn.GetLSCard("tatooine")), scn.epsilon);
    }

    private float GetDeployCost(VirtualTableScenario scn, PhysicalCardImpl system) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("card"), scn.GetLSCard("card"), system, false, null, false, 0, null, false);
    }

    @Test
    public void GreenSquadronAWingPowerMinusOneWhileOpponentHasStarfighterPresentWithHigherManeuver() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("tie"), scn.GetDSCard("avenger"));
        scn.BoardAsPilot(scn.GetDSCard("avenger"), scn.GetDSCard("pilot"));
        assertEquals(4, scn.GetManeuver(scn.GetDSCard("avenger")));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ig2000"));
        scn.BoardAsPilot(scn.GetDSCard("ig2000"), scn.GetDSCard("ig88"));
        assertEquals(6, scn.GetManeuver(scn.GetDSCard("ig2000")));
        assertEquals(3 + 2 - 1, scn.GetPower(scn.GetLSCard("card")));
    }
}
