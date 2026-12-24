package com.gempukku.swccgo.cards.set211.dark;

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

public class Card_211_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "3_71");
                    put("han", "1_11");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("yours", "211_13");
                    put("dengar", "4_100");
                    put("ponda", "1_190");
                    put("cantina", "1_290");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HesAllYoursBountyHunterStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("yours").getBlueprint();

        assertEquals("He's All Yours, Bounty Hunter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Once Skywalker had taken the bait, Han was of no use to the Empire.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table(String... dark) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        for (String card : dark) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(card));
        scn.MoveCardsToDSHand(scn.GetDSCard("yours"));
        return scn;
    }

    private VirtualTableScenario Battle(boolean played, String... dark) {
        var scn = Table(dark);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        if (played) PlayOnDengar(scn);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    private void PlayOnDengar(VirtualTableScenario scn) {
        scn.DSPlayCard(scn.GetDSCard("yours"));
        if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("dengar"))) scn.DSChooseCard(scn.GetDSCard("dengar"));
        Settle(scn);
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("yours")));
        scn.LSPass();
    }

    @Test
    public void HesAllYoursBountyHunterLetsYourBountyHunterDrawOneBattleDestinyIfUnableToOtherwise() {
        //test1: ability 2 alone draws none; test2: with the Interrupt one
        assertEquals(0, Battle(false, "dengar").GetDSBattleDestinyCount()); //test1
        assertEquals(1, Battle(true, "dengar").GetDSBattleDestinyCount()); //test2
    }

    @Test
    public void HesAllYoursBountyHunterTargetsOnlyYourBountyHunter() {
        var scn = Table("ponda");
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("yours")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dengar"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("yours")));
    }

    private VirtualTableScenario MovePhase(boolean played) {
        var scn = Table("dengar", "ponda");
        scn.SkipToPhase(Phase.CONTROL);
        if (played) PlayOnDengar(scn);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void HesAllYoursBountyHunterLetsYourBountyHunterMoveForFreeDuringYourMovePhase() {
        //test1: with no Force; test2: not another alien; test3: not without the Interrupt; test4: only this turn
        var scn = MovePhase(true);
        assertTrue(scn.DSMoveAvailable(scn.GetDSCard("dengar"))); //test1
        assertFalse(scn.DSMoveAvailable(scn.GetDSCard("ponda"))); //test2
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(scn.GetDSCard("dengar"))); //test4
        assertFalse(MovePhase(false).DSActionAvailable("Move")); //test3
    }

    private VirtualTableScenario Targeted(boolean captive, String target) {
        var scn = Table("dengar", "ponda");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        if (captive) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
            scn.CaptureCardWith(scn.GetDSCard("dengar"), scn.GetLSCard("han"));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Fire");
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        for (int i = 0; i < 80 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("yours"), "Cancel") && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void HesAllYoursBountyHunterCancelsWeaponTargetingYourBountyHunterEscortingACaptive() {
        //test1: he is not hit; test2: a Lost Interrupt; test3: declined, he is hit
        var scn = Targeted(true, "dengar");
        scn.DSPlayCard(scn.GetDSCard("yours"), "Cancel");
        Settle(scn);
        assertFalse(scn.GetDSCard("dengar").isHit()); //test1
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("yours"))); //test2
        scn = Targeted(true, "dengar");
        assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("yours"), "Cancel"));
        scn.DSPass();
        Settle(scn);
        assertTrue(scn.GetDSCard("dengar").isHit()); //test3
    }

    @Test
    public void HesAllYoursBountyHunterDoesNotCancelOtherWeaponTargeting() {
        //test1: a bounty hunter without a captive; test2: another alien
        assertTrue(Targeted(false, "dengar").GetDSCard("dengar").isHit()); //test1
        assertTrue(Targeted(true, "ponda").GetDSCard("ponda").isHit()); //test2
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }
}
