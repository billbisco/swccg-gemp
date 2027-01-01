package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_1115_063_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("droid", "1115_63");
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("thrawn", "10_40");
                }},
                30, 30,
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
    public void SithProbeDroidVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("droid").getBlueprint();
        assertEquals("Sith Probe Droid", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(3, bp.getDestiny(), scn.epsilon);
        assertEquals(1, bp.getPower(), scn.epsilon);
        assertEquals(3, bp.getManeuver(), scn.epsilon);
        assertEquals(1, bp.getDeployCost(), scn.epsilon);
        assertEquals(2, bp.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private static final String RELOCATE = "Relocate Dark Jedi to same site";

    /** Dark Side draws the droid for its battle destiny. */
    private int battleDestinyWithDroid(boolean darkJedi) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetDSCard(darkJedi ? "vader" : "thrawn"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("droid"));
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void SithProbeDroidVIsDestinyPlusTwoWhenDrawnDuringBattleInvolvingDarkJedi() {
        // Vader also adds 1 to each battle destiny draw
        assertEquals(3 + 2 + 1, battleDestinyWithDroid(true));
        assertEquals(3, battleDestinyWithDroid(false));
    }

    @Test
    public void SithProbeDroidVIsNotDestinyPlusTwoOutsideBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(3, scn.GetDestiny(scn.GetDSCard("droid")));
    }

    private VirtualTableScenario droidAndVaderAtDifferentSites() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("st1"));
        return scn;
    }

    @Test
    public void SithProbeDroidVUsesTwoForceToRelocateDarkJediWithCaptiveAndGoesToUsedPile() {
        var scn = droidAndVaderAtDifferentSites();
        var droid = scn.GetDSCard("droid");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        scn.CaptureCardWith(vader, luke);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(droid, RELOCATE);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("st1")));
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), vader);
        assertTrue(scn.IsAttachedTo(vader, luke));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertTrue(scn.GetDSUsedPile().contains(droid));
    }

    @Test
    public void SithProbeDroidVMayNotRelocateWithOneForceOrOutsideYourMovePhase() {
        var scn = droidAndVaderAtDifferentSites();
        var droid = scn.GetDSCard("droid");
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(droid, RELOCATE));
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(droid, RELOCATE));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(droid, RELOCATE));
    }
}
