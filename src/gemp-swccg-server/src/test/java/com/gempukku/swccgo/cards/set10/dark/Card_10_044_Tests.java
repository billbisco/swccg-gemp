package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("worse", "1_90");
                }},
                new HashMap<>() {{
                    put("combo", "10_44");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OmmniBoxItsWorseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals("Ommni Box & It's Worse", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OmmniBoxItsWorseUsedShufflesAnyPlayersReserveDeckOrLostPile() {
        var scn = GetScenario();
        //test1: any of the four piles may be chosen
        //test2: the chosen one is shuffled, another is not
        var combo = scn.GetDSCard("combo");

        scn.StartGame();
        scn.MoveCardsToDSHand(combo);
        for (int i = 1; i <= 10; i++) {
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(i));
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(i));
        }
        scn.SkipToPhase(Phase.CONTROL);
        var order = new ArrayList<>(scn.GetLSLostPile());
        var otherOrder = new ArrayList<>(scn.GetDSLostPile());
        scn.DSPlayUsedInterrupt(combo);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetTopOfLSReserveDeck(), scn.GetTopOfDSReserveDeck(), scn.GetTopOfLSLostPile(), scn.GetTopOfDSLostPile())); //test1
        assertEquals(4, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetTopOfLSLostPile());
        scn.PassAllResponses();
        assertEquals(10, scn.GetLSLostPileCount()); //test2
        assertFalse(order.equals(scn.GetLSLostPile()));
        assertEquals(otherOrder, scn.GetDSLostPile());
        assertInZone(Zone.USED_PILE, combo);
    }

    @Test
    public void OmmniBoxItsWorseLostCancelsItCouldBeWorseAndRaisesDamageByForceUsed() {
        var scn = GetScenario();
        var worse = scn.GetLSCard("worse");
        var combo = scn.GetDSCard("combo");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(combo);
        scn.MoveCardsToLSHand(worse);
        scn.LSActivateForceCheat(3);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.DSForceDrainAt(dsLocation);
        scn.PassForceUseResponses();
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        scn.PassResponses("FORCE_LOSS_INITIATED");
        scn.LSPlayCard(worse);
        scn.LSDecided(1);
        scn.PassForceUseResponses();
        int force = scn.GetDSForcePileCount();
        scn.DSPlayLostInterrupt(combo);
        scn.DSDecided(2);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, worse);
        assertEquals(1 + 2, scn.GetForceDrainRemaining());
        for (int i = 0; i < 3; i++) {
            scn.LSPayForceLossFromReserveDeck();
        }
        scn.PassAllResponses();
        assertEquals(3 + 1, scn.GetLSLostPileCount()); // with the canceled Interrupt
        assertTrue(scn.AwaitingLSControlPhaseActions() || scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void OmmniBoxItsWorseLostIncreasesLossByOneIfOpponentJustLostForceFromBattle() {
        var scn = GetScenario();
        //test1: not before Force is lost
        //test2: one more Force is lost than the battle damage
        var combo = scn.GetDSCard("combo");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(combo);
        scn.MoveCardsToLocation(dsLocation, vader, scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.SkipToDamageSegment(false);
        int damage = scn.GetUnpaidLSBattleDamage();
        assertTrue(damage > 1);
        assertFalse(scn.DSAnyDecisionsAvailable()); //test1
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.DSPlayLostInterrupt(combo);
        scn.PassAllResponses();
        assertEquals(damage, scn.GetUnpaidLSBattleDamage()); //test2
        assertInZone(Zone.LOST_PILE, combo);
    }
}
