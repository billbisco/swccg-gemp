package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sabine", "223_46");
                    put("ahsoka", "211_59"); // Ahsoka Tano
                    put("ezra", "210_14"); // Ezra Bridger
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("art", "219_20"); // Thrawn's Art Collection
                    put("painting", "1_304");
                    put("sculpture", "1_308");
                    put("vaderpw", "108_6"); // Darth Vader With Lightsaber (permanent weapon)
                    put("barrier", "1_249"); // Imperial Barrier
                    put("st1", "1_194");
                    put("st2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SabinePadawanLearnerStatsAreCorrect() {
        /**
         * Title: Sabine, Padawan Learner
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 4
         * Ability: 4
         * Armor: 5
         * Forfeit: 6
         * Icons: Rebel, Pilot, Warrior, Virtual Set 23
         * Keywords: Female, Padawan
         * Species: Mandalorian
         * Persona: Sabine
         * Set: Virtual Set 23
         * Lore: Female Mandalorian. Padawan.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("sabine").getBlueprint();

        assertEquals("Sabine, Padawan Learner", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Female Mandalorian. Padawan.", card.getLore());
        assertEquals(Species.MANDALORIAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.SABINE));
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.PADAWAN);
        }});
    }

    private VirtualTableScenario Start(boolean artwork) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("art"));
        if (artwork) scn.StackCardsOn(scn.GetDSCard("art"), scn.GetDSCard("painting"), scn.GetDSCard("sculpture"));
        return scn;
    }

    private VirtualTableScenario DeploySabine(boolean artwork) {
        var scn = Start(artwork);
        scn.MoveCardsToLSHand(scn.GetLSCard("sabine"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("sabine"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        return scn;
    }

    @Test
    public void SabinePadawanLearnerMayChooseArtworkCardToBeLostWhenDeployed() {
        //test1: optional, you choose one; test2: not without an artwork card
        var scn = DeploySabine(true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("sabine"), "artwork");
        scn.LSUseCardAction(scn.GetLSCard("sabine"), "artwork");
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("painting")));
        scn.LSChooseCard(scn.GetDSCard("sculpture"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("sculpture")); //test1
        assertInZone(Zone.STACKED, scn.GetDSCard("painting"));
        var empty = DeploySabine(false);
        assertFalse(OfferedUntil(empty, VirtualTableScenario.LS, empty.GetLSCard("sabine"), "artwork", empty::AwaitingDSDeployPhaseActions)); //test2
    }

    private boolean ArtworkOfferedAfterBattle(boolean lightWins, boolean sabineBattles) {
        var scn = Start(true);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), lightWins ? scn.GetDSCard("st1") : scn.GetDSCard("vaderpw"));
        if (sabineBattles) scn.MoveCardsToLocation(site, scn.GetLSCard("sabine"));
        else {
            scn.MoveCardsToLSHand(scn.GetLSCard("sabine"));
            scn.MoveCardsToDSHand(scn.GetDSCard("barrier"));
        }
        if (!lightWins) scn.MoveCardsToLocation(site, scn.GetDSCard("st2"), scn.GetDSCard("st1"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(5);
        if (!sabineBattles) {
            scn.SkipToPhase(Phase.DEPLOY);
            scn.LSDeployCard(scn.GetLSCard("sabine"));
            scn.LSChooseCard(site);
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("barrier"), "");
            scn.DSPlayCard(scn.GetDSCard("barrier"));
            scn.PassAllResponses();
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertEquals(sabineBattles, scn.IsParticipatingInBattle(scn.GetLSCard("sabine")));
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("sabine"), "artwork", () -> !scn.IsActiveBattle());
    }

    @Test
    public void SabinePadawanLearnerMayChooseArtworkCardWhenSheWonBattle() {
        //test1: she won; test2: she lost; test3: her side won, but she was not in the battle
        assertTrue(ArtworkOfferedAfterBattle(true, true)); //test1
        assertFalse(ArtworkOfferedAfterBattle(false, true)); //test2
        assertFalse(ArtworkOfferedAfterBattle(true, false)); //test3
    }

    private int ForceLostWhenHitBy(String shooter) {
        var scn = Start(false);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("sabine"), scn.GetLSCard("luke"), scn.GetDSCard("st1"), scn.GetDSCard("st2"));
        scn.AttachCardsTo(scn.GetLSCard(shooter), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("blaster"), "Fire");
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("st1"));
        int lost = 0;
        for (int i = 0; i < 40 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (scn.AwaitingDSForceLossPayment()) lost++;
            Step(scn);
        }
        assertTrue(scn.GetDSCard("st1").isHit());
        return lost;
    }

    @Test
    public void SabinePadawanLearnerMakesOpponentLoseTwoForceWhenSheHitsCharacter() {
        assertEquals(2, ForceLostWhenHitBy("sabine"));
        assertEquals(0, ForceLostWhenHitBy("luke"));
    }

    private int BattleDestinyWith(String companion) {
        var scn = Start(false);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("sabine"), scn.GetLSCard(companion), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        int best = 0;
        for (int i = 0; i < 30 && !scn.IsReachedDamageSegment(); i++) {
            Step(scn);
            if (scn.IsActiveBattle()) best = Math.max(best, scn.GetLSTotalDestiny());
        }
        return best;
    }

    @Test
    public void SabinePadawanLearnerAddsOneToTotalBattleDestinyWithAhsokaOrEzra() {
        int alone = BattleDestinyWith("luke");
        assertTrue(alone > 0);
        assertEquals(alone + 1, BattleDestinyWith("ahsoka"));
        assertEquals(alone + 1, BattleDestinyWith("ezra"));
    }

    @Test
    public void SabinePadawanLearnerIsImmuneToPermanentWeapons() {
        var scn = Start(false);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("sabine"), scn.GetLSCard("luke"), scn.GetDSCard("vaderpw"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("vaderpw"), "Fire");
        scn.DSUseCardAction(scn.GetDSCard("vaderpw"), "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("trooper")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("sabine")));
    }

    @Test
    public void SabinePadawanLearnerImmuneToAttritionLessThanThree() {
        var scn = Start(false);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("sabine"));
        assertEquals(3, ImmunityOf(scn, scn.GetLSCard("sabine")), scn.epsilon);
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
