package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lando", "201_1");
                    put("bike", "8_83"); // Speeder Bike
                    put("lobot", "5_6"); // Lobot, Cloud City in lore
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("vader", "1_168");
                    put("boba", "5_91");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LandoCalrissianStatsAreCorrect() {
        /**
         * Title: Lando Calrissian
         * Side: Light
         * Type: Alien
         * Destiny: 1
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 6
         * Uniqueness: UNIQUE
         * Icons: Alien, Cloud City, Pilot, Warrior, Virtual Set 1
         * Keywords: Gambler, Smuggler
         * Set: Virtual Set 1
         * Lore: Gambler. Scoundrel. Former owner of the Millennium Falcon. Despite a notorious past, has become a successful chief administrator of a Tibanna gas mining facility.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("lando").getBlueprint();

        assertEquals("Lando Calrissian", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Gambler. Scoundrel. Former owner of the Millennium Falcon. Despite a notorious past, has become a successful chief administrator of a Tibanna gas mining facility.", card.getLore());
        scn.BlueprintPersonaCheck(card, new ArrayList<>(List.of(Persona.LANDO)));
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.ALIEN)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.ALIEN, Icon.CLOUD_CITY, Icon.PILOT, Icon.WARRIOR, Icon.VIRTUAL_SET_1)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.GAMBLER, Keyword.SMUGGLER)));
    }

    @Test
    public void LandoCalrissianAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bike"));
        scn.BoardAsPilot(scn.GetLSCard("bike"), scn.GetLSCard("lando"));
        assertEquals(1 + 2, scn.GetPower(scn.GetLSCard("bike")));
    }

    private VirtualTableScenario Deploy() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("lando"));
        LSReady(scn, 4);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("lobot"), scn.GetLSCard("luke"));
        scn.LSDeployCard(scn.GetLSCard("lando"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("lando"), "Reserve Deck");
        return scn;
    }

    @Test
    public void LandoCalrissianWhenDeployedTakesCharacterWithCloudCityInLoreIntoHand() {
        var scn = Deploy();
        scn.LSUseCardAction(scn.GetLSCard("lando"), "Reserve Deck");
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("lobot")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("lobot"));
        Settle(scn);
        assertInHand(scn.GetLSCard("lobot"));
    }

    @Test
    public void LandoCalrissianMayDeclineToTakeCharacterIntoHand() {
        var scn = Deploy();
        scn.LSDecline();
        Settle(scn);
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("lobot"));
    }

    private VirtualTableScenario Battle(int force, boolean here, String... opponents) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("boba"));
        scn.MoveCardsToLocation(here ? site : scn.GetLSStartingLocation(), scn.GetLSCard("lando"));
        for (String opponent : opponents) scn.MoveCardsToLocation(site, scn.GetDSCard(opponent));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(0);
        if (force > 0) scn.LSActivateForceCheat(force);
        scn.DSInitiateBattle(site);
        return scn;
    }

    private boolean MayCancel(int force, boolean here, String... opponents) {
        var scn = Battle(force, here, opponents);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("lando"), "Cancel a Dark Jedi", scn::IsReachedPowerSegment);
    }

    @Test
    public void LandoCalrissianCancelsGameTextOfDarkJediAtSameSiteForOneForce() {
        //test1: a Dark Jedi, not Vader; test2: canceled for 1 Force
        var scn = Battle(2, true, "maul", "vader");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("lando"), "Cancel a Dark Jedi");
        scn.LSUseCardAction(scn.GetLSCard("lando"), "Cancel a Dark Jedi");
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("vader"))); //test1
        if (mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("maul"))) scn.LSChooseCard(scn.GetDSCard("maul"));
        StepUntil(scn, () -> scn.GetDSCard("maul").isGameTextCanceled()); //test2
        assertFalse(scn.GetDSCard("vader").isGameTextCanceled());
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void LandoCalrissianCancelsNoGameTextWithoutForceOrDarkJediOrElsewhere() {
        assertTrue(MayCancel(1, true, "maul"));
        assertFalse(MayCancel(0, true, "maul"));
        assertFalse(MayCancel(1, true, "vader"));
        assertFalse(MayCancel(1, true));
        assertFalse(MayCancel(1, false, "maul"));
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) Step(scn);
        assertTrue(Offered(scn, player, card, text));
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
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
