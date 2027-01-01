package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("camp", "1_131"); // Tatooine: Jawa Camp
                }},
                new HashMap<>() {{
                    put("landing", "221_35");
                    put("storm", "1_194");
                    put("boba", "5_91"); // Boba Fett, not an Imperial
                    put("generator", "3_96"); // Portable Fusion Generator, a [Hoth] device
                    put("belt", "1_207"); // Stormtrooper Utility Belt, a device
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ImperialLandingSiteStatsAreCorrect() {
        /**
         * Title: Tatooine: Imperial Landing Site
         * Side: Dark
         * Type: Location
         * Uniqueness: UNIQUE
         * Icons: Dark Force, Light Force, A New Hope, Exterior Site, Planet, Virtual Set 21
         * Keywords: none
         * Set: Virtual Set 21
         * Lore: none
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("landing").getBlueprint();

        assertEquals("Tatooine: Imperial Landing Site", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(Title.Tatooine, card.getSystemName());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.DARK_FORCE, Icon.LIGHT_FORCE, Icon.A_NEW_HOPE, Icon.EXTERIOR_SITE, Icon.PLANET, Icon.VIRTUAL_SET_21)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("landing"));
        return scn;
    }

    @Test
    public void ImperialLandingSiteHasTwoDarkAndOneLightForceIcon() {
        var scn = Start();
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("landing")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("landing")));
    }

    @Test
    public void ImperialLandingSiteDeploysHothDeviceFromReserveDeckOncePerTurn() {
        //test1: a [Hoth] device and no other; test2: once per turn; test3: again next turn
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("landing"), scn.GetDSCard("storm"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("generator"), scn.GetDSCard("belt"));
        DSReady(scn, 4);
        scn.DSUseCardAction(scn.GetDSCard("landing"), "device");
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("generator")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("belt"))); //test1
        scn.DSChooseCard(scn.GetDSCard("generator"));
        StepUntil(scn, () -> scn.IsAttachedTo(scn.GetDSCard("storm"), scn.GetDSCard("generator")));
        StepUntil(scn, scn::AwaitingDSDeployPhaseActions);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("landing"), "device")); //test2
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("landing"), "device")); //test3
    }

    @Test
    public void ImperialLandingSiteDeploysDeviceOnlyWithYourImperialHere() {
        //test1: an Imperial elsewhere and an alien here; test2: an Imperial here
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("landing"), scn.GetDSCard("boba"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        DSReady(scn, 4);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("landing"), "device")); //test1
        var with = Start();
        with.MoveCardsToLocation(with.GetDSCard("landing"), with.GetDSCard("storm"));
        DSReady(with, 4);
        assertTrue(with.DSCardActionAvailable(with.GetDSCard("landing"), "device")); //test2
    }

    private VirtualTableScenario Converted(boolean dark, boolean contested) {
        var scn = Start();
        // the later one is on top
        if (dark) {
            scn.MoveLocationToTable(scn.GetDSCard("camp"));
            scn.MoveLocationToTable(scn.GetLSCard("camp"));
            scn.MoveCardsToLocation(scn.GetDSCard("landing"), scn.GetDSCard("boba"));
            if (contested) scn.MoveCardsToLocation(scn.GetDSCard("landing"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.CONTROL);
        } else {
            scn.MoveLocationToTable(scn.GetLSCard("camp"));
            scn.MoveLocationToTable(scn.GetDSCard("camp"));
            scn.MoveCardsToLocation(scn.GetDSCard("landing"), scn.GetLSCard("luke"));
            if (contested) scn.MoveCardsToLocation(scn.GetDSCard("landing"), scn.GetDSCard("boba"));
            scn.SkipToLSTurn(Phase.CONTROL);
        }
        return scn;
    }

    @Test
    public void ImperialLandingSiteLetsLightSideRaiseConvertedRelatedLocationWhileControllingOncePerTurn() {
        //test1: raised to the top; test2: once per turn
        var scn = Converted(false, false);
        assertEquals(Zone.CONVERTED_LOCATIONS, scn.GetLSCard("camp").getZone());
        scn.LSUseCardAction(scn.GetDSCard("landing"), "Raise");
        scn.LSChooseCard(scn.GetDSCard("camp"));
        StepUntil(scn, () -> scn.GetLSCard("camp").getZone() == Zone.LOCATIONS);
        assertEquals(Zone.CONVERTED_LOCATIONS, scn.GetDSCard("camp").getZone()); //test1
        StepUntil(scn, scn::AwaitingLSControlPhaseActions);
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("landing"), "Raise")); //test2
    }

    @Test
    public void ImperialLandingSiteLetsDarkSideRaiseConvertedRelatedLocationWhileControlling() {
        var scn = Converted(true, false);
        assertEquals(Zone.CONVERTED_LOCATIONS, scn.GetDSCard("camp").getZone());
        scn.DSUseCardAction(scn.GetDSCard("landing"), "Raise");
        scn.DSChooseCard(scn.GetLSCard("camp"));
        StepUntil(scn, () -> scn.GetDSCard("camp").getZone() == Zone.LOCATIONS);
        assertEquals(Zone.CONVERTED_LOCATIONS, scn.GetLSCard("camp").getZone());
    }

    @Test
    public void ImperialLandingSiteRaisesNoLocationWithoutControl() {
        var scn = Converted(false, true);
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("landing"), "Raise"));
        var dark = Converted(true, true);
        assertFalse(dark.DSCardActionAvailable(dark.GetDSCard("landing"), "Raise"));
    }

    @Test
    public void ImperialLandingSiteRaisesNoLocationOfTheOpponent() {
        var scn = Converted(true, false);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetDSCard("landing"), "Raise"));
        var other = Start();
        other.MoveLocationToTable(other.GetLSCard("camp"));
        other.MoveLocationToTable(other.GetDSCard("camp"));
        other.MoveCardsToLocation(other.GetDSCard("landing"), other.GetDSCard("boba"));
        other.SkipToPhase(Phase.CONTROL);
        assertFalse(other.DSCardActionAvailable(other.GetDSCard("landing"), "Raise"));
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void StepUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 300 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
