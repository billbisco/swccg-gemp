package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_252_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("worse", "1_90");
                }},
                new HashMap<>() {{
                    put("itsWorse", "1_252");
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
    public void ItsWorseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("itsWorse").getBlueprint();

        assertEquals("It's Worse", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ItsWorseCancelsItCouldBeWorseAndRaisesDamageByForceUsed() {
        var scn = GetScenario();
        var worse = scn.GetLSCard("worse");
        var itsWorse = scn.GetDSCard("itsWorse");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(itsWorse);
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
        scn.DSPlayCard(itsWorse);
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
    public void ItsWorseIncreasesLossByOneIfOpponentJustLostForceFromBattle() {
        var scn = GetScenario();
        //test1: not before Force is lost
        //test2: one more Force is lost than the battle damage
        var itsWorse = scn.GetDSCard("itsWorse");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(itsWorse);
        scn.MoveCardsToLocation(dsLocation, vader, scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.SkipToDamageSegment(false);
        int damage = scn.GetUnpaidLSBattleDamage();
        assertTrue(damage > 1);
        assertFalse(scn.DSAnyDecisionsAvailable()); //test1
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.DSPlayCard(itsWorse);
        scn.PassAllResponses();
        assertEquals(damage, scn.GetUnpaidLSBattleDamage()); //test2
        assertInZone(Zone.LOST_PILE, itsWorse);
    }
}
