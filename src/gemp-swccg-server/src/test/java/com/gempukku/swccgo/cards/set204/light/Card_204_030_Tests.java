package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("graveyard", "204_30");
                    put("crusher", "204_5"); // Crusher Roodown (scavenger)
                    put("luke", "1_19");
                    put("artoo", "2_14");
                    put("blaster", "1_152");
                    put("binoculars", "1_35");
                    put("momaw", "1_20");
                    put("outpost", "204_27"); // Jakku: Niima Outpost Shipyard
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("storm", "1_194");
                    put("skrilling", "6_123"); // Skrilling (scavenger)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JakkuStarshipGraveyardStatsAreCorrect() {
        /**
         * Title: Jakku: Starship Graveyard
         * Side: Light
         * Type: Location
         * Subtype: SITE
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Light Force, Dark Force, Episode Vii, Exterior Site, Planet, Virtual Set 4
         * Set: Virtual Set 4
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("graveyard").getBlueprint();

        assertEquals("Jakku: Starship Graveyard", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_VII);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_4);
        }});
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("graveyard"), Icon.LIGHT_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("graveyard"), Icon.DARK_FORCE));
        assertEquals("If you just deployed a scavenger here, may retrieve a device, droid, or weapon.", card.getLocationLightSideGameText());
        assertEquals("Unless you occupy, your non-scavenger characters deploy and move to here for +1 Force.", card.getLocationDarkSideGameText());
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Deploy(String card, boolean here) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("graveyard"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("artoo"), scn.GetLSCard("blaster"), scn.GetLSCard("binoculars"), scn.GetLSCard("momaw"));
        LSReady(scn, 6);
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(here ? scn.GetLSCard("graveyard") : scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void StarshipGraveyardRetrievesDeviceDroidOrWeaponWhenYouDeployScavengerHere() {
        var scn = Deploy("crusher", true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("graveyard"), "Retrieve");
        scn.LSUseCardAction(scn.GetLSCard("graveyard"), "Retrieve");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "artoo"); i++) Step(scn);
        assertTrue(LSMayChoose(scn, "blaster"));
        assertTrue(LSMayChoose(scn, "binoculars"));
        assertTrue(LSOnlySees(scn, "momaw"));
        scn.LSChooseCard(scn.GetLSCard("artoo"));
        Settle(scn);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("artoo"));
    }

    @Test
    public void StarshipGraveyardDoesNotRetrieveForAnotherCharacterOrSite() {
        assertFalse(RetrieveOffered(Deploy("luke", true)));
        assertFalse(RetrieveOffered(Deploy("crusher", false)));
    }

    private boolean RetrieveOffered(VirtualTableScenario scn) {
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("graveyard"), "Retrieve", scn::AwaitingDSDeployPhaseActions);
    }

    private int DeployCost(String card, boolean occupied) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("graveyard"));
        if (occupied) scn.MoveCardsToLocation(scn.GetLSCard("graveyard"), scn.GetDSCard("storm"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        DSReady(scn, 9);
        return DSPays(scn, card, scn.GetLSCard("graveyard"));
    }

    @Test
    public void StarshipGraveyardDarkSideNonScavengersDeployHereForOneMoreUnlessOccupied() {
        assertEquals(6 + 1, DeployCost("vader", false));
        assertEquals(6, DeployCost("vader", true));
        assertEquals(2, DeployCost("skrilling", false));
    }

    private int MoveCost(String card) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("graveyard"));
        scn.MoveLocationToTable(scn.GetLSCard("outpost"));
        scn.MoveCardsToLocation(scn.GetLSCard("outpost"), scn.GetDSCard(card));
        StepTo(scn, VirtualTableScenario.DS, Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard(card), scn.GetLSCard("graveyard"));
        Settle(scn);
        assertAtLocation(scn.GetLSCard("graveyard"), scn.GetDSCard(card));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void StarshipGraveyardDarkSideNonScavengersMoveHereForOneMore() {
        assertEquals(1 + 1, MoveCost("vader"));
        assertEquals(1, MoveCost("skrilling"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
