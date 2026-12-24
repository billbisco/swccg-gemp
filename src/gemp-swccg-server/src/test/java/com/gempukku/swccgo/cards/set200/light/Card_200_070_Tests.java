package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_070_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pistol", "200_70");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("greedo", "204_42"); // Greedo
                    put("tagge", "1_178"); // General Tagge (defense value 3)
                    put("thrawn", "10_40"); // Grand Admiral Thrawn (defense value 4)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HansHeavyBlasterPistolStatsAreCorrect() {
        /**
         * Title: Han's Heavy Blaster Pistol
         * Side: Light
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Icons: Weapon, Virtual Set 0
         * Keywords: Blaster
         * Persona: Hans Heavy Blaster Pistol
         * Set: Virtual Set 0
         * Lore: BlasTech DL-44 heavy blaster pistol. Short range, but relatively powerful. Carries energy for 25 shots. Illegal or restricted in most systems.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("pistol").getBlueprint();

        assertEquals("Han's Heavy Blaster Pistol", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals("BlasTech DL-44 heavy blaster pistol. Short range, but relatively powerful. Carries energy for 25 shots. Illegal or restricted in most systems.", card.getLore());
        assertTrue(card.hasPersona(Persona.HANS_HEAVY_BLASTER_PISTOL));
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    private VirtualTableScenario Start(boolean armed) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("han"));
        if (armed) scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("pistol"));
        return scn;
    }

    @Test
    public void HansHeavyBlasterPistolDeploysOnHanOnly() {
        var scn = Start(false);
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pistol"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("pistol"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("han"), scn.GetLSCard("pistol")));
    }

    @Test
    public void HansHeavyBlasterPistolStopsBattlesAtSameSiteFromBeingCanceled() {
        //test1: the opponent cannot cancel the battle at that site; test2: without the pistol; test3: at another site
        for (int test = 1; test <= 3; test++) {
            var scn = Start(test != 2);
            var site = test == 3 ? scn.GetLSStartingLocation() : scn.GetLSCard("dunes");
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("tagge"));
            StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
            scn.LSInitiateBattle(site);
            assertEquals(test == 1, scn.game().getModifiersQuerying().mayNotCancelBattle(scn.gameState(), VirtualTableScenario.DS, site));
        }
    }

    @Test
    public void HansHeavyBlasterPistolCancelsGreedosGameTextHere() {
        //test1: here; test2: at another site; test3: other characters keep theirs
        for (boolean here : new boolean[]{true, false}) {
            var scn = Start(true);
            var greedo = scn.GetDSCard("greedo");
            scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("tagge"));
            scn.MoveCardsToLocation(here ? scn.GetLSCard("dunes") : scn.GetLSStartingLocation(), greedo);
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(here, greedo.isGameTextCanceled()); //test1 //test2
            assertFalse(scn.GetDSCard("tagge").isGameTextCanceled()); //test3
        }
    }

    private void FireAt(VirtualTableScenario scn, String target, int destiny) {
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("pistol"), "Fire");
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard(target))) scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
    }

    private boolean HitInBattle(int destiny) {
        var scn = Start(true);
        var dunes = scn.GetLSCard("dunes");
        scn.MoveCardsToLocation(dunes, scn.GetDSCard("tagge"), scn.GetDSCard("thrawn"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dunes);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("pistol"), "Fire");
        FireAt(scn, "thrawn", destiny);
        if (scn.GetDSCard("thrawn").isHit()) assertEquals(0, scn.GetForfeit(scn.GetDSCard("thrawn")));
        return scn.GetDSCard("thrawn").isHit();
    }

    @Test
    public void HansHeavyBlasterPistolHitsWhenDestinyPlusTwoIsMoreThanDefenseValue() {
        assertTrue(HitInBattle(3));
        assertFalse(HitInBattle(2));
    }

    @Test
    public void HansHeavyBlasterPistolMayFireDuringYourControlPhaseOncePerGame() {
        //test1: hits a character here; test2: once per game; test3: not in opponent's control phase
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("tagge"), scn.GetDSCard("thrawn"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("pistol"))); //test3
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        FireAt(scn, "tagge", 5);
        assertTrue(scn.GetDSCard("tagge").isHit() || scn.GetDSCard("tagge").getZone().isLifeForce() || !scn.GetDSCard("tagge").getZone().isInPlay()); //test1
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("pistol"))); //test2
    }

    @Test
    public void HansHeavyBlasterPistolDoesNotFireInControlPhaseWithoutTarget() {
        var scn = Start(true);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("pistol")));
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
