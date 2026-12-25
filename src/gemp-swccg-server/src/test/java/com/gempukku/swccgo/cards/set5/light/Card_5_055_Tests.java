package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_5_055_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trap", "5_55");
                    put("rebel", "1_28");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("system", "1_126");
                }},
                new HashMap<>() {{
                    put("sniper", "2_139");
                    put("blasted", "5_132");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("sense", "1_267");
                    put("vader", "1_168");
                    put("tie", "1_304");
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
    public void ItsATrapStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("trap").getBlueprint();

        assertEquals("It's A Trap!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void ItsATrapUsedCancelsSniperOrBlastedDroid() {
        var scn = GetScenario();
        for (var name : new String[] {"sniper", "blasted"}) {
            scn = GetScenario();
            var card = scn.GetDSCard(name);
            var trap = scn.GetLSCard("trap");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
            scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
            scn.MoveCardsToDSHand(card);
            scn.MoveCardsToLSHand(trap);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPlayCard(card);
            scn.DSChooseCard(scn.GetDSCard("blaster"));
            assertTrue(Offered(scn, VirtualTableScenario.LS, trap));
            scn.LSPlayCard(trap);
            scn.PassAllResponses();
            assertInZone(Zone.LOST_PILE, card);
            assertInZone(Zone.USED_PILE, trap);
            assertAtLocation(site, scn.GetLSCard("rebel"));
        }
    }

    /** Dark Side initiates battle at the location; may the LOST function be played with this much Force? */
    private boolean MayCancelBattle(VirtualTableScenario scn, boolean atSite, int force) {
        var trap = scn.GetLSCard("trap");
        var rebel = scn.GetLSCard("rebel");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var system = scn.GetLSCard("system");
        var trooper = scn.GetDSCard("trooper");
        var tie = scn.GetDSCard("tie");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(site, trooper, rebel, vader);
        scn.MoveCardsToLocation(system, falcon, tie);
        scn.BoardAsPilot(falcon, han);
        scn.MoveCardsToLSHand(trap);
        scn.MoveCardsToDSHand(sense);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(atSite ? site : system, "Initiate battle");
        return Offered(scn, VirtualTableScenario.LS, trap);
    }

    @Test
    public void ItsATrapLostCancelsBattleJustInitiatedAtSiteForThreeForceAndIsImmuneToSense() {
        var scn = GetScenario();
        //test1: battle canceled, 3 Force used
        //test2: Sense may not be played against it
        var trap = scn.GetLSCard("trap");
        var sense = scn.GetDSCard("sense");
        assertTrue(MayCancelBattle(scn, true, 3));
        scn.LSPlayCard(trap);
        assertFalse(Offered(scn, VirtualTableScenario.DS, sense)); //test2
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle()); //test1
        assertEquals(0, scn.GetLSForcePileCount()); //test1
        assertInZone(Zone.LOST_PILE, trap); //test1
    }

    @Test
    public void ItsATrapLostMayNotCancelBattleAtSystemOrWithTwoForce() {
        var scn = GetScenario();
        assertFalse(MayCancelBattle(scn, false, 3));
        assertFalse(MayCancelBattle(GetScenario(), true, 2));
    }
}
