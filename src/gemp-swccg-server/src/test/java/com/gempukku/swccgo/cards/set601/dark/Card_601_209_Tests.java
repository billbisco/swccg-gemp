package com.gempukku.swccgo.cards.set601.dark;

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

/** Hound's Tooth */
public class Card_601_209_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kessel", "1_126"); // Kessel
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "601_209"); // Hound's Tooth
                    put("bossk", "4_92"); // Bossk
                    put("fett", "5_91"); // Boba Fett
                    put("pilot", "1_180"); // Imperial Pilot
                    put("response", "9_121"); // Combat Response
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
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
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_2);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertEquals(1, card.getPilotCapacity());
        assertEquals(6, card.getPassengerCapacity());
        assertEquals(1, card.getVehicleCapacity());
        assertTrue(card.isDeploysLikeStarfighter());
        assertTrue(card.isMovesLikeStarfighter());
    }

    @Test
    public void HoundsToothMayAddAlienPilotOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("fett"), scn.GetDSCard("pilot"));
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("pilot"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(scn.GetDSCard("card"), scn.GetDSCard("pilot")));
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("fett"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("fett")));
    }

    private int GetBattleDestinyWithPilot(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard(pilot));
        assertEquals(pilot.equals("bossk") ? 4 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void HoundsToothAddsOneBattleDestinyAndIsImmuneToAttritionLessThanFourWhileBosskPiloting() {
        assertEquals(1, GetBattleDestinyWithPilot("bossk"));
        assertEquals(0, GetBattleDestinyWithPilot("fett"));
    }

    @Test

    public void HoundsToothDeploysWithMatchingPilotUsingCombatResponse() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("response"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("bossk"));
        scn.DSUseCardAction(scn.GetDSCard("response"), "Reveal");
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("bossk"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("kessel"), scn.GetDSCard("card"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("bossk")));
    }
}
