package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("anakin", "15_2");
                    put("rey", "204_9");
                    put("han", "1_11");
                    put("family", "217_50");
                    put("artoo", "1_24");
                }},
                new HashMap<>() {{
                    put("lightning", "227_8");
                    put("emperor", "9_109");
                    put("vader", "1_168");
                    put("cantina", "1_290");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DarkLightningStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lightning").getBlueprint();

        assertEquals("Dark Lightning", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table(String target, String dark) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(dark), scn.GetLSCard(target));
        scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private int LostTo(VirtualTableScenario scn, String target, int destiny) {
        scn.PrepareDSDestiny(destiny);
        int before = scn.GetLSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("lightning"));
        scn.DSChooseCard(scn.GetLSCard(target));
        Settle(scn);
        return scn.GetLSLostPileCount() - before;
    }

    @Test
    public void DarkLightningCancelsGameTextForRemainderOfTurnIfDestinyPlusTwoExceedsAbility() {
        //test1: 2 + 2 against ability 3; test2: until the end of the turn; test3: a Used Interrupt; test4: nobody loses Force
        var scn = Table("han", "emperor");
        assertEquals(0, LostTo(scn, "han", 2)); //test4
        assertTrue(scn.GetLSCard("han").isGameTextCanceled()); //test1
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("lightning"))); //test3
        for (int i = 0; i < 100 && scn.GetCurrentPlayer().equals(VirtualTableScenario.DS); i++) Step(scn);
        assertEquals(VirtualTableScenario.LS, scn.GetCurrentPlayer());
        assertFalse(scn.GetLSCard("han").isGameTextCanceled()); //test2
    }

    @Test
    public void DarkLightningFailsIfDestinyPlusTwoOnlyEqualsAbility() {
        //test1: 2 + 2 against ability 4; test2: 3 + 2
        var scn = Table("luke", "emperor");
        assertEquals(0, LostTo(scn, "luke", 2)); //test1
        assertFalse(scn.GetLSCard("luke").isGameTextCanceled());
        scn = Table("luke", "emperor");
        assertEquals(1, LostTo(scn, "luke", 3)); //test2
        assertTrue(scn.GetLSCard("luke").isGameTextCanceled());
    }

    @Test
    public void DarkLightningMakesOpponentLoseOneForceIfTargetIsAnakinLukeOrRey() {
        for (String target : List.of("anakin", "luke", "rey")) assertEquals(1, LostTo(Table(target, "emperor"), target, 5));
    }

    @Test
    public void DarkLightningMakesOpponentLoseTwoForceWithASkywalkerEpicEventOnTable() {
        //test1: Luke; test2: Han still costs nothing
        for (String target : List.of("luke", "han")) {
            var scn = Table(target, "emperor");
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("family"));
            assertEquals(target.equals("luke") ? 2 : 0, LostTo(scn, target, 5)); //test1, test2
        }
    }

    @Test
    public void DarkLightningNeedsACharacterPresentWithYourDarkJediMaster() {
        //test1: with Vader only; test2: the Emperor at another site
        var scn = Table("luke", "vader");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("lightning"))); //test1
        scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("emperor"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("lightning"))); //test2
    }

    @Test
    public void DarkLightningMayTargetYourOwnCharacterAndADroid() {
        //test1: your Vader and a droid may be chosen, the Emperor himself may not
        var scn = Table("artoo", "emperor");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("lightning"));
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("vader"))); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("artoo")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("emperor")));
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

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }
}
