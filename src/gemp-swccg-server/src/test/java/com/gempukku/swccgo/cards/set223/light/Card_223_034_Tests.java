package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("choke", "223_34");
                    put("audience", "6_81"); // Jabba's Palace: Audience Chamber
                    put("luke", "1_19");
                    put("son", "4_1"); // Son Of Skywalker (ability 5)
                    put("beru", "1_72"); // Beru Stew (destiny 4)
                    put("combined", "1_75"); // Combined Attack (destiny 4)
                    put("let", "2_53"); // Let The Wookiee Win (destiny 5)
                    put("wolfman", "1_30"); // Shistavanen Wolfman
                }},
                new HashMap<>() {{
                    put("nsp", "6_157"); // None Shall Pass
                    put("bar", "213_25"); // First Light: Bar
                    put("firstLight", "221_19"); // First Light
                    put("yavin4", "1_296");
                    put("tagge", "1_178"); // General Tagge (ability 3)
                    put("st1", "1_194");
                    put("thrawn", "10_40"); // Grand Admiral Thrawn (ability 4)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ChokeStatsAreCorrect() {
        /**
         * Title: Choke
         * Side: Light
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Interrupt, Jabbas Palace, Virtual Set 23
         * Set: Virtual Set 23
         * Lore: Reaching out with the Force, Luke rendered Ortugg unconscious without doing the Gamorrean any actual harm.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("choke").getBlueprint();

        assertEquals("Choke", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Reaching out with the Force, Luke rendered Ortugg unconscious without doing the Gamorrean any actual harm.", card.getLore());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("audience"));
        scn.MoveCardsToLSHand(scn.GetLSCard("choke"));
        return scn;
    }

    @Test
    public void ChokeCancelsNoneShallPass() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("nsp"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetLSCard("audience"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("nsp"), "");
        scn.DSPlayCard(scn.GetDSCard("nsp"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("choke"), "Cancel");
        scn.LSPlayCard(scn.GetLSCard("choke"), "Cancel");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("audience"), scn.GetLSCard("luke"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("choke"), scn.GetDSCard("nsp"));
    }

    private VirtualTableScenario BattleAt(PhysicalCardImpl site, VirtualTableScenario scn, String... dark) {
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        for (String card : dark) scn.MoveCardsToLocation(site, scn.GetDSCard(card));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 10 && !scn.AwaitingDSWeaponsSegmentActions() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("choke"), "Cancel game text"); i++) Step(scn);
        return scn;
    }

    private void CancelsTaggesText(VirtualTableScenario scn, PhysicalCardImpl site) {
        var choke = scn.GetLSCard("choke");
        var tagge = scn.GetDSCard("tagge");
        BattleAt(site, scn, "tagge", "st1", "thrawn");
        scn.LSPlayCard(choke, "Cancel game text");
        assertTrue(scn.LSHasCardChoicesAvailable(tagge, scn.GetDSCard("st1"))); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("thrawn"), scn.GetLSCard("luke")));
        scn.LSChooseCard(tagge);
        scn.PassAllResponses();
        assertTrue(tagge.isGameTextCanceled()); //test2
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) Step(scn);
        assertFalse(tagge.isGameTextCanceled()); //test3
    }

    @Test
    public void ChokeCancelsGameTextInBattleAtJabbasPalaceSite() {
        //test1: characters of ability less than 4 in the battle; test2: game text canceled; test3: until the battle ends
        var scn = Start();
        CancelsTaggesText(scn, scn.GetLSCard("audience"));
    }

    @Test
    public void ChokeCancelsGameTextInBattleAtFirstLightSite() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("firstLight"));
        scn.MoveLocationToTable(scn.GetDSCard("bar"));
        CancelsTaggesText(scn, scn.GetDSCard("bar"));
    }

    @Test
    public void ChokeDoesNotCancelGameTextInOtherBattles() {
        //test1: at another site; test2: no one of ability less than 4
        var scn = Start();
        BattleAt(scn.GetLSStartingLocation(), scn, "tagge", "thrawn");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("choke"), "Cancel game text")); //test1
        scn = Start();
        BattleAt(scn.GetLSCard("audience"), scn, "thrawn");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("choke"), "Cancel game text")); //test2
    }

    @Test
    public void ChokeTakesInterruptOfDestinyFourWithCharacterOfAbilityFive() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("son"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("beru"), scn.GetLSCard("let"), scn.GetLSCard("combined"), scn.GetLSCard("wolfman"));
        scn.LSPlayCard(scn.GetLSCard("choke"), "Take an Interrupt");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("beru")));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("combined")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("let")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("wolfman")));
        scn.LSChooseCard(scn.GetLSCard("beru"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("beru"));
    }

    @Test
    public void ChokeTakesNoInterruptWithoutYourCharacterOfAbilityFive() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("choke"), "Take an Interrupt"));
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
