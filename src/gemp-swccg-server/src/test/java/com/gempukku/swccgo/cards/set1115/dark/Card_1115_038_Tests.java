package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_038_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("arica", "1115_38");
                    put("undercover", "2_129");
                    put("garindan", "1_177");
                    put("meditation", "4_163");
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
    public void AricaVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("arica").getBlueprint();
        assertEquals("Arica", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(1, bp.getDestiny(), scn.epsilon);
        assertEquals(4, bp.getPower(), scn.epsilon);
        assertEquals(5, bp.getAbility(), scn.epsilon);
        assertEquals(5, bp.getDeployCost(), scn.epsilon);
        assertEquals(7, bp.getForfeit(), scn.epsilon);
        assertTrue(bp.hasPersona(Persona.MARA_JADE));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>() {{
            add(Keyword.FEMALE);
            add(Keyword.MUSICIAN);
            add(Keyword.SPY);
        }});
    }

    private static final String RELOCATE = "Relocate to Luke's location";
    private static final String RETRIEVE = "Retrieve 1 Force";

    private VirtualTableScenario aricaAt(boolean tatooine) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(tatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("arica"));
        return scn;
    }

    @Test
    public void AricaVIsPowerPlusOneOnTatooineOnly() {
        assertEquals(5, aricaAt(true).GetPower(aricaAt(true).GetDSCard("arica")));
        var scn = aricaAt(false);
        assertEquals(4, scn.GetPower(scn.GetDSCard("arica")));
    }

    @Test
    public void AricaVIsImmuneToAttritionLessThanFour() {
        var scn = aricaAt(true);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("arica")), scn.epsilon);
    }

    @Test
    public void AricaVMayNotGoUndercover() {
        var scn = aricaAt(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("garindan"));
        scn.MoveCardsToDSHand(scn.GetDSCard("undercover"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("undercover"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("arica")));
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("garindan"))) {
            scn.DSChooseCard(scn.GetDSCard("garindan"));
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("garindan"), scn.GetDSCard("undercover")));
    }

    @Test
    public void AricaVRelocatesToLukesLocationOncePerGameDuringYourMovePhase() {
        var scn = aricaAt(true);
        var arica = scn.GetDSCard("arica");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(arica, RELOCATE));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(arica, RELOCATE);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), arica);
        assertEquals(force, scn.GetDSForcePileCount());

        scn.SkipToLSTurn(Phase.MOVE);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(arica, RELOCATE));
    }

    @Test
    public void AricaVMayNotRelocateWhileLukeNotOnTableOrDuringOpponentsMovePhase() {
        var scn = aricaAt(true);
        var arica = scn.GetDSCard("arica");
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(arica, RELOCATE));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(arica, RELOCATE));
    }

    @Test
    public void AricaVRetrievesOneForceOnceDuringYourControlPhase() {
        var scn = aricaAt(true);
        var arica = scn.GetDSCard("arica");
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(arica, RETRIEVE);
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(arica, RETRIEVE));
    }

    @Test
    public void AricaVMayNotRetrieveWhileLukePresentAtABattleground() {
        var scn = aricaAt(true);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("arica"), RETRIEVE));
    }

    @Test
    public void AricaVMayNotRetrieveAtNonBattleground() {
        var scn = GetScenario();
        var chamber = scn.GetDSCard("meditation");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("arica"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(0, scn.GetLSIconsOnLocation(chamber));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("arica"), RETRIEVE));
    }
}
