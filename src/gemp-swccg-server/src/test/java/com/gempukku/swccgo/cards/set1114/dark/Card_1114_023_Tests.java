package com.gempukku.swccgo.cards.set1114.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1114_023_Tests {
    private static final String CANCEL = "Cancel";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("xwing", "1_146"),
                        Map.entry("maneuvers1", "1_70"),
                        Map.entry("maneuvers2", "1_70"),
                        Map.entry("maneuvers3", "1_70"),
                        Map.entry("luke", "1_19"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("conquest", "1114_23"),
                        Map.entry("tie", "1_304"),
                        Map.entry("dark", "1_241"))),
                20, 20, StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ConquestStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("conquest").getBlueprint();
        assertEquals("Conquest", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(2, card.getVehicleCapacity());
        assertEquals(4, card.getStarfighterOrTIECapacity());
        assertEquals("One of the Imperial cruisers that chased the Millennium Falcon from Tatooine. It scanned the Falcon just before Han punched his starship to lightspeed.", card.getLore());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.STARSHIP)));
        scn.BlueprintModelTypeCheck(card, new ArrayList<>(List.of(ModelType.IMPERIAL_CLASS_STAR_DESTROYER)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.STARSHIP, Icon.PILOT, Icon.NAV_COMPUTER, Icon.SCOMP_LINK, Icon.A_NEW_HOPE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.SHIP_DOCKING_CAPABILITY)));
    }

    @Test
    public void ConquestPermanentPilotProvidesAbilityTwo() {
        var scn = GetScenario();
        var conquest = scn.GetDSCard("conquest");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), conquest);
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSCardActionAvailable(conquest, "Move"));
    }

    /** Light plays A Few Maneuvers on the X-wing while Conquest is at the X-wing's system or at another one. */
    private VirtualTableScenario ManeuversPlayed(boolean conquestThere) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(conquestThere ? system : scn.GetDSStartingLocation(), scn.GetDSCard("conquest"));
        scn.MoveCardsToLSHand(scn.GetLSCard("maneuvers1"), scn.GetLSCard("maneuvers2"), scn.GetLSCard("maneuvers3"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        PlayManeuvers(scn, "maneuvers1");
        return scn;
    }

    private void PlayManeuvers(VirtualTableScenario scn, String key) {
        scn.LSPlayCard(scn.GetLSCard(key));
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing"))) scn.LSChooseCard(scn.GetLSCard("xwing"));
    }

    @Test
    public void ConquestLosesOneForceToCancelInterruptTargetingStarshipHere() {
        var scn = ManeuversPlayed(true);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("conquest"), CANCEL);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("maneuvers1"));
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("xwing")));
    }

    @Test
    public void ConquestCancelIsOptional() {
        var scn = ManeuversPlayed(true);
        int lost = scn.GetDSLostPileCount();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("conquest"), CANCEL));
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(lost, scn.GetDSLostPileCount());
        assertEquals(6, scn.GetManeuver(scn.GetLSCard("xwing")));
    }

    @Test
    public void ConquestCancelsOnlyOneInterruptEachTurn() {
        var scn = ManeuversPlayed(true);
        var conquest = scn.GetDSCard("conquest");
        scn.DSUseCardAction(conquest, CANCEL);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPass();
        PlayManeuvers(scn, "maneuvers2");
        assertFalse(scn.DSCardActionAvailable(conquest, CANCEL));
        scn.PassAllResponses();
        assertEquals(6, scn.GetManeuver(scn.GetLSCard("xwing")));

        scn.SkipToLSTurn(Phase.DEPLOY);
        PlayManeuvers(scn, "maneuvers3");
        assertTrue(scn.DSCardActionAvailable(conquest, CANCEL));
    }

    @Test
    public void ConquestCannotCancelInterruptTargetingStarshipElsewhere() {
        var scn = ManeuversPlayed(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("conquest"), CANCEL));
        scn.PassAllResponses();
        assertEquals(6, scn.GetManeuver(scn.GetLSCard("xwing")));
    }

    @Test
    public void ConquestMayCancelYourOwnInterruptTargetingYourStarshipHere() {
        var scn = GetScenario();
        scn.StartGame();
        var tie = scn.GetDSCard("tie");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("conquest"), tie);
        scn.MoveCardsToDSHand(scn.GetDSCard("dark"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("dark"));
        if (scn.DSHasCardChoiceAvailable(tie)) scn.DSChooseCard(tie);
        if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("conquest"), CANCEL));
    }
}
