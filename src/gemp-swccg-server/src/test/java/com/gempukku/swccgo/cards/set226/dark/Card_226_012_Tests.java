package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_226_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("objective", "226_12");
                    put("plaza", "7_270");
                    put("bespin", "5_164");
                    put("sorry", "226_6");
                    put("deal", "5_115");
                    put("lando", "5_99");
                    put("executor", "9_157");
                    put("oldExecutor", "4_167");
                    put("shield", "9_124");
                    put("maul", "11_54");
                    put("vader", "1_168");
                    put("tk1", "1_194");
                    put("tk2", "1_194");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>();
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                        scn.DSChoose("Right");
                    }
                },
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("This Deal Is Getting Worse All The Time", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_26);
            add(Icon.CLOUD_CITY);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The objective has deployed its starting cards; the Bespin system is also on table. */
    private VirtualTableScenario Ready() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.GetDSCard("plaza").getZone().isInPlay());
        assertTrue(scn.GetDSCard("sorry").getZone().isInPlay());
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        return scn;
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimePreventsYouFromDeployingListedCards() {
        var scn = Ready();
        scn.MoveCardsToDSHand(scn.GetDSCard("executor"), scn.GetDSCard("shield"), scn.GetDSCard("maul"), scn.GetDSCard("vader"), scn.GetDSCard("oldExecutor"));
        scn.EnsureDSForcePile(20);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("executor")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("shield")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("maul")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("oldExecutor")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("vader")));
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeLandoMayMakeRegularMoveDuringYourDeployPhase() {
        var scn = Ready();
        scn.MoveCardsToLocation(scn.GetDSCard("plaza"), scn.GetDSCard("lando"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("objective"), "move");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("lando"));
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeOpponentLosesNoForceToYourForceDrainAtBespinSystem() {
        var scn = Ready();
        scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("bespin"));
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeTakesDarkDealIntoHandOncePerTurn() {
        var scn = Ready();
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("deal"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("objective"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("deal"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("deal"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("objective")));
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeFlipsWhenYouControlThreeBespinLocations() {
        for (int locations : new int[]{2, 3}) {
            var scn = Ready();
            scn.MoveCardsToLocation(scn.GetDSCard("plaza"), scn.GetDSCard("tk1"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tk2"));
            if (locations == 3)
                scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetDSCard("tie"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(locations == 3, scn.GetDSCard("objective").isFlipped());
        }
    }
}
