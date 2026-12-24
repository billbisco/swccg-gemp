package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "217_46");
                    put("hut", "1_134"); // Tatooine: Obi-Wan's Hut
                    put("journal", "10_15"); // Obi-Wan's Journal
                    put("gift", "1_82"); // Gift Of The Mentor
                    put("fallen", "13_45"); // Weapon Of A Fallen Mentor
                    put("cape", "1_57"); // Obi-Wan's Cape
                    put("ben", "1_21"); // Obi-Wan Kenobi (no Jedi Master)
                    put("knight", "13_33"); // Obi-Wan Kenobi, Jedi Knight ([Episode I])
                    put("yoda", "207_10"); // Yoda (a Jedi Master)
                    put("luke", "1_19"); // Luke Skywalker
                    put("communing", "216_24"); // Communing
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader (a Dark Jedi)
                    put("storm", "1_194"); // Stormtrooper
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ReturnOfAJediStatsAreCorrect() {
        /**
         * Title: Return Of A Jedi
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 3
         * Icons: Interrupt, Virtual Set 17
         * Set: Virtual Set 17
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Return Of A Jedi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.getGameText().startsWith("Unless a Jedi Master 'communing,' choose: USED:"));
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table(String communing) {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetLSCard("communing"));
        scn.StartGame();
        if (!communing.isEmpty()) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
            scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard(communing));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void ReturnOfAJediUsedTakesNamedCardIntoHandFromReserveDeck() {
        //test1: Obi-Wan's Hut, Obi-Wan's Journal, "mentor" in title; test2: no other card; test3: a Used Interrupt
        var scn = Table("");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("hut"), scn.GetLSCard("journal"), scn.GetLSCard("gift"), scn.GetLSCard("fallen"), scn.GetLSCard("cape"));
        assertFalse(scn.LSPlayLostInterruptAvailable(scn.GetLSCard("card")));
        scn.LSPlayCard(scn.GetLSCard("card"));
        for (int i = 0; i < 10 && !LSMayChoose(scn, "hut"); i++) Step(scn);
        assertTrue(LSMayChoose(scn, "journal")); //test1
        assertTrue(LSMayChoose(scn, "gift"));
        assertTrue(LSMayChoose(scn, "fallen"));
        assertTrue(LSOnlySees(scn, "cape")); //test2
        scn.LSChooseCard(scn.GetLSCard("hut"));
        Settle(scn);
        assertInHand(scn.GetLSCard("hut"));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("card"))); //test3
    }

    @Test
    public void ReturnOfAJediMayNotBePlayedWhileJediMasterCommuning() {
        for (String communing : List.of("yoda", "ben")) {
            var scn = Table(communing);
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(communing.equals("ben"), scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        }
    }

    private VirtualTableScenario Battle(String communing, String light, String dark) {
        var scn = Table(communing);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(light), scn.GetDSCard(dark));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("weapons segment action"); i++) Step(scn);
        return scn;
    }

    private boolean MayAdd(String communing, String light, String dark) {
        return Offered(Battle(communing, light, dark), VirtualTableScenario.LS, "Add one battle destiny");
    }

    private boolean Offered(VirtualTableScenario scn, String player, String text) {
        return scn.ActionAvailable(player, scn.GetLSCard("card"), text);
    }

    @Test
    public void ReturnOfAJediLostAddsBattleDestinyWithNonEpisodeIObiWanWithDarkJediOrCommuning() {
        //test1: Obi-Wan with a Dark Jedi, or 'communing'; test2: not without a Dark Jedi, with [Episode I] Obi-Wan or another Jedi 'communing'; test3: not with a Jedi Master 'communing'
        assertTrue(MayAdd("", "ben", "vader")); //test1
        assertTrue(MayAdd("ben", "luke", "storm"));
        assertFalse(MayAdd("", "ben", "storm")); //test2
        assertFalse(MayAdd("", "knight", "vader"));
        assertFalse(MayAdd("knight", "luke", "vader"));
        assertFalse(MayAdd("yoda", "ben", "vader")); //test3
    }

    @Test
    public void ReturnOfAJediLostAddsExactlyOneBattleDestinyAndIsLost() {
        var scn = Battle("", "ben", "vader");
        int before = scn.GetLSBattleDestinyCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add one battle destiny");
        for (int i = 0; i < 20 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), "weapons segment action"); i++) Step(scn);
        assertEquals(before + 1, scn.GetLSBattleDestinyCount());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
