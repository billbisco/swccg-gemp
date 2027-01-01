package com.gempukku.swccgo.cards.set217.dark;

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

public class Card_217_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rifle", "1_153"); // Blaster Rifle
                    put("trooper", "1_28"); // Rebel Trooper
                    put("rifle2", "1_153");
                }},
                new HashMap<>() {{
                    put("wat", "217_25");
                    put("gunray", "12_112"); // Nute Gunray, Republic
                    put("maul", "12_101"); // Darth Maul, Young Apprentice
                    put("vader", "1_168");
                    put("droid", "12_104"); // Destroyer Droid
                    put("droid2", "12_104");
                    put("droidekas", "208_42"); // Where Are Those Droidekas?! (V)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WatTamborStatsAreCorrect() {
        /**
         * Title: Wat Tambor
         * Side: Dark
         * Type: Republic
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 4
         * Forfeit: 5
         * Uniqueness: UNIQUE
         * Icons: Republic, Separatist, Episode I, Virtual Set 17
         * Keywords: Leader
         * Set: Virtual Set 17
         * Lore: Skakoan leader. Trade Federation. Techno Union.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("wat").getBlueprint();

        assertEquals("Wat Tambor", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Skakoan leader. Trade Federation. Techno Union.", card.getLore());
        assertEquals(Species.SKAKOAN, card.getSpecies());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.REPUBLIC)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.REPUBLIC, Icon.SEPARATIST, Icon.EPISODE_I, Icon.VIRTUAL_SET_17)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.LEADER)));
    }

    private VirtualTableScenario Aim(boolean elsewhere, String... companions) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("gunray"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(elsewhere ? scn.GetLSStartingLocation() : site, scn.GetDSCard("wat"));
        for (String companion : companions) scn.MoveCardsToLocation(site, scn.GetDSCard(companion));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        return scn;
    }

    private void ChooseTarget(VirtualTableScenario scn) {
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("rifle"), "Fire");
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("vader")));
    }

    @Test
    public void WatTamborProtectsYourRepublicCharactersFromWeaponsWhilePresenceDroidPresentWithThem() {
        //test1: Republic characters; test2: others may be targeted
        var scn = Aim(false, "droid");
        ChooseTarget(scn);
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("wat"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("gunray")));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("droid"))); //test2
    }

    @Test
    public void WatTamborProtectsYourRepublicCharactersAtOtherLocations() {
        var scn = Aim(true, "droid");
        ChooseTarget(scn);
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("gunray")));
    }

    @Test
    public void WatTamborDoesNotProtectWithoutPresenceDroidPresent() {
        var scn = Aim(false);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("droid"));
        ChooseTarget(scn);
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("wat")));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("gunray")));
    }

    @Test
    public void WatTamborProtectsUntilEachPresenceDroidPresentIsHit() {
        //test1: the only one is 'hit'; test2: one of two is 'hit'
        for (boolean both : new boolean[]{false, true}) {
            var scn = both ? Aim(false, "droid", "droid2") : Aim(false, "droid");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
            scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("rifle2"));
            ChooseTarget(scn);
            scn.PrepareLSDestiny(6);
            scn.LSChooseCard(scn.GetDSCard("droid"));
            StepUntil(scn, () -> scn.GetDSCard("droid").isHit());
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("rifle2"), "Fire");
            scn.LSUseCardAction(scn.GetLSCard("rifle2"), "Fire");
            StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("vader")));
            assertEquals(!both, mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("gunray")));
            assertEquals(!both, mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("wat")));
        }
    }

    private int LukesDefense(String companion) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("droidekas"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("droid"));
        if (companion != null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(companion));
        return scn.GetDefense(scn.GetLSCard("luke"));
    }

    @Test
    public void WatTamborIsIgnoredByWhereAreThoseDroidekas() {
        assertEquals(4 - 1, LukesDefense(null));
        assertEquals(4 - 1, LukesDefense("wat"));
        assertEquals(4, LukesDefense("maul"));
    }

    @Test
    public void WatTamborDrawsTwoCardsFromReserveDeckOncePerGame() {
        //test1: two cards; test2: not again, also not in a later turn
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("wat"));
        scn.SkipToPhase(Phase.CONTROL);
        int hand = scn.GetDSHandCount();
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSUseCardAction(scn.GetDSCard("wat"), "Draw two");
        Settle(scn);
        assertEquals(hand + 2, scn.GetDSHandCount()); //test1
        assertEquals(reserve - 2, scn.GetDSReserveDeckCount());
        StepUntil(scn, scn::AwaitingDSControlPhaseActions);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("wat"), "Draw two")); //test2
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("wat"), "Draw two"));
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
