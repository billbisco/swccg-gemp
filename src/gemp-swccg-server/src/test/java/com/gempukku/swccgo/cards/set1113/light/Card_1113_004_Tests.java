package com.gempukku.swccgo.cards.set1113.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1113_004_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("bay", "1113_4"),
                        Map.entry("traveler", "1_28"),
                        Map.entry("otherbay", "1_129"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("traveler", "1_194"))),
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DantooineDockingBayStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bay").getBlueprint();
        assertEquals("Dantooine: Base - Docking Bay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals("Your docking bay transit from here is free.", card.getLocationLightSideGameText());
        assertEquals("Your docking bay transit from here requires 2 Force.", card.getLocationDarkSideGameText());
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.LIGHT_FORCE, Icon.DARK_FORCE, Icon.PLANET, Icon.INTERIOR_SITE, Icon.EXTERIOR_SITE, Icon.SCOMP_LINK)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.DOCKING_BAY)));
    }

    private VirtualTableScenario Ready(boolean light, boolean fromDantooine, int force) {
        var scn = GetScenario();
        scn.StartGame();
        if (light) scn.SkipToLSTurn(Phase.ACTIVATE);
        else scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("otherbay"));
        scn.MoveCardsToLocation(scn.GetLSCard(fromDantooine ? "bay" : "otherbay"), light ? scn.GetLSCard("traveler") : scn.GetDSCard("traveler"));
        scn.SkipToPhase(Phase.MOVE);
        String player = light ? scn.LS : scn.DS;
        scn.EnsureForcePile(player, force);
        scn.DrainForcePileTo(player, force);
        return scn;
    }

    private void Transit(VirtualTableScenario scn, boolean light, boolean fromDantooine) {
        String player = light ? scn.LS : scn.DS;
        var to = scn.GetLSCard(fromDantooine ? "otherbay" : "bay");
        var traveler = light ? scn.GetLSCard("traveler") : scn.GetDSCard("traveler");
        scn.PlayerDecided(player, scn.GetCardActionId(player, scn.GetLSCard(fromDantooine ? "bay" : "otherbay"), "transit"));
        if (scn.HasCardChoiceAvailable(player, to)) scn.ChooseCards(player, to);
        if (scn.HasCardChoiceAvailable(player, traveler)) scn.ChooseCards(player, traveler);
        scn.PassAllResponses();
        assertAtLocation(to, traveler);
    }

    @Test
    public void DantooineDockingBayLightSideTransitsFromHereForFree() {
        var scn = Ready(true, true, 0);
        Transit(scn, true, true);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void DantooineDockingBayLightSidePaysTheOtherBaysCostWhenTransitingToHere() {
        var scn = Ready(true, false, 1);
        Transit(scn, true, false);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void DantooineDockingBayDarkSidePaysExactlyTwoForceToTransitFromHere() {
        var scn = Ready(false, true, 3);
        Transit(scn, false, true);
        assertEquals(1, scn.GetDSForcePileCount());
    }

    @Test
    public void DantooineDockingBayDarkSideCannotTransitFromHereWithOneForce() {
        var scn = Ready(false, true, 1);
        assertTrue(scn.AwaitingDSMovePhaseActions());
        if (scn.DSCardActionAvailable(scn.GetLSCard("bay"), "transit")) {
            scn.DSUseCardAction(scn.GetLSCard("bay"), "transit");
            scn.DSChooseCard(scn.GetLSCard("otherbay"));
            assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("traveler")));
        }
        assertAtLocation(scn.GetLSCard("bay"), scn.GetDSCard("traveler"));
    }
}
