package com.gempukku.swccgo.cards.set3.dark;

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

/** Furry Fury */
public class Card_3_125_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("chewie", "2_3"); // Chewbacca
                    put("luke", "1_19"); // Luke Skywalker
                    put("roar", "2_58"); // Wookiee Roar
                    put("back", "1_83"); // Han's Back
                    put("debt", "6_70"); // Life Debt
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("card", "3_125"); // Furry Fury
                    put("yours", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FurryFuryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Furry Fury", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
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

    /** You battle the given characters with Vader, and both players draw one battle destiny. The initial attrition has just been calculated and you hold the Interrupt. */
    private VirtualTableScenario GetAttritionCalculated(String... participants) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("yours"));
        for (String name : participants)
            scn.MoveCardsToLocation(site, scn.GetLSCard(name));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.LSActivateForceCheat(0);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(2);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(true);
        return scn;
    }

    private void DrawDestinies(VirtualTableScenario scn, int... destinies) {
        for (int i = destinies.length; i > 0; --i)
            scn.PrepareDSDestiny(destinies[i - 1]);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassForceUseResponses();
        scn.PassCardPlayResponses();
        for (int i = 0; i < destinies.length; ++i)
            scn.PassDestinyDrawResponses();
    }

    @Test
    public void FurryFurySubtractsTwoDestinyFromOpponentsAttritionAndTotalPower() {
        var scn = GetAttritionCalculated("han", "chewie");
        scn.LSPass();
        int yourPower = scn.GetDSTotalPower();
        int power = scn.GetLSTotalPower();
        int attrition = scn.GetUnpaidDSAttrition();
        int opponentsAttrition = scn.GetUnpaidLSAttrition();
        int force = scn.GetDSForcePileCount();
        assertTrue(attrition >= 2);
        DrawDestinies(scn, 1, 1);
        assertEquals(power - 2, scn.GetLSTotalPower());
        assertEquals(attrition - 2, scn.GetUnpaidDSAttrition());
        assertEquals(yourPower, scn.GetDSTotalPower());
        assertEquals(opponentsAttrition, scn.GetUnpaidLSAttrition());
        assertEquals(force - 0, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void FurryFuryDoesNotReduceAttritionOrTotalPowerBelowZero() {
        var scn = GetAttritionCalculated("han", "chewie");
        scn.LSPass();
        DrawDestinies(scn, 7, 6);
        assertEquals(0, scn.GetLSTotalPower());
        assertEquals(0, scn.GetUnpaidDSAttrition());
    }

    /** May you play the Interrupt while the players respond to the initial attrition? */
    private boolean MayBePlayed(VirtualTableScenario scn) {
        if (scn.GetDecidingPlayer().equals(scn.LS))
            scn.LSPass();
        return scn.DSCardPlayAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void FurryFuryRequiresBothHanAndChewieInBattle() {
        var scn = GetAttritionCalculated("han", "luke");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"));
        assertFalse(MayBePlayed(scn));
        assertFalse(MayBePlayed(GetAttritionCalculated("luke", "chewie")));
    }


    /** Your opponent plays the Interrupt and you respond by canceling it. */
    private void CancelPlayed(VirtualTableScenario scn, String name, PhysicalCardImpl... targets) {
        var interrupt = scn.GetLSCard(name);
        scn.LSPlayCard(interrupt);
        for (PhysicalCardImpl target : targets)
            scn.LSChooseCard(target);
        scn.PassForceUseResponses();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, interrupt);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    private void CancelPlayedInControlPhase(String name) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        CancelPlayed(scn, name);
    }

    @Test
    public void FurryFuryCancelsWookieeRoarAsUsedInterrupt() {
        CancelPlayedInControlPhase("roar");
    }

    @Test
    public void FurryFuryCancelsHansBackAsUsedInterrupt() {
        CancelPlayedInControlPhase("back");
    }

    @Test
    public void FurryFuryCancelsLifeDebtAsUsedInterrupt() {
        CancelPlayedInControlPhase("debt");
    }
}
