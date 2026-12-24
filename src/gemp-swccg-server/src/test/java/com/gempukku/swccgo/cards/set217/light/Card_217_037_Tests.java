package com.gempukku.swccgo.cards.set217.light;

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

public class Card_217_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hero", "217_37");
                    put("artoo", "1_24");
                    put("arfive", "2_15");
                    put("threepio", "1_5");
                    put("luke", "1_19");
                    put("guest", "5_80");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("droid", "2_101");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HeroOfAThousandDevicesStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hero").getBlueprint();

        assertEquals("Hero Of A Thousand Devices", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Left to his own devices, Artoo used his spunk and creativity to save his companions' lives time and time again.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int LSTotalPower(boolean effect, boolean walkway, String here, String related) {
        var scn = Start();
        var site = walkway ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetLSCard("guest"));
        if (effect) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("hero"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("storm"));
        for (String card : here.split(" ")) if (!card.isEmpty()) scn.MoveCardsToLocation(site, card.equals("droid") ? scn.GetDSCard(card) : scn.GetLSCard(card));
        for (String card : related.split(" ")) if (!card.isEmpty()) scn.MoveCardsToLocation(scn.GetLSCard("guest"), card.equals("droid") ? scn.GetDSCard(card) : scn.GetLSCard(card));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetLSTotalPower();
    }

    @Test
    public void HeroOfAThousandDevicesAddsOneInBattleWithYourDroidPresentWithAScompLink() {
        //test1: the droid here; test2: a site with no Scomp link; test3: no droid here; test4: the opponent's droid
        assertEquals(LSTotalPower(false, true, "artoo", "") + 1, LSTotalPower(true, true, "artoo", "")); //test1
        assertEquals(LSTotalPower(false, false, "artoo", ""), LSTotalPower(true, false, "artoo", "")); //test2
        assertEquals(3, LSTotalPower(true, true, "", "artoo")); //test3
        assertEquals(3, LSTotalPower(true, true, "droid", "")); //test4
    }

    @Test
    public void HeroOfAThousandDevicesAddsThreeWithYourOtherDroidPresentWithAScompLinkAtARelatedLocation() {
        //test1: the other droid at a related site; test2: at the same site; test3: the opponent's droid at the related site
        int without = LSTotalPower(false, true, "artoo", "arfive");
        assertEquals(without + 3, LSTotalPower(true, true, "artoo", "arfive")); //test1
        assertEquals(LSTotalPower(false, true, "artoo arfive", "") + 1, LSTotalPower(true, true, "artoo arfive", "")); //test2
        assertEquals(without + 1, LSTotalPower(true, true, "artoo", "droid")); //test3
    }

    @Test
    public void HeroOfAThousandDevicesDeploysAnRUnitDroidFromReserveDeckOncePerGame() {
        //test1: an R-unit droid, no other droid; test2: once per game, also not on a later turn
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("hero"));
        scn.SkipToLSTurn();
        LSReady(scn, 8);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("artoo"), scn.GetLSCard("arfive"), scn.GetLSCard("threepio"));
        scn.LSUseCardAction(scn.GetLSCard("hero"), "Deploy");
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("arfive"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("threepio")));
        scn.LSChooseCard(scn.GetLSCard("artoo"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        Settle(scn);
        assertTrue(scn.CardsAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("artoo")));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("hero"), "Deploy")); //test2
    }

    @Test
    public void HeroOfAThousandDevicesIsImmuneToAlter() {
        assertTrue(GetScenario().GetLSCard("hero").getBlueprint().isImmuneToCardTitle(Title.Alter));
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

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }
}
