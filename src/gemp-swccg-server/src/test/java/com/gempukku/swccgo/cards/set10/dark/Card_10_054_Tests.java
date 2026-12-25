package com.gempukku.swccgo.cards.set10.dark;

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

/** Virago */
public class Card_10_054_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "10_54"); // Virago
                    put("xizor", "10_45"); // Prince Xizor
                    put("pilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ViragoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Virago", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REFLECTIONS_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ViragoPermanentPilotProvidesAbilityOneAndNoDestinyOrImmunityWithoutXizor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), scn.GetDSCard("card")));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(0, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.DS, false, false));
    }
    @Test
    public void ViragoXizorDeploysAboardForThreeLessAndSuspendsPermanentPilot() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("xizor"), scn.GetDSCard("pilot"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("pilot")) && scn.DSCardActionAvailable(scn.GetDSCard("pilot"), "Virago"));
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("xizor"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("xizor")));
        assertEquals(force - (4 - 3), scn.GetDSForcePileCount());
        assertEquals(3, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
        assertEquals(4 + 2, scn.GetPower(scn.GetDSCard("card")));
    }
    @Test
    public void ViragoAddsOneBattleDestinyAndImmunityToAttritionLessThanFiveWhenXizorPiloting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("xizor"));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.DS, false, false));
    }
}
