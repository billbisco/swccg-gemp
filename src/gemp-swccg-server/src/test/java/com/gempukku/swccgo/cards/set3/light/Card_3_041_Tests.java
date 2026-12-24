package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dark Dissension */
public class Card_3_041_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_41"); // Dark Dissension
                    put("yours", "1_21"); // Obi-Wan Kenobi
                    put("xwing", "1_146"); // X-wing
                    put("yavin", "1_135"); // Yavin 4
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("tagge", "1_178"); // General Tagge
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("boba", "105_4"); // Boba Fett
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("collaboration", "1_239"); // Dark Collaboration
                    put("pilot", "1_257"); // Lone Pilot
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DarkDissensionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dark Dissension", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The given characters battle your Obi-Wan, and both players draw one battle destiny. The initial attrition has just been calculated and you hold the Interrupt. */
    private VirtualTableScenario GetAttritionCalculated(String... participants) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("yours"));
        for (String name : participants)
            scn.MoveCardsToLocation(site, scn.GetDSCard(name));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(2);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(true);
        return scn;
    }

    private void DrawDestinies(VirtualTableScenario scn, int... destinies) {
        for (int i = destinies.length; i > 0; --i)
            scn.PrepareLSDestiny(destinies[i - 1]);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassForceUseResponses();
        scn.PassCardPlayResponses();
        for (int i = 0; i < destinies.length; ++i)
            scn.PassDestinyDrawResponses();
    }

    @Test
    public void DarkDissensionSubtractsTwoDestinyFromOpponentsAttritionAndTotalPower() {
        var scn = GetAttritionCalculated("motti", "tagge");
        scn.LSExpectDecision("ttrition");
        int yourPower = scn.GetLSTotalPower();
        int power = scn.GetDSTotalPower();
        int attrition = scn.GetUnpaidLSAttrition();
        int opponentsAttrition = scn.GetUnpaidDSAttrition();
        int force = scn.GetLSForcePileCount();
        assertTrue(attrition >= 3);
        DrawDestinies(scn, 1, 2);
        assertEquals(power - 3, scn.GetDSTotalPower());
        assertEquals(attrition - 3, scn.GetUnpaidLSAttrition());
        assertEquals(yourPower, scn.GetLSTotalPower());
        assertEquals(opponentsAttrition, scn.GetUnpaidDSAttrition());
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void DarkDissensionDoesNotReduceAttritionOrTotalPowerBelowZero() {
        var scn = GetAttritionCalculated("motti", "tagge");
        scn.LSExpectDecision("ttrition");
        DrawDestinies(scn, 7, 6);
        assertEquals(0, scn.GetDSTotalPower());
        assertEquals(0, scn.GetUnpaidLSAttrition());
    }

    /** May you play the Interrupt while the players respond to the initial attrition? */
    private boolean MayBePlayed(VirtualTableScenario scn) {
        if (scn.GetDecidingPlayer().equals(scn.DS))
            scn.DSPass();
        return scn.LSCardPlayAvailable(scn.GetLSCard("card"));
    }

    @Test
    public void DarkDissensionRequiresTwoImperialsOfAbilityGreaterThanTwo() {
        assertFalse(MayBePlayed(GetAttritionCalculated("motti", "trooper", "trooper2")));
        assertFalse(MayBePlayed(GetAttritionCalculated("motti", "boba")));
    }

    @Test
    public void DarkDissensionRequiresTwoForce() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("yours"), scn.GetDSCard("motti"), scn.GetDSCard("tagge"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(2);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(true);
        assertFalse(MayBePlayed(scn));
    }


    /** Your opponent plays the Interrupt and you respond by canceling it. */
    private void CancelPlayed(VirtualTableScenario scn, String name, PhysicalCardImpl... targets) {
        var interrupt = scn.GetDSCard(name);
        scn.DSPlayCard(interrupt);
        for (PhysicalCardImpl target : targets)
            scn.DSChooseCard(target);
        scn.PassForceUseResponses();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, interrupt);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void DarkDissensionCancelsDarkCollaborationAsUsedInterrupt() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("yours"), scn.GetDSCard("motti"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("collaboration"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        CancelPlayed(scn, "collaboration");
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void DarkDissensionCancelsLonePilotAsUsedInterrupt() {
        var scn = GetScenario();
        var system = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("pilot"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        scn.LSPass();
        CancelPlayed(scn, "pilot");
    }
}
