package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1111_11"); // Obi-Wan Kenobi, Jedi Knight
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("koresh", "223_13");
                    put("burg", "217_5"); // Burg (mercenary)
                    put("grummgar", "217_11"); // Grummgar (mercenary)
                    put("storm", "1_194");
                    put("xizor", "10_45"); // Prince Xizor (gangster)
                    put("fett", "105_4"); // Boba Fett (bounty hunter)
                    put("maintenance", "13_59"); // Boba Fett, Bounty Hunter ([Maintenance])
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GorKoreshStatsAreCorrect() {
        /**
         * Title: Gor Koresh
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 2
         * Forfeit: 5
         * Icons: Alien, Warrior, Virtual Set 23
         * Keywords: Gambler, Information Broker
         * Species: Abyssin
         * Set: Virtual Set 23
         * Lore: Abyssin gambler and information broker.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("koresh").getBlueprint();

        assertEquals("Gor Koresh", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Abyssin gambler and information broker.", card.getLore());
        assertEquals(Species.ABYSSIN, card.getSpecies());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.INFORMATION_BROKER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void GorKoreshMakesYourMercenariesPowerPlusOneHere() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("burg"), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("grummgar"));
        int burg = scn.GetPower(scn.GetDSCard("burg")), storm = scn.GetPower(scn.GetDSCard("storm")), grummgar = scn.GetPower(scn.GetDSCard("grummgar"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("koresh"));
        assertEquals(burg + 1, scn.GetPower(scn.GetDSCard("burg")));
        assertEquals(storm, scn.GetPower(scn.GetDSCard("storm")));
        assertEquals(grummgar, scn.GetPower(scn.GetDSCard("grummgar")));
    }

    private boolean ObiWanMayCancel(String companion, boolean koresh) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obiwan"), scn.GetDSCard(companion));
        if (koresh) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("koresh"));
        scn.EnsureLSForcePile(4);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        boolean drawn = false;
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("obiwan"), "Cancel")) return true;
            drawn |= scn.GetDSTotalDestiny() > 0;
            Step(scn);
        }
        assertTrue(drawn);
        return false;
    }

    @Test
    public void GorKoreshStopsOpponentFromCancelingYourBattleDestinyWhereYouHaveGangsterOrBountyHunter() {
        //test1: gangster or bounty hunter; test2: neither; test3: a [Maintenance] bounty hunter; test4: without Gor Koresh
        assertFalse(ObiWanMayCancel("xizor", true)); //test1
        assertFalse(ObiWanMayCancel("fett", true));
        assertTrue(ObiWanMayCancel("storm", true)); //test2
        assertTrue(ObiWanMayCancel("maintenance", true)); //test3
        assertTrue(ObiWanMayCancel("xizor", false)); //test4
    }

    private VirtualTableScenario Deploy() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("koresh"));
        DSReady(scn, 10);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("burg"), scn.GetDSCard("grummgar"), scn.GetDSCard("storm"));
        scn.DSDeployCard(scn.GetDSCard("koresh"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("koresh"), "mercenary");
        return scn;
    }

    @Test
    public void GorKoreshDeploysMercenaryHereFromReserveDeckWhenDeployed() {
        var scn = Deploy();
        scn.DSUseCardAction(scn.GetDSCard("koresh"), "mercenary");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "burg"));
        assertTrue(DSMayChoose(scn, "grummgar"));
        assertTrue(DSOnlySees(scn, "storm"));
        scn.DSChooseCard(scn.GetDSCard("burg"));
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("burg"));
    }

    @Test
    public void GorKoreshMayDeclineToDeployMercenary() {
        var scn = Deploy();
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("burg"), scn.GetDSCard("grummgar"));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
