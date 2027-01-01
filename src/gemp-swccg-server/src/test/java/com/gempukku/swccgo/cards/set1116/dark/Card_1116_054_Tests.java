package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1116_054_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("luke", "1_19"),
                        Map.entry("rebel", "1_28"),
                        Map.entry("padme", "11_9"),
                        Map.entry("scurrier", "7_52"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("arena", "1116_54"),
                        Map.entry("womp", "7_215"),
                        Map.entry("trooper", "1_194"),
                        Map.entry("rancor", "6_139"))),
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ExecutionArenaPitStatsIconsAndGameTextAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("arena").getBlueprint();
        assertEquals("Execution Arena (Pit)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals("May not deploy to Bespin, Dagobah, Endor or Hoth. While a creature here, your characters present may not move from here. If a creature here is lost, its owner loses 3 Force.", card.getLocationLightSideGameText());
        assertEquals("If opponent's character here was just eaten, retrieve 3 Force (6 if Padme). If you control an adjacent site during your control phase (and a ferocious creature here), opponent loses 1 Force.", card.getLocationDarkSideGameText());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("arena")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("arena")));
        for (String system : List.of(Title.Bespin, Title.Dagobah, Title.Endor, Title.Hoth)) assertTrue(card.mayNotBePartOfSystem(scn.game(), system));
        assertFalse(card.mayNotBePartOfSystem(scn.game(), Title.Tatooine));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.LIGHT_FORCE, Icon.DARK_FORCE, Icon.PLANET, Icon.EXTERIOR_SITE, Icon.TATOOINE, Icon.EPISODE_I)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Started() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("arena"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("arena"), scn.GetDSStartingLocation()));
        return scn;
    }

    private boolean LightCharacterCanMove(boolean creature) {
        var scn = Started();
        scn.MoveCardsToLocation(scn.GetDSCard("arena"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        if (creature) scn.MoveCardsToLocation(scn.GetDSCard("arena"), scn.GetDSCard("womp"));
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureLSForcePile(2);
        assertTrue(scn.AwaitingLSMovePhaseActions());
        return scn.LSCardActionAvailable(scn.GetLSCard("luke"), "Move");
    }

    @Test
    public void ExecutionArenaPitLightCharactersMayNotMoveFromHereWhileACreatureIsHere() {
        assertTrue(LightCharacterCanMove(false));
        assertFalse(LightCharacterCanMove(true));
    }

    @Test
    public void ExecutionArenaPitDarkCharactersMayStillMoveFromHereWithACreature() {
        var scn = Started();
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToLocation(scn.GetDSCard("arena"), scn.GetDSCard("trooper"), scn.GetLSCard("scurrier"));
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(2);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("trooper"), "Move"));
    }

    private VirtualTableScenario CreatureLost(boolean light, boolean atArena) {
        var scn = Started();
        var creature = light ? scn.GetLSCard("scurrier") : scn.GetDSCard("womp");
        scn.MoveCardsToLocation(atArena ? scn.GetDSCard("arena") : scn.GetDSStartingLocation(), creature);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(creature, new LoseCardFromTableEffect(new TopLevelGameTextAction(creature, scn.DS, creature.getCardId()), creature));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, creature);
        return scn;
    }

    @Test
    public void ExecutionArenaPitOwnerOfCreatureLostFromHereLosesThreeForce() {
        var scn = CreatureLost(false, true);
        int lost = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 3, scn.GetDSLostPileCount());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void ExecutionArenaPitOpponentLosesThreeForceWhenTheirCreatureIsLostFromHere() {
        var scn = CreatureLost(true, true);
        int lost = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 3, scn.GetLSLostPileCount());
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void ExecutionArenaPitCreatureLostElsewhereCostsNothing() {
        var scn = CreatureLost(false, false);
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(1, scn.GetDSLostPileCount());
    }

    /** Dark's creature attacks and eats the Light character during Dark's battle phase. */
    private int ForceRetrievedForEating(String character, boolean atArena) {
        var scn = Started();
        var rancor = scn.GetDSCard("rancor");
        var victim = scn.GetLSCard(character);
        var site = atArena ? scn.GetDSCard("arena") : scn.GetDSStartingLocation();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4),
                scn.GetDSFiller(5), scn.GetDSFiller(6), scn.GetDSFiller(7));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToLocation(site, rancor, victim);
        scn.SkipToPhase(Phase.BATTLE);
        int lost = scn.GetDSLostPileCount();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(rancor, "ttack");
        for (int i = 0; i < 60 && victim.getZone().isInPlay(); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, victim);
        return lost - scn.GetDSLostPileCount();
    }

    @Test
    public void ExecutionArenaPitRetrievesThreeForceWhenOpponentsCharacterIsEatenHere() {
        assertEquals(3, ForceRetrievedForEating("rebel", true));
    }

    @Test
    public void ExecutionArenaPitRetrievesSixForceWhenPadmeIsEatenHere() {
        assertEquals(6, ForceRetrievedForEating("padme", true));
    }

    @Test
    public void ExecutionArenaPitRetrievesNothingWhenEatenElsewhere() {
        assertEquals(0, ForceRetrievedForEating("rebel", false));
    }

    private VirtualTableScenario DarkControlPhase(String creature, boolean adjacentControlled, boolean contested) {
        var scn = Started();
        if (creature != null) scn.MoveCardsToLocation(scn.GetDSCard("arena"), scn.GetDSCard(creature));
        if (adjacentControlled) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        if (contested) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        return scn;
    }

    @Test
    public void ExecutionArenaPitMakesOpponentLoseOneForceOnceDuringYourControlPhase() {
        var scn = DarkControlPhase("womp", true, false);
        var arena = scn.GetDSCard("arena");
        scn.DSUseCardAction(arena, "Make opponent lose 1 Force");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(arena));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void ExecutionArenaPitForceLossHappensAtEndOfControlPhaseIfNotInitiated() {
        var scn = DarkControlPhase("womp", true, false);
        scn.DSPass();
        scn.LSPass();
        for (int i = 0; i < 6 && !scn.AwaitingLSForceLossPayment(); i++) scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void ExecutionArenaPitForceLossNeedsAFerociousCreatureHereAndControlOfAnAdjacentSite() {
        assertFalse(DarkControlPhase(null, true, false).DSActionAvailable("Make opponent lose 1 Force"));
        assertFalse(DarkControlPhase("womp", false, false).DSActionAvailable("Make opponent lose 1 Force"));
        assertFalse(DarkControlPhase("womp", true, true).DSActionAvailable("Make opponent lose 1 Force"));
    }
}
