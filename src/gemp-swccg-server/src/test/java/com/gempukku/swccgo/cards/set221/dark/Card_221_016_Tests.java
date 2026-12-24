package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dodonna", "1_10"); // General Dodonna, a Rebel of ability 2
                    put("momaw", "1_20"); // Momaw Nadon, an alien of ability 3
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("oberk", "221_16");
                    put("scout", "8_112"); // Sergeant Elsek, a biker scout
                    put("blaster", "8_179"); // Scout Blaster
                    put("imperial", "1_317"); // Imperial Blaster
                    put("bike", "8_169"); // Speeder Bike
                    put("walker", "8_172"); // Tempest Scout 1
                    put("battleground", "1_290"); // Tatooine: Jundland Wastes
                    put("other", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CorporalOberkStatsAreCorrect() {
        /**
         * Title: Corporal Oberk
         * Side: Dark
         * Type: Imperial
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 3
         * Uniqueness: UNIQUE
         * Icons: Imperial, Pilot, Warrior, Endor, Virtual Set 21
         * Keywords: Biker Scout
         * Set: Virtual Set 21
         * Lore: Originally from Ukio. Stormtrooper assigned to search for Rebel activity on Endor. Trying to impress the commander of his biker scout detachment.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("oberk").getBlueprint();

        assertEquals("Corporal Oberk", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Originally from Ukio. Stormtrooper assigned to search for Rebel activity on Endor. Trying to impress the commander of his biker scout detachment.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.IMPERIAL)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.IMPERIAL, Icon.PILOT, Icon.WARRIOR, Icon.ENDOR, Icon.VIRTUAL_SET_21)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.BIKER_SCOUT)));
    }

    @Test
    public void CorporalOberkAddsThreeToPowerOfSpeederBikeAndTwoToOthers() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("oberk"));
        assertEquals(1 + 3, scn.GetPower(scn.GetDSCard("bike")));
        var other = GetScenario();
        other.StartGame();
        other.MoveCardsToLocation(other.GetDSStartingLocation(), other.GetDSCard("walker"));
        other.BoardAsPilot(other.GetDSCard("walker"), other.GetDSCard("oberk"));
        assertEquals(3 + 2, other.GetPower(other.GetDSCard("walker")));
    }

    private VirtualTableScenario Deploy(String... used) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("oberk"));
        DSReady(scn, 8);
        for (String card : used) scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard(card));
        scn.DSDeployCard(scn.GetDSCard("oberk"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void CorporalOberkWhenDeployedMayDeployBattlegroundOrSpeederBikeFromUsedPile() {
        //test1: a battleground or a speeder bike; test2: no other card; test3: deployed
        var scn = Deploy("bike", "battleground", "other", "walker");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("oberk"), "Used Pile");
        scn.DSUseCardAction(scn.GetDSCard("oberk"), "Used Pile");
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("bike")));
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("battleground"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("other"))); //test2
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("walker")));
        scn.DSChooseCard(scn.GetDSCard("bike"));
        StepUntil(scn, () -> scn.GetDSCard("bike").getZone() == Zone.AT_LOCATION); //test3
    }

    @Test
    public void CorporalOberkMayDeclineToDeployFromUsedPile() {
        var scn = Deploy("bike");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("oberk"), "Used Pile");
        scn.DSDecline();
        Settle(scn);
        assertTrue(scn.GetDSCard("bike").getZone() == Zone.USED_PILE || scn.GetDSCard("bike").getZone() == Zone.TOP_OF_USED_PILE);
    }

    private boolean Hits(String shooter, String weapon, String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(shooter), scn.GetLSCard(target));
        scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard(weapon));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard(weapon), "Fire");
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard(target))) scn.DSChooseCard(scn.GetLSCard(target));
        StepUntil(scn, () -> scn.GetLSCard(target).isHit() || scn.IsReachedPowerSegment());
        return scn.GetLSCard(target).isHit();
    }

    @Test
    public void CorporalOberkAddsOneToTotalWeaponDestinyWhenFiringScoutBlaster() {
        //test1: against defense value 2 a destiny of 2 is enough, 1 is not; test2: another scout needs 3
        assertEquals(2, GetScenario().GetLSCard("dodonna").getBlueprint().getAbility(), 0.01);
        assertTrue(Hits("oberk", "blaster", "dodonna", 2)); //test1
        assertFalse(Hits("oberk", "blaster", "dodonna", 1));
        assertFalse(Hits("scout", "blaster", "dodonna", 2)); //test2
    }

    @Test
    public void CorporalOberkAddsTwoToTotalWeaponDestinyWhenTargetingAlienWithScoutBlaster() {
        //test1: against defense value 3 a destiny of 2 is enough, 1 is not; test2: another scout
        assertTrue(Hits("oberk", "blaster", "momaw", 2)); //test1
        assertFalse(Hits("oberk", "blaster", "momaw", 1));
        assertFalse(Hits("scout", "blaster", "momaw", 2)); //test2
    }

    @Test
    public void CorporalOberkAddsNothingWhenFiringAnotherBlaster() {
        assertTrue(Hits("oberk", "imperial", "luke", 5));
        assertFalse(Hits("oberk", "imperial", "luke", 4));
        assertTrue(Hits("oberk", "blaster", "luke", 4));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) Step(scn);
        assertTrue(Offered(scn, player, card, text));
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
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
