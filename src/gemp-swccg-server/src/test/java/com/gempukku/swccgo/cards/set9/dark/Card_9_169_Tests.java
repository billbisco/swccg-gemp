package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

/** Scythe 1 */
public class Card_9_169_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("ywing", "1_147"); // Y-wing
                }},
                new HashMap<>() {{
                    put("card", "9_169"); // Scythe 1
                    put("mianda", "9_114"); // Major Mianda
                    put("veers", "3_87"); // General Veers
                    put("cannon", "2_158"); // Enhanced TIE Laser Cannon
                    put("dockingBay", "1_291"); // Tatooine: Docking Bay 94
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_289"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Scythe1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Scythe 1", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.SCYTHE_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_LN);
        }});
    }

    /** Scythe 1, piloted by Veers (armed or not), is at Tatooine with an X-wing and a Y-wing in this player's move phase. */
    private VirtualTableScenario GetMoveScenario(boolean yourTurn, boolean armed) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("xwing"), scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("veers"));
        if (armed)
            scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("cannon"));
        if (yourTurn)
            scn.SkipToDSTurn(Phase.CONTROL);
        else
            scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.MOVE);
        if (!yourTurn)
            scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        return scn;
    }

    private void Fire(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire a starship weapon");
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
    }

    @Test
    public void Scythe1MayFireAStarshipWeaponDuringYourMovePhaseAndHitTargetIsLost() {
        var scn = GetMoveScenario(true, true);
        int force = scn.GetDSForcePileCount();
        Fire(scn, 5); // 5 > 4
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("xwing"));
        assertEquals(1, force - scn.GetDSForcePileCount());
    }

    @Test
    public void Scythe1MissedTargetIsNotLostAndScythe1MayNotFireAgainThisMovePhase() {
        var scn = GetMoveScenario(true, true);
        Fire(scn, 4); // 4 = 4
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"));
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Fire a starship weapon"));
    }

    @Test
    public void Scythe1MayNotFireOrMoveDuringOpponentsMovePhase() {
        var scn = GetMoveScenario(false, true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void Scythe1MayNotFireWithoutAWeapon() {
        var scn = GetMoveScenario(true, false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Fire a starship weapon"));
    }

    @Test
    public void Scythe1MayMakeAnAdditionalMoveOncePerMovePhase() {
        var scn = GetScenario();
        var ship = scn.GetDSCard("card");
        var system = scn.GetDSStartingLocation();
        var dockingBay = scn.GetDSCard("dockingBay");
        scn.StartGame();
        scn.MoveLocationToTable(dockingBay);
        scn.MoveCardsToLocation(dockingBay, ship);
        scn.BoardAsPilot(ship, scn.GetDSCard("veers"));
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(ship, "Make an additional move"));
        scn.DSUseCardAction(ship, "Take off");
        scn.DSChooseCard(system);
        scn.PassAllResponses();
        assertAtLocation(system, ship);
        scn.LSPass();
        scn.DSUseCardAction(ship, "Make an additional move");
        scn.PassAllResponses();
        assertAtLocation(dockingBay, ship);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(ship));
    }

    private float GetImmunity(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard(pilot));
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card"));
    }

    @Test
    public void Scythe1IsImmuneToAttritionLessThanFourOnlyWhenMiandaIsPiloting() {
        assertEquals(4, GetImmunity("mianda"), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity("veers"), VirtualTableScenario.epsilon);
    }

    @Test
    public void Scythe1MayAddOnePilot() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("mianda"), scn.GetDSCard("veers"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("mianda"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("mianda")));
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("veers"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("card")));
    }
}
