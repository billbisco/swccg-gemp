package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Yoda, Senior Council Member */
public class Card_12_036_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_36"); // Yoda, Senior Council Member
                    put("chamber", "12_76"); // Coruscant: Jedi Council Chamber
                    put("mace", "12_13"); // Mace Windu
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("cave", "4_158"); // Dagobah: Cave
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YodaSeniorCouncilMemberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Yoda, Senior Council Member", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
        assertTrue(card.hasPersona(Persona.YODA));
    }

    @Test
    public void YodaSeniorCouncilMemberDeploysOnlyToJediCouncilChamber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("chamber")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
    }

    /** Your move phase: Yoda, Mace Windu and Leia are at the given site, and you occupy Chasm Walkway but not Marketplace. */
    private VirtualTableScenario GetMovePhase(PhysicalCardImpl yodaSite, VirtualTableScenario scn) {
        scn.MoveCardsToLocation(yodaSite, scn.GetLSCard("card"), scn.GetLSCard("mace"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.MOVE);
        return scn;
    }

    private VirtualTableScenario GetChamberScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        return scn;
    }

    @Test
    public void YodaSeniorCouncilMemberRelocatesYourOtherJediToSiteYouOccupyForFourForceOncePerMovePhase() {
        var scn = GetChamberScenario();
        GetMovePhase(scn.GetLSCard("chamber"), scn);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Relocate");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("mace")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("leia"), scn.GetLSCard("card")));
        scn.LSChooseCard(scn.GetLSCard("mace"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("mace"));
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void YodaSeniorCouncilMemberMayRelocateOneJediPerMovePhase() {
        var scn = GetChamberScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSCard("obi"));
        scn.LSActivateForceCheat(4);
        GetMovePhase(scn.GetLSCard("chamber"), scn);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Relocate");
        scn.LSChooseCard(scn.GetLSCard("mace"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.GetLSForcePileCount() >= 4);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Relocate"));
    }

    @Test
    public void YodaSeniorCouncilMemberMayNotRelocateJediWithThreeForce() {
        var scn = GetChamberScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSCard("card"), scn.GetLSCard("mace"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(3);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Relocate"));
    }

    @Test
    public void YodaSeniorCouncilMemberMayNotRelocateJediWhileAtAnotherSite() {
        var scn = GetChamberScenario();
        GetMovePhase(scn.GetDSStartingLocation(), scn);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Relocate"));
    }

    private boolean IsImmuneToAllAttrition(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")) == Float.MAX_VALUE;
    }

    @Test
    public void YodaSeniorCouncilMemberIsImmuneToAttritionEverywhere() {
        var scn = GetChamberScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSCard("card"));
        assertTrue(IsImmuneToAllAttrition(scn));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertTrue(IsImmuneToAllAttrition(scn));
    }

    /** Light's control phase: Yoda is at the given site and Dagobah: Cave makes Light lose 1 Force. */
    private VirtualTableScenario GetForceLossFromDagobahCave(boolean atChamber) {
        var scn = GetChamberScenario();
        scn.MoveLocationToTable(scn.GetDSCard("cave"));
        scn.MoveCardsToLocation(atChamber ? scn.GetLSCard("chamber") : scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetDSCard("cave"), "Lose 1 Force");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void YodaSeniorCouncilMemberStopsForceLossFromDagobahCaveWhileAtJediCouncilChamber() {
        var scn = GetForceLossFromDagobahCave(true);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void YodaSeniorCouncilMemberDoesNotStopForceLossFromDagobahCaveWhileElsewhere() {
        var scn = GetForceLossFromDagobahCave(false);
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(1, scn.GetLSLostPileCount());
    }
}
