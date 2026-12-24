package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jawa", "12_9");
                    put("jawa2", "12_9");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("dscamp", "1_292");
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
    public void JawaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("jawa").getBlueprint();

        assertEquals("Jawa", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        assertEquals(Species.JAWA, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void JawaDeploysOnlyOnTatooineForOneForceFromEachPlayersForcePile() {
        var scn = GetScenario();
        var jawa = scn.GetLSCard("jawa");
        //test1: Tatooine only
        //test2: 1 Force from each player
        scn.StartGame();
        scn.MoveCardsToLSHand(jawa);
        scn.EnsureLSForcePile(2);
        scn.EnsureDSForcePile(2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int ls = scn.GetLSForcePileCount();
        int ds = scn.GetDSForcePileCount();
        scn.LSDeployCard(jawa);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation())); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), jawa);
        assertEquals(ls - 1, scn.GetLSForcePileCount()); //test2
        assertEquals(ds - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void JawaMayNotDeployIfOpponentHasNoForce() {
        var scn = GetScenario();
        var jawa = scn.GetLSCard("jawa");

        scn.StartGame();
        scn.MoveCardsToLSHand(jawa);
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSDeployAvailable(jawa));
    }

    @Test
    public void JawaPowerIsPlusOneOnTatooine() {
        var scn = GetScenario();
        var jawa = scn.GetLSCard("jawa");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jawa);
        assertEquals(1 + 1, scn.GetPower(jawa));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jawa);
        assertEquals(1, scn.GetPower(jawa));
    }

    /** Dark Side Force drains with Vader at the adjacent Jawa Camp while the Jawa and the other card are at Marketplace. Is the Jawa offered? */
    private boolean MayReduceDrain(VirtualTableScenario scn, PhysicalCardImpl drainSite, PhysicalCardImpl companion) {
        var jawa = scn.GetLSCard("jawa");
        var vader = scn.GetDSCard("vader");
        var dscamp = scn.GetDSCard("dscamp");
        scn.StartGame();
        scn.MoveLocationToTable(dscamp);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jawa, companion);
        scn.MoveCardsToLocation(drainSite, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.DSForceDrainAt(drainSite);
        return Offered(scn, VirtualTableScenario.LS, jawa);
    }

    @Test
    public void JawaWithAnotherJawaMayUseTwoForceToReduceForceDrainAtAdjacentSiteByOne() {
        var scn = GetScenario();
        var jawa = scn.GetLSCard("jawa");
        var jawa2 = scn.GetLSCard("jawa2");
        var dscamp = scn.GetDSCard("dscamp");
        //test1: 2 Force
        //test2: 1 - 1
        assertTrue(MayReduceDrain(scn, dscamp, jawa2));
        int force = scn.GetLSForcePileCount();
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(jawa, "Reduce Force drain by 1");
        scn.PassAllResponses();
        assertEquals(2, force - scn.GetLSForcePileCount()); //test1
        assertEquals(lost, scn.GetLSLostPileCount()); //test2
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void JawaCannotReduceForceDrainWithoutAnotherJawaOrAtNonAdjacentSite() {
        var scn = GetScenario();
        //test1: with Luke
        //test2: at Cloud City
        assertFalse(MayReduceDrain(scn, scn.GetDSCard("dscamp"), scn.GetLSCard("luke"))); //test1
        var other = GetScenario();
        assertFalse(MayReduceDrain(other, other.GetLSStartingLocation(), other.GetLSCard("jawa2"))); //test2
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
