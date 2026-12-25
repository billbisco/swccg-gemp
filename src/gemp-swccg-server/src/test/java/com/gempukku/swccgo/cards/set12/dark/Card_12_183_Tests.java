package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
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

/** Maul's Sith Infiltrator (AI) */
public class Card_12_183_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "12_183"); // Maul's Sith Infiltrator
                    put("maul", "11_54"); // Darth Maul
                    put("pilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MaulsSithInfiltratorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Maul's Sith Infiltrator", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(6, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.CORUSCANT);
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MAULS_SITH_INFILTRATOR);
        }});
    }

    @Test
    public void MaulsSithInfiltratorMaulDeploysAboardForThreeLess() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("maul"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("maul"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("capacity slot")) scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetDSCard("card"), scn.GetDSCard("maul")));
        assertEquals(force - (8 - 3), scn.GetDSForcePileCount());
    }

    /** The Infiltrator is at Dantooine, piloted by the given character, in Dark Side's move phase. */
    private VirtualTableScenario GetPiloted(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard(pilot));
        return scn;
    }
    @Test
    public void MaulsSithInfiltratorIsImmuneToAttritionOnlyWhileMaulPiloting() {
        var scn = GetPiloted("maul");
        assertTrue(scn.IsImmuneToAttrition(scn.GetDSCard("card")));
        scn = GetPiloted("pilot");
        assertFalse(scn.IsImmuneToAttrition(scn.GetDSCard("card")));
    }
    @Test
    public void MaulsSithInfiltratorMayNotCloakWithoutMaulPilotingOrOutsideMovePhase() {
        var scn = GetPiloted("pilot");
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Cloak"));
        scn = GetPiloted("maul");
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Cloak"));
    }

    @Test
    public void MaulsSithInfiltratorMayLoseTwoForceToCloakUntilEndOfNextTurn() {
        var scn = GetPiloted("maul");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("falcon")); //Maul resets the total ability of an opponent without ability > 3
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(scn.GetDSStartingLocation()));
        scn.SkipToPhase(Phase.MOVE);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Cloak");
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(scn.GetDSStartingLocation()));
        scn.SkipToDSTurn(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(scn.GetDSStartingLocation()));
    }
}
