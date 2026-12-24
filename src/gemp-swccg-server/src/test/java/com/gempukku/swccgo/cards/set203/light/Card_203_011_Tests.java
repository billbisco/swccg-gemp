package com.gempukku.swccgo.cards.set203.light;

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

public class Card_203_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("droids", "203_11"); // R2-D2 & C-3PO
                    put("tapes", "203_14"); // Stolen Data Tapes
                    put("dune", "1_130"); // Tatooine: Dune Sea
                    put("tatooine", "1_127"); // Tatooine
                    put("hoth", "3_55"); // Hoth
                    put("ywing", "1_147"); // Y-wing
                    put("xwing", "1_146"); // X-wing
                    put("bolt", "1_38"); // Restraining Bolt
                    put("wedge", "15_16"); // Wedge
                }},
                new HashMap<>() {{
                    put("tie1", "1_304"); // TIE Fighter
                    put("tie2", "2_153"); // TIE Assault Squadron
                    put("bolt", "1_205"); // Restraining Bolt
                    put("stun", "1_268"); // Set For Stun
                    put("fett", "15_157"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void R2D2AndC3POStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("droids").getBlueprint();
        assertEquals("R2-D2 & C-3PO", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side makes Light Side forfeit the droids' Y-wing at the given system, Stolen Data Tapes being on the given card, if any. */
    private void LoseStarship(VirtualTableScenario scn, String system, PhysicalCardImpl tapesOn) {
        var droids = scn.GetLSCard("droids");
        var ywing = scn.GetLSCard("ywing");
        var location = scn.GetLSCard(system);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.MoveLocationToTable(location);
        scn.MoveCardsToLocation(location, ywing, scn.GetDSCard("tie1"), scn.GetDSCard("tie2"));
        scn.BoardAsPassenger(ywing, droids);
        if (tapesOn != null)
            scn.AttachCardsTo(tapesOn, scn.GetLSCard("tapes"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(location);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("Choose Force to lose or a card from battle to forfeit"); ++i) {
            if (scn.DSDecisionAvailable("battle destiny?"))
                scn.DSChooseNo();
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSChooseCard(ywing);
        scn.LSChooseYes();
        for (int i = 0; i < 20 && ywing.getZone() != Zone.LOST_PILE && ywing.getZone() != Zone.TOP_OF_LOST_PILE; ++i) {
            if (scn.LSDecisionAvailable("Choose card to put on Lost Pile"))
                scn.LSChooseCard(ywing);
            else if (scn.DSDecisionAvailable("Required responses"))
                scn.DSChooseAction("Relocate to Dune Sea");
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, ywing);
    }

    @Test
    public void R2D2AndC3PORelocateToDuneSeaWhenAboutToLeaveTableFromTatooineWithTapes() {
        var scn = GetScenario();
        LoseStarship(scn, "tatooine", scn.GetLSCard("droids"));
        assertAtLocation(scn.GetLSCard("dune"), scn.GetLSCard("droids"));
    }

    @Test
    public void R2D2AndC3PORelocateToDuneSeaWhenTapesAreAlreadyThere() {
        var scn = GetScenario();
        LoseStarship(scn, "tatooine", scn.GetLSCard("dune"));
        assertAtLocation(scn.GetLSCard("dune"), scn.GetLSCard("droids"));
    }

    @Test
    public void R2D2AndC3PODoNotRelocateWithoutTapes() {
        var scn = GetScenario();
        LoseStarship(scn, "tatooine", null);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("droids"));
    }

    @Test
    public void R2D2AndC3PODoNotRelocateFromAnotherSystem() {
        var scn = GetScenario();
        LoseStarship(scn, "hoth", scn.GetLSCard("droids"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("droids"));
    }

    @Test
    public void R2D2AndC3POAreImmuneToDevicesAndOpponentsInterrupts() {
        var scn = GetScenario();
        //test1: no Restraining Bolt from either player
        //test2: Set For Stun may only target the other character
        var site = scn.GetDSStartingLocation();
        var stun = scn.GetDSCard("stun");
        scn.StartGame();
        scn.MoveCardsToDSHand(stun, scn.GetDSCard("bolt"));
        scn.MoveCardsToLSHand(scn.GetLSCard("bolt"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("droids"), scn.GetDSCard("fett"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("bolt"))); //test1
        assertFalse(scn.DSCardPlayAvailable(stun)); //test2
        scn.MoveCardsToLocation(site, scn.GetLSCard("wedge"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCardPlayAvailable(stun)); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("bolt"))); //test1
    }
}
