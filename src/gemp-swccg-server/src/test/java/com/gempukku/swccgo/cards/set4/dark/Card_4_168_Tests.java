package com.gempukku.swccgo.cards.set4.dark;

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
import static org.junit.Assert.assertTrue;

/** ''Hound's Tooth'' */
public class Card_4_168_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "4_168"); // Hound's Tooth
                    put("bossk", "4_92"); // Bossk
                    put("danz", "2_85"); // Danz Borin
                    put("evax", "2_98"); // Officer Evax
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HoundsToothStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Hound's Tooth", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertEquals(1, card.getPilotCapacity());
        assertEquals(6, card.getPassengerCapacity());
        assertEquals(1, card.getVehicleCapacity());
    }

    @Test
    public void HoundsToothMayBePilotedOnlyBySmugglerOrBountyHunter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("danz"), scn.GetDSCard("evax"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("evax"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(scn.GetDSCard("card"), scn.GetDSCard("evax")));
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("danz"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.DSChooseOption("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("danz")));
    }

    @Test
    public void HoundsToothIsImmuneToAttritionLessThanFourOnlyWhileBosskPiloting() {
        for (String pilot : new String[]{"bossk", "danz"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
            scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard(pilot));
            assertEquals(pilot.equals("bossk") ? 4 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
        }
    }

    @Test
    public void HoundsToothDeploysAndMovesLikeStarfighter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("bossk"));
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseYes();
        scn.DSChooseCard(scn.GetDSCard("bossk"));
        scn.DSChooseCard(scn.GetDSCard("bay"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bay"), scn.GetDSCard("card"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("bossk")));
    }
}
