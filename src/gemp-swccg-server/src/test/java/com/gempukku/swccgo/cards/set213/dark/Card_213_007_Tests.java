package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_213_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker (defense value 4)
                    put("trooper", "1_28");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("enforcer", "213_7");
                    put("vos", "213_4"); // Dryden Vos
                    put("storm", "1_194");
                    put("palace", "6_162");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HylobonEnforcerStatsAreCorrect() {
        /**
         * Title: Hylobon Enforcer
         * Side: Dark
         * Type: Alien
         * Uniqueness: RESTRICTED_2
         * Destiny: 3
         * Deploy: 4
         * Power: 3
         * Ability: 2
         * Forfeit: 4
         * Icons: Alien, Permanent Weapon, Warrior, Virtual Set 13
         * Keywords: Crimson Dawn, Guard
         * Species: Hylobon
         * Set: Virtual Set 13
         * Lore: Crimson Dawn. Hylobon guard.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("enforcer").getBlueprint();

        assertEquals("Hylobon Enforcer", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Crimson Dawn. Hylobon guard.", card.getLore());
        assertEquals(Species.HYLOBON, card.getSpecies());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CRIMSON_DAWN);
            add(Keyword.GUARD);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int Paid(boolean opponentsSite, boolean vosHere) {
        var scn = Start();
        scn.MoveCardsToLocation(opponentsSite ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        if (vosHere) scn.MoveCardsToLocation(opponentsSite ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetDSCard("vos"));
        scn.MoveCardsToHand(scn.GetDSCard("enforcer"));
        DSReady(scn, 8);
        return DSPays(scn, "enforcer", opponentsSite ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation());
    }

    @Test
    public void HylobonEnforcerDeploysMinusOneToSameLocationAsVosAndToOpponentsSite() {
        //test1: your site without Vos; test2: with Vos; test3: opponent's site; test4: not cumulative
        assertEquals(4, Paid(false, false)); //test1
        assertEquals(3, Paid(false, true)); //test2
        assertEquals(3, Paid(true, false)); //test3
        assertEquals(3, Paid(true, true)); //test4
    }

    @Test
    public void HylobonEnforcerIsForfeitPlusOneAtSameOrRelatedLocationAsVosAndAtOpponentsSite() {
        //test1: your site; test2: Vos here; test3: Vos at a related site; test4: opponent's site
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("palace"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("enforcer"));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("enforcer"))); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vos"));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("enforcer"))); //test2
        assertTrue(scn.IsRelatedTo(scn.GetDSStartingLocation(), scn.GetDSCard("palace")));
        scn.MoveCardsToLocation(scn.GetDSCard("palace"), scn.GetDSCard("vos"));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("enforcer"))); //test3
        scn.MoveOutOfPlay(scn.GetDSCard("vos"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("enforcer"));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("enforcer"))); //test4
    }

    private VirtualTableScenario Fire(int destiny) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("enforcer"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("enforcer"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("luke"));
        Settle(scn);
        assertEquals(1, force - scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void HylobonEnforcerCancelsGameTextOfTargetForRemainderOfTurnIfDestinyPlusOneExceedsDefenseValue() {
        //test1: 4 + 1 exceeds 4; test2: not hit; test3: until end of turn
        var scn = Fire(4);
        assertTrue(scn.GetLSCard("luke").isGameTextCanceled()); //test1
        assertFalse(scn.GetLSCard("luke").isHit()); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.GetLSCard("luke").isGameTextCanceled()); //test3
    }

    @Test
    public void HylobonEnforcerMissesIfDestinyPlusOneDoesNotExceedDefenseValue() {
        var scn = Fire(3);
        assertFalse(scn.GetLSCard("luke").isGameTextCanceled());
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
}
