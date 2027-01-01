package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_179_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("luke", "1_19");
                    put("senateLS", "12_75"); // Coruscant: Galactic Senate
                }},
                new HashMap<>() {{
                    put("motti", "601_179");
                    put("chiraneau", "9_97"); // Admiral Chiraneau
                    put("kuat", "7_286"); // Kuat
                    put("yards", "7_232"); // Kuat Drive Yards
                    put("yardsV", "200_111"); // Kuat Drive Yards (Virtual Set 0)
                    put("yardsLegacy", "601_193"); // Kuat Drive Yards ([Virtual Block 4])
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("devastator", "1_301");
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tie", "1_304");
                    put("yavin4", "1_296");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AdmiralMottiStatsAreCorrect() {
        /**
         * Title: Admiral Motti
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Imperial, Pilot, Warrior, Legacy Block 1
         * Keywords: Admiral, Commander, Leader
         * Persona: Motti
         * Set: Virtual Block 1
         * Lore: Senior Navy Commander of Death Star. Believes in technology. Ridiculed the Force. Ambitious leader. Promoted due to support of New Order, not military skills. Hates Vader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("motti").getBlueprint();

        assertEquals("Admiral Motti", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Senior Navy Commander of Death Star. Believes in technology. Ridiculed the Force. Ambitious leader. Promoted due to support of New Order, not military skills. Hates Vader.", card.getLore());
        assertTrue(card.hasPersona(Persona.MOTTI));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveLocationToTable(scn.GetDSCard("kuat"));
        return scn;
    }

    private VirtualTableScenario StartWithMotti() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"));
        return scn;
    }

    @Test
    public void AdmiralMottiAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("tie"));
        int before = scn.GetPower(scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("motti"));
        assertEquals(before + 2, scn.GetPower(scn.GetDSCard("tie")));
    }

    private int DrainWithChiraneau(boolean motti) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("chiraneau"));
        if (motti) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"));
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, scn.GetDSCard("yavin4"));
    }

    @Test
    public void AdmiralMottiKeepsChiraneauFromModifyingYourForceDrains() {
        int modified = DrainWithChiraneau(false);
        assertEquals(modified - 1, DrainWithChiraneau(true));
    }

    private boolean MayAlterYards(boolean motti) {
        var scn = Start();
        scn.AttachCardsTo(scn.GetDSCard("kuat"), scn.GetDSCard("yards"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        if (motti) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.LSCardPlayAvailable(scn.GetLSCard("alter"));
    }

    @Test
    public void AdmiralMottiMakesKuatDriveYardsImmuneToAlter() {
        assertTrue(MayAlterYards(false));
        assertFalse(MayAlterYards(true));
    }

    private float Immunity(VirtualTableScenario scn, String ship) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard(ship));
    }

    private void CheckStarDestroyers(VirtualTableScenario scn, int bonus) {
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("devastator"), scn.GetDSCard("destroyer"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetDSCard("kuat"), scn.GetDSCard("yards"));
        assertEquals(9 + bonus, scn.GetPower(scn.GetDSCard("devastator")));
        assertEquals(4 + bonus / 2, Immunity(scn, "devastator"), scn.epsilon);
        assertEquals(8, scn.GetPower(scn.GetDSCard("destroyer")));
        assertEquals(4, Immunity(scn, "destroyer"), scn.epsilon);
        assertEquals(1, scn.GetPower(scn.GetDSCard("tie")));
    }

    @Test
    public void AdmiralMottiMakesUniqueStarDestroyersPowerPlusTwoAndImmunityPlusOne() {
        //test1: unique Star Destroyers only; test2: not without Motti
        CheckStarDestroyers(StartWithMotti(), 2); //test1
        CheckStarDestroyers(Start(), 0); //test2
    }

    @Test
    public void AdmiralMottiDoesNotHelpStarDestroyersWithYourSenateOnTable() {
        //test1: your Senate; test2: opponent's Senate does not matter
        var scn = StartWithMotti();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        CheckStarDestroyers(scn, 0); //test1
        scn = StartWithMotti();
        scn.MoveLocationToTable(scn.GetLSCard("senateLS"));
        CheckStarDestroyers(scn, 2); //test2
    }

    @Test
    public void AdmiralMottiDeploysKuatDriveYardsOncePerGame() {
        //test1: not the [Virtual Block 4] one; test2: once per game
        var scn = StartWithMotti();
        var motti = scn.GetDSCard("motti");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(motti, "Deploy Kuat Drive Yards");
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("yards")));
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("yardsV")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("yardsLegacy"))); //test1
        scn.DSChooseCard(scn.GetDSCard("yardsV"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("yardsV"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(motti, "Deploy")); //test2
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }
}
