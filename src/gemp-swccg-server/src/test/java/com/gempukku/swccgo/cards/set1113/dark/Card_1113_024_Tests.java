package com.gempukku.swccgo.cards.set1113.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_1113_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("luke", "1_19"),
                        Map.entry("han", "1_11"),
                        Map.entry("rebel", "1_28"),
                        Map.entry("lsEffect", "4_44"),
                        Map.entry("lsDevice", "1_35"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("route", "1113_24"),
                        Map.entry("trooper", "1_194"),
                        Map.entry("vader", "1_168"),
                        Map.entry("comlink", "1_201"),
                        Map.entry("dsEffect", "1_221"),
                        Map.entry("lightsaber", "1_314"))),
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ImperialSupplyRouteStatsIconsAndGameTextAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("route").getBlueprint();
        assertEquals("Ralltiir: Imperial Supply Route", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals("If you control, opponent's Imperial Supply Route game text is canceled.", card.getLocationLightSideGameText());
        assertEquals("Place all devices (and Effects) on your characters just lost from table in owner's Used Pile.", card.getLocationDarkSideGameText());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("route")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("route")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.LIGHT_FORCE, Icon.DARK_FORCE, Icon.PLANET, Icon.EXTERIOR_SITE, Icon.SPECIAL_EDITION)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Started() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("route"));
        return scn;
    }

    /** The Stormtrooper carrying a device, two Effects and a weapon is forfeited in a battle away from the Supply Route. */
    private VirtualTableScenario TrooperForfeited(boolean lightControlsRoute) {
        var scn = Started();
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        if (lightControlsRoute) scn.MoveCardsToLocation(scn.GetDSCard("route"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(site, trooper, scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.AttachCardsTo(trooper, scn.GetDSCard("comlink"), scn.GetDSCard("dsEffect"), scn.GetDSCard("lightsaber"), scn.GetLSCard("lsEffect"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        scn.DSPayBattleDamageFromCardInPlay(trooper);
        scn.PassAllResponses();
        // Dark chooses the order of the cards going to Lost Pile
        scn.DSChooseCard(trooper);
        scn.DSChooseCard(scn.GetDSCard("comlink"));
        scn.DSChooseCard(scn.GetDSCard("dsEffect"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper);
        return scn;
    }

    @Test
    public void ImperialSupplyRouteSavesDevicesAndEffectsOnYourLostCharacterToOwnersUsedPiles() {
        var scn = TrooperForfeited(false);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("comlink"), scn.GetDSCard("dsEffect"), scn.GetLSCard("lsEffect"));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("comlink")));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("lsEffect")));
    }

    @Test
    public void ImperialSupplyRouteDoesNotSaveWeapons() {
        var scn = TrooperForfeited(false);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("lightsaber"));
    }

    @Test
    public void ImperialSupplyRouteDarkSideTextIsCanceledWhileOpponentControlsIt() {
        var scn = TrooperForfeited(true);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("comlink"), scn.GetDSCard("dsEffect"), scn.GetLSCard("lsEffect"));
    }

    @Test
    public void ImperialSupplyRouteDarkSideTextIsNotCanceledWhileOpponentOnlyOccupiesIt() {
        var scn = Started();
        var route = scn.GetDSCard("route");
        scn.MoveCardsToLocation(route, scn.GetLSCard("rebel"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(route.isLocationGameTextCanceledForPlayer(scn.DS));
        assertFalse(route.isLocationGameTextCanceledForPlayer(scn.LS));
        scn = Started();
        route = scn.GetDSCard("route");
        scn.MoveCardsToLocation(route, scn.GetLSCard("rebel"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(route.isLocationGameTextCanceledForPlayer(scn.DS));
    }

    @Test
    public void ImperialSupplyRouteDoesNotSaveCardsOnOpponentsCharacters() {
        var scn = Started();
        var rebel = scn.GetLSCard("rebel");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, rebel, scn.GetDSCard("vader"));
        scn.AttachCardsTo(rebel, scn.GetLSCard("lsDevice"), scn.GetLSCard("lsEffect"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        scn.LSPayBattleDamageFromCardInPlay(rebel);
        scn.PassAllResponses();
        // Light chooses the order of the cards going to Lost Pile
        scn.LSChooseCard(rebel);
        scn.LSChooseCard(scn.GetLSCard("lsDevice"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, rebel, scn.GetLSCard("lsDevice"), scn.GetLSCard("lsEffect"));
    }

    @Test
    public void ImperialSupplyRouteDoesNotTouchCardsAttachedToSurvivingCharacters() {
        var scn = Started();
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, scn.GetDSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(vader, scn.GetDSCard("comlink"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.PrepareDSDestiny(1);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        if (scn.AwaitingDSBattleDamagePayment()) scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(vader, scn.GetDSCard("comlink")));
    }
}
