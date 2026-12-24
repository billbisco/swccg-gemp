package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("concentration", "11_26");
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("vadersaber", "1_324");
                    put("blaster", "1_317");
                    put("trooper", "1_194");
                    put("circle", "1_271");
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
    public void AJedisConcentrationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("concentration").getBlueprint();

        assertEquals("A Jedi's Concentration", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side battles Luke and Obi-Wan with Vader (lightsaber) and a stormtrooper (blaster). */
    private void Battle(VirtualTableScenario scn, boolean lukeIsArmed) {
        var concentration = scn.GetLSCard("concentration");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var obiwan = scn.GetLSCard("obiwan");
        var vader = scn.GetDSCard("vader");
        var vadersaber = scn.GetDSCard("vadersaber");
        var blaster = scn.GetDSCard("blaster");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, obiwan, vader, trooper);
        scn.AttachCardsTo(vader, vadersaber);
        scn.AttachCardsTo(trooper, blaster);
        if (lukeIsArmed) scn.AttachCardsTo(luke, saber);
        else scn.MoveCardsToLSHand(saber);
        scn.MoveCardsToLSHand(concentration);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
    }

    @Test
    public void AJedisConcentrationUsedKeepsLightsabersFromTargetingCharactersForRemainderOfBattle() {
        var scn = GetScenario();
        var concentration = scn.GetLSCard("concentration");
        var vadersaber = scn.GetDSCard("vadersaber");
        var blaster = scn.GetDSCard("blaster");
        //test1: Vader's Lightsaber may not be fired
        //test2: a blaster may
        Battle(scn, true);
        assertTrue(Offered(scn, VirtualTableScenario.LS, concentration));
        scn.LSPlayUsedInterrupt(concentration);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(vadersaber)); //test1
        assertTrue(scn.DSCardActionAvailable(blaster)); //test2
    }

    @Test
    public void AJedisConcentrationUsedNeedsYourCharacterArmedWithLightsaber() {
        var scn = GetScenario();
        var concentration = scn.GetLSCard("concentration");
        var vadersaber = scn.GetDSCard("vadersaber");
        //test1: not playable
        //test2: without it Vader's Lightsaber may be fired
        Battle(scn, false);
        assertFalse(Offered(scn, VirtualTableScenario.LS, concentration)); //test1
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.DSCardActionAvailable(vadersaber)); //test2
    }

    /** Dark Side initiates a duel between Vader and Obi-Wan. Light Side answers with the Lost function. */
    private void Duel(VirtualTableScenario scn) {
        var concentration = scn.GetLSCard("concentration");
        var obiwan = scn.GetLSCard("obiwan");
        var vader = scn.GetDSCard("vader");
        var circle = scn.GetDSCard("circle");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), obiwan, vader);
        scn.MoveCardsToDSHand(circle);
        scn.MoveCardsToLSHand(concentration);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DSPlayCard(circle, "nitiate");
        scn.DSChooseCard(obiwan);
        System.out.println("DBG "+Thread.currentThread().getStackTrace()[1].getMethodName()+" DS:"+scn.DescribeDecision(VirtualTableScenario.DS)+" || LS:"+scn.DescribeDecision(VirtualTableScenario.LS)+scn.GetLSAvailableActions()+scn.GetDSAvailableActions());
        System.out.println("DBG "+Thread.currentThread().getStackTrace()[1].getMethodName()+" DS:"+scn.DescribeDecision(VirtualTableScenario.DS)+" || LS:"+scn.DescribeDecision(VirtualTableScenario.LS)+scn.GetLSAvailableActions()+scn.GetDSAvailableActions());
        assertTrue(Offered(scn, VirtualTableScenario.LS, concentration));
        scn.LSPlayLostInterrupt(concentration);
        scn.PassAllResponses();
        System.out.println("DBG "+Thread.currentThread().getStackTrace()[1].getMethodName()+" DS:"+scn.DescribeDecision(VirtualTableScenario.DS)+" || LS:"+scn.DescribeDecision(VirtualTableScenario.LS)+scn.GetLSAvailableActions()+scn.GetDSAvailableActions());
    }

    @Test
    public void AJedisConcentrationLostLetsOpponentCancelDuel() {
        var scn = GetScenario();
        var obiwan = scn.GetLSCard("obiwan");
        var vader = scn.GetDSCard("vader");

        Duel(scn);
        scn.DSChoose("Cancel duel");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), obiwan, vader);
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void AJedisConcentrationLostLetsOpponentLoseFourForceToKeepDuel() {
        var scn = GetScenario();
        Duel(scn);
        int lost = scn.GetDSLostPileCount();
        scn.DSChoose("Lose 4 Force");
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 4, scn.GetDSLostPileCount());
        scn.PassAllResponses();
        System.out.println("DBG "+Thread.currentThread().getStackTrace()[1].getMethodName()+" DS:"+scn.DescribeDecision(VirtualTableScenario.DS)+" || LS:"+scn.DescribeDecision(VirtualTableScenario.LS)+scn.GetLSAvailableActions()+scn.GetDSAvailableActions());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
