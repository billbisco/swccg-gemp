package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Masterful Move & Endor Occupation */
public class Card_12_152_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tatCelebration", "7_77"); // Tatooine Celebration
                    put("cloudCelebration", "7_55"); // Cloud City Celebration
                    put("corCelebration", "7_57"); // Coruscant Celebration
                    put("savrip", "1_55"); // Mantellian Savrip
                    put("sense", "1_109"); // Sense
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("bespin", "5_76"); // Bespin
                }},
                new HashMap<>() {{
                    put("combo", "12_152"); // Masterful Move & Endor Occupation
                    put("tatooine", "1_289"); // Tatooine
                    put("coruscant", "7_275"); // Coruscant
                    put("holotable", "2_145"); // Imperial Holotable
                    put("holonet", "4_143"); // HoloNet Transmission
                    put("strider", "1_254"); // Kintan Strider
                    put("ghhhk", "2_132"); // Ghhhk
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MasterfulMoveEndorOccupationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals("Masterful Move & Endor Occupation", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Dark Side choice from a card pile, and may it be chosen? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void MasterfulMoveAndEndorOccupationCancelsEachCelebrationAndIsImmuneToSense() {
        for (String name : new String[]{"tatCelebration", "cloudCelebration", "corCelebration"}) {
            var scn = GetScenario();
            var combo = scn.GetDSCard("combo");
            var celebration = scn.GetLSCard(name);
            var system = name.startsWith("tat") ? scn.GetDSCard("tatooine") : name.startsWith("cor") ? scn.GetDSCard("coruscant") : scn.GetLSCard("bespin");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.AttachCardsTo(system, celebration);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
            scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
            scn.MoveCardsToDSHand(combo);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPlayCard(combo, "Cancel");
            scn.DSChooseCard(celebration);
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
            scn.PassAllResponses();
            assertInZone(Zone.TOP_OF_LOST_PILE, celebration);
            assertInZone(Zone.TOP_OF_USED_PILE, combo);
        }
    }

    @Test
    public void MasterfulMoveAndEndorOccupationCancelsMantellianSavripAndMayBeSensed() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("savrip"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.MoveCardsToDSHand(combo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(combo, "Cancel");
        scn.DSChooseCard(scn.GetLSCard("savrip"));
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("savrip"));
    }

    @Test
    public void MasterfulMoveAndEndorOccupationCancelsMantellianSavripBeingPlayed() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("savrip"));
        scn.MoveCardsToDSHand(combo);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("savrip"));
        scn.PassForceUseResponses();
        scn.DSPlayCard(combo);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("savrip"));
    }

    @Test
    public void MasterfulMoveAndEndorOccupationTakesHologramDejarikOrImperialHolotableIntoHandForOneForce() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        scn.StartGame();
        scn.MoveCardsToDSHand(combo);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("holotable"), scn.GetDSCard("holonet"), scn.GetDSCard("strider"), scn.GetDSCard("bay"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(combo, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertTrue(DSMayChoose(scn, scn.GetDSCard("holotable")));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("holonet")));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("strider")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("bay")));
        scn.DSChooseCard(scn.GetDSCard("holotable"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("holotable"));
        assertInZone(Zone.TOP_OF_USED_PILE, combo);
    }

    @Test
    public void MasterfulMoveAndEndorOccupationNeedsForceToTakeCard() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        scn.StartGame();
        scn.MoveCardsToDSHand(combo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.DSPass();
        scn.LSPass();
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(combo));
    }

    @Test
    public void MasterfulMoveAndEndorOccupationCancelsOpponentsForceDrainOnlyAtHolosite() {
        for (boolean holosite : new boolean[]{true, false}) {
            var scn = GetScenario();
            var combo = scn.GetDSCard("combo");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("holotable"));
            var site = holosite ? scn.GetDSCard("holotable") : scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("obi"));
            scn.MoveCardsToDSHand(combo);
            scn.DrainDSForcePileTo(0);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(site);
            assertEquals(holosite, scn.DSCardPlayAvailable(combo, "Cancel Force drain"));
            if (holosite)
                scn.DSPlayCard(combo, "Cancel Force drain");
            scn.PassAllResponses();
            assertEquals(!holosite, scn.AwaitingDSForceLossPayment());
        }
    }
}
