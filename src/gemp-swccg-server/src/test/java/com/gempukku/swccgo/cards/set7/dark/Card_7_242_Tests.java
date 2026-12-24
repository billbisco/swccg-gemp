package com.gempukku.swccgo.cards.set7.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Strategic Reserves */
public class Card_7_242_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("alterLS", "1_71"); // Alter
                }},
                new HashMap<>() {{
                    put("card", "7_242"); // Strategic Reserves
                    put("imperial", "1_194"); // Stormtrooper
                    put("imperial2", "1_194"); // Stormtrooper
                    put("unique", "1_179"); // Grand Moff Tarkin
                    put("other", "6_91"); // Abyssin
                    put("vader", "1_168"); // Darth Vader
                    put("alterDS", "1_234"); // Alter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void StrategicReservesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Strategic Reserves", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side drains at both sites with one character at each; Strategic Reserves is on table and your hand holds these cards. */
    private VirtualTableScenario GetDrainScenario(PhysicalCardImpl[] hand, VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(5));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(6));
        scn.MoveCardsToDSHand(hand);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void StrategicReservesCancelsAForceDrainByPlacingANonUniqueImperialHere() {
        var scn = GetScenario();
        var imperial = scn.GetDSCard("imperial");
        GetDrainScenario(new PhysicalCardImpl[]{imperial, scn.GetDSCard("imperial2"), scn.GetDSCard("unique"), scn.GetDSCard("other")}, scn);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Cancel Force drain");
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("unique")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("other")));
        scn.DSChooseCard(imperial);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost, scn.GetDSLostPileCount());
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), imperial));
    }

    @Test
    public void StrategicReservesCancelsOnlyOneForceDrainPerTurn() {
        var scn = GetScenario();
        GetDrainScenario(new PhysicalCardImpl[]{scn.GetDSCard("imperial"), scn.GetDSCard("imperial2")}, scn);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Cancel Force drain");
        scn.DSChooseCard(scn.GetDSCard("imperial"));
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        scn.DSExpectDecision("FORCE_DRAIN_INITIATED");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void StrategicReservesCancelingAForceDrainIsOptional() {
        var scn = GetScenario();
        GetDrainScenario(new PhysicalCardImpl[]{scn.GetDSCard("imperial")}, scn);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Cancel Force drain"));
        scn.DSDecline();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertInZone(Zone.HAND, scn.GetDSCard("imperial"));
    }

    @Test
    public void StrategicReservesMayNotCancelAForceDrainWithoutANonUniqueImperialInHand() {
        var scn = GetScenario();
        GetDrainScenario(new PhysicalCardImpl[]{scn.GetDSCard("unique"), scn.GetDSCard("other")}, scn);
        scn.DSExpectDecision("FORCE_DRAIN_INITIATED");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void StrategicReservesImperialsDeployFromHereAsIfFromHand() {
        var scn = GetScenario();
        var imperial = scn.GetDSCard("imperial");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.StackCardsOn(scn.GetDSCard("card"), imperial);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(imperial);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), imperial);
        assertEquals(1, force - scn.GetDSForcePileCount());
    }

    /** This player cancels Strategic Reserves with Alter while two cards are here. */
    private VirtualTableScenario GetAlterScenario(boolean byOpponent) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.StackCardsOn(scn.GetDSCard("card"), scn.GetDSCard("imperial"), scn.GetDSCard("imperial2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        var alter = byOpponent ? scn.GetLSCard("alterLS") : scn.GetDSCard("alterDS");
        scn.MoveCardsToHand(alter);
        scn.PrepareLSDestiny(1);
        scn.PrepareDSDestiny(1);
        if (byOpponent) {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(1);
            scn.LSPlayCard(alter);
            scn.LSChooseCard(scn.GetDSCard("card"));
            scn.LSChooseCard(scn.GetLSCard("luke"));
        }
        else {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.PrepareDSDestiny(1);
            scn.DSPlayCard(alter);
            scn.DSChooseCard(scn.GetDSCard("card"));
            scn.DSChooseCard(scn.GetDSCard("vader"));
        }
        return scn;
    }

    private void PassUntilDeployingForFreeIsOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void StrategicReservesImperialsHereMayDeployForFreeIfCanceledByOpponent() {
        var scn = GetAlterScenario(true);
        PassUntilDeployingForFreeIsOffered(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("imperial"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.DSDecline();
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("imperial"));
        assertEquals(force, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"), scn.GetDSCard("imperial2"));
    }

    @Test
    public void StrategicReservesImperialsHereMayNotDeployForFreeIfCanceledByYou() {
        var scn = GetAlterScenario(false);
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("imperial"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"), scn.GetDSCard("imperial"), scn.GetDSCard("imperial2"));
    }
}
