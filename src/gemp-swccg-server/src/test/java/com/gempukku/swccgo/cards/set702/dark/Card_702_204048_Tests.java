package com.gempukku.swccgo.cards.set702.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.textstates.TableStepper.assertTextState;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Strategic Reserves (V) (Virtual Set 4), withdrawn in 2020: 702_204048 (PC image of 9 July 2018, marked E) and
 * 702_204048o (PC image of 8 July 2018).
 */
public class Card_702_204048_Tests {
    private static final String CANCEL = "Cancel Force drain";
    private static final String DEPLOY_FREE = "Deploy stacked characters for free";

    private VirtualTableScenario GetScenario(String id) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("alter", "1_71"); // Alter
                }},
                new HashMap<>() {{
                    put("card", id);
                    put("first", "204_40"); // First Order Stormtrooper (deploy 2)
                    put("fn2003", "204_39"); // FN-2003 (unique First Order stormtrooper)
                    put("storm", "1_194"); // Stormtrooper (no First Order)
                    put("blaster", "1_317"); // Blaster Rifle
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    @Test
    public void StrategicReservesVirtualSetFourStatsAreCorrect() {
        for (String id : new String[]{"702_204048", "702_204048o"}) {
            var scn = GetScenario(id);
            var card = scn.GetDSCard("card").getBlueprint();
            assertEquals("Strategic Reserves", card.getTitle());
            assertTrue(card.hasVirtualSuffix());
            assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
            assertEquals(ExpansionSet.VIRTUAL_MODERN_BLANKED, card.getExpansionSet());
            assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
            assertEquals("The Empire is able to quickly relocate its manpower, deploying its troops as efficiently as possible.", card.getLore());
            assertEquals("Deploy on table. Once per turn, may cancel a Force drain by placing here from hand a " + (id.endsWith("o") ? "" : "non-unique ") + "First Order stormtrooper. Your cards here may deploy as if from hand (if Effect canceled by opponent, any characters here may immediately deploy for free).", card.getGameText());
            scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
                add(CardType.EFFECT);
            }});
            scn.BlueprintIconCheck(card, new ArrayList<>() {{
                add(Icon.EFFECT);
                add(Icon.SPECIAL_EDITION);
                add(Icon.EPISODE_VII);
                add(Icon.VIRTUAL_SET_4);
            }});
            scn.BlueprintKeywordCheck(card, new ArrayList<>());
            if (id.endsWith("o"))
                assertTextState(card, "702_204048", "Printed", LocalDate.of(2018, 7, 8), LocalDate.of(2018, 7, 9));
            else
                assertNull(card.getTextState());
        }
    }

    /** Light Side drains at the Marketplace; Strategic Reserves is on table and these cards are in hand. */
    private VirtualTableScenario Drain(String id, String... hand) {
        var scn = GetScenario(id);
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        for (String card : hand)
            scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        return scn;
    }

    private void CancelDrainWith(VirtualTableScenario scn, PhysicalCardImpl trooper) {
        scn.DSUseCardAction(scn.GetDSCard("card"), CANCEL);
        if (scn.DSHasCardChoiceAvailable(trooper))
            scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), trooper));
    }

    @Test
    public void StrategicReservesVirtualSetFourCancelsAForceDrainWithAFirstOrderStormtrooper() {
        for (String id : new String[]{"702_204048", "702_204048o"}) {
            var scn = Drain(id, "first", "storm");
            CancelDrainWith(scn, scn.GetDSCard("first"));
            assertInZone(Zone.HAND, scn.GetDSCard("storm"));
        }
    }

    @Test
    public void StrategicReservesVirtualSetFourUniqueStormtrooperWorksWithTheFirstTextOnly() {
        var first = Drain("702_204048o", "fn2003");
        CancelDrainWith(first, first.GetDSCard("fn2003"));
        var marked = Drain("702_204048", "fn2003", "storm");
        assertTrue(marked.DSAnyDecisionsAvailable());
        assertFalse(marked.DSCardActionAvailable(marked.GetDSCard("card"), CANCEL));
    }

    @Test
    public void StrategicReservesVirtualSetFourAnyCardHereDeploysAsIfFromHand() {
        var scn = GetScenario("702_204048");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("storm"));
        scn.StackCardsOn(scn.GetDSCard("card"), scn.GetDSCard("first"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("first"));
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetDSCard("first"));
        assertEquals(2, force - scn.GetDSForcePileCount());
        scn.LSPass();
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("blaster")));
    }

    @Test
    public void StrategicReservesVirtualSetFourCharactersHereDeployForFreeIfCanceledByOpponent() {
        var scn = GetScenario("702_204048");
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        scn.StackCardsOn(card, scn.GetDSCard("first"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("alter"));
        if (scn.LSHasCardChoiceAvailable(card))
            scn.LSChooseCard(card);
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")))
            scn.LSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card, DEPLOY_FREE);
        scn.DSChooseCard(scn.GetDSCard("first"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("first"));
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
