package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ackbar", "218_20"); // Fleet Admiral Gial Ackbar
                    put("transport", "213_58"); // Leia's Resistance Transport
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("yavin", "1_135"); // Yavin 4
                    put("hoth", "3_55"); // Hoth
                }},
                new HashMap<>() {{
                    put("finalizer", "204_54"); // Finalizer, a [First Order] starship
                    put("visage", "9_176"); // Visage
                    put("lateral", "1_222"); // Lateral Damage
                    put("overwhelmed", "7_258"); // Overwhelmed
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FleetAdmiralGialAckbarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ackbar").getBlueprint();
        assertEquals("Fleet Admiral Gial Ackbar", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.MON_CALAMARI, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.PILOT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
        }});
    }

    /** Ackbar aboard the transport at Yavin 4 with this Dark Side starship, and an X-wing at Hoth. */
    private void Place(VirtualTableScenario scn, String darkStarship) {
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveCardsToLocation(yavin, scn.GetLSCard("transport"), scn.GetLSCard("xwing"));
        if (darkStarship != null)
            scn.MoveCardsToLocation(yavin, scn.GetDSCard(darkStarship));
        scn.BoardAsPassenger(scn.GetLSCard("transport"), scn.GetLSCard("ackbar"));
        scn.MoveCardsToLocation(scn.GetLSCard("hoth"), scn.GetLSCard("xwing2"));
    }

    @Test
    public void FleetAdmiralGialAckbarAddsOneToPowerOfYourStarshipsHere() {
        var scn = GetScenario();
        Place(scn, "visage");
        assertEquals(4, scn.GetPower(scn.GetLSCard("xwing")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("xwing2")));
        assertEquals(8, scn.GetPower(scn.GetDSCard("visage")));
    }

    /** The given player initiates a battle at Yavin 4; may Light Side cancel it with Ackbar? */
    private boolean MayCancelBattle(VirtualTableScenario scn, String player, String darkStarship) {
        var yavin = scn.GetLSCard("yavin");
        Place(scn, darkStarship);
        if (player.equals(scn.LS))
            scn.SkipToLSTurn(Phase.CONTROL);
        else
            scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureForcePile(player, 3);
        scn.SkipToPhase(Phase.BATTLE);
        if (player.equals(scn.LS))
            scn.LSUseCardAction(yavin, "Initiate battle");
        else
            scn.DSUseCardAction(yavin, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 3 && !scn.LSAnyDecisionsAvailable(); ++i)
            scn.DSPass();
        return scn.LSCardActionAvailable(scn.GetLSCard("ackbar"), "Cancel battle");
    }

    @Test
    public void FleetAdmiralGialAckbarMayBePlacedOutOfPlayToCancelBattleWithFirstOrderStarship() {
        var scn = GetScenario();
        assertTrue(MayCancelBattle(scn, scn.DS, "finalizer"));
        scn.LSUseCardAction(scn.GetLSCard("ackbar"), "Cancel battle");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("ackbar"));
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void FleetAdmiralGialAckbarDoesNotCancelBattleWithoutFirstOrderStarshipOrYourOwnBattle() {
        var scn = GetScenario();
        assertFalse(MayCancelBattle(scn, scn.DS, "visage"));
        var own = GetScenario();
        assertFalse(MayCancelBattle(own, own.LS, "finalizer"));
    }

    @Test
    public void FleetAdmiralGialAckbarCancelsLateralDamageTargetingStarshipAtSameSystem() {
        var scn = GetScenario();
        var lateral = scn.GetDSCard("lateral");
        var xwing = scn.GetLSCard("xwing");
        Place(scn, null);
        scn.MoveCardsToDSHand(lateral);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(lateral);
        scn.DSChooseCard(scn.GetLSCard("hoth"));
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(xwing))
            scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, lateral);
    }

    @Test
    public void FleetAdmiralGialAckbarDoesNotCancelLateralDamageTargetingStarshipElsewhere() {
        var scn = GetScenario();
        var lateral = scn.GetDSCard("lateral");
        Place(scn, null);
        scn.MoveCardsToDSHand(lateral);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(lateral);
        scn.DSChooseCard(scn.GetLSCard("yavin"));
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetLSCard("xwing2")))
            scn.DSChooseCard(scn.GetLSCard("xwing2"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("yavin"), lateral));
    }

    @Test
    public void FleetAdmiralGialAckbarCancelsOverwhelmedAtSameSystem() {
        var scn = GetScenario();
        var overwhelmed = scn.GetDSCard("overwhelmed");
        Place(scn, "finalizer");
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(overwhelmed);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(overwhelmed);
        scn.DSChooseCard(scn.GetLSCard("yavin"));
        if (scn.DSDecisionAvailable("Target all starships"))
            scn.DSChooseCard(scn.GetLSCard("transport"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, overwhelmed);
        assertAtLocation(scn.GetLSCard("yavin"), scn.GetLSCard("transport"));
    }
}
