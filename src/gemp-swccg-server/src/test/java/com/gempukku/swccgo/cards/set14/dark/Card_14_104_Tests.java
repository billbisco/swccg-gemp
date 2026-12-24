package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Master, Destroyers! */
public class Card_14_104_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "14_104"); // Master, Destroyers!
                    put("droid1", "12_104"); // Destroyer Droid
                    put("droid2", "12_104"); // Destroyer Droid
                    put("droid3", "12_104"); // Destroyer Droid
                    put("droid4", "12_104"); // Destroyer Droid
                    put("p59", "12_114"); // P-59
                    put("battleDroid", "14_73"); // Battle Droid Officer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MasterDestroyersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Master, Destroyers!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Luke with a blaster is at Marketplace with these droids; Han is at Chasm Walkway. */
    private VirtualTableScenario GetTargetScenario(String... droids) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        for (var droid : droids)
            scn.MoveCardsToLocation(site, scn.GetDSCard(droid));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPass();
        return scn;
    }

    private void TargetLuke(VirtualTableScenario scn) {
        scn.DSPlayUsedInterrupt(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("han")));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
    }

    private boolean LukeMayFire(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn.LSCardActionAvailable(scn.GetLSCard("blaster"));
    }

    @Test
    public void MasterDestroyersUsedMakesTargetPowerMinusTwoAndUnableToFireWeapons() {
        var scn = GetTargetScenario("droid1", "droid2");
        TargetLuke(scn);
        assertEquals(3 - 2, scn.GetPower(scn.GetLSCard("luke")));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
        assertFalse(LukeMayFire(scn));
    }

    @Test
    public void MasterDestroyersUsedIsNeededToStopTheWeapon() {
        var scn = GetTargetScenario("droid1", "droid2");
        scn.DSPass();
        assertTrue(LukeMayFire(scn));
    }

    @Test
    public void MasterDestroyersUsedLastsForRemainderOfTurn() {
        var scn = GetTargetScenario("droid1", "droid2");
        TargetLuke(scn);
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(3 - 2, scn.GetPower(scn.GetLSCard("luke")));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
        assertTrue(LukeMayFire(scn));
    }

    @Test
    public void MasterDestroyersUsedRequiresTwoDestroyerDroidsAtTheSite() {
        var scn = GetTargetScenario("droid1", "battleDroid");
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSPlayUsedInterruptAvailable(scn.GetDSCard("card")));
    }

    private VirtualTableScenario PlayLost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayLostInterrupt(scn.GetDSCard("card"));
        scn.PassAllResponsesUntil("Force to lose");
        int lost = scn.GetDSLostPileCount();
        scn.DSPayForceLossFromForcePile();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void MasterDestroyersLostTakesUpToThreeNonUniqueDestroyerDroidsIntoHandForOneForceLost() {
        var scn = PlayLost();
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("p59")); // unique
        assertEquals(4, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("droid1"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("droid2"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("droid3"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSHandCount());
        for (var card : scn.GetDSHand())
            assertEquals("Destroyer Droid", card.getTitle());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void MasterDestroyersLostMayTakeOnlyOneDestroyerDroid() {
        var scn = PlayLost();
        scn.DSChooseCard(scn.GetDSCard("droid4"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose card to take into hand");
        scn.DSDecline();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSHandCount());
        assertEquals("Destroyer Droid", scn.GetDSHand().get(0).getTitle());
    }
}
