package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("stew", "4_72");
                    put("ownwalkway", "5_79");
                }},
                new HashMap<>() {{
                    put("walkway", "221_11");
                    put("malediction", "221_40");
                    put("vader", "1_168");
                    put("storm", "1_194");
                    put("sense", "1_267");
                }},
                30, 30, StartingSetup.LSStartingLocation("5_80"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ChasmWalkwayStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("walkway").getBlueprint();

        assertEquals("Cloud City: Chasm Walkway", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals("If Vader's Malediction on table and Vader alone here, opponent's Interrupts are Lost Interrupts.", card.getLocationDarkSideGameText());
        assertEquals("If you occupy, opponent's Chasm Walkway game text here is canceled. May not be converted.", card.getLocationLightSideGameText());
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("walkway"), Icon.LIGHT_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("walkway"), Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.CLOUD_CITY);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    private VirtualTableScenario Table(boolean malediction, String... here) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("walkway"));
        if (malediction) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("malediction"));
        for (String card : here) scn.MoveCardsToLocation(scn.GetDSCard("walkway"), card.equals("luke") ? scn.GetLSCard(card) : scn.GetDSCard(card));
        return scn;
    }

    private boolean IsLost(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
        return scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), interrupt) == CardSubtype.LOST;
    }

    @Test
    public void ChasmWalkwaySendsOpponentsPlayedUsedInterruptToTheLostPile() {
        //test1: with the Malediction it is lost; test2: without it, used
        for (boolean malediction : new boolean[]{true, false}) {
            var scn = Table(malediction, "vader");
            scn.MoveCardsToLSHand(scn.GetLSCard("stew"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPass();
            scn.LSPlayCard(scn.GetLSCard("stew"));
            Settle(scn);
            assertEquals(malediction, scn.GetLSLostPile().contains(scn.GetLSCard("stew"))); //test1
            assertEquals(!malediction, scn.GetLSUsedPile().contains(scn.GetLSCard("stew"))); //test2
        }
    }

    @Test
    public void ChasmWalkwayMakesOpponentsInterruptsLostWithVadersMaledictionAndVaderAloneHere() {
        //test1: the opponent's; test2: not yours; test3: no Malediction; test4: Vader not alone; test5: Vader elsewhere
        var scn = Table(true, "vader");
        assertTrue(IsLost(scn, scn.GetLSCard("stew"))); //test1
        assertFalse(IsLost(scn, scn.GetDSCard("sense"))); //test2
        scn = Table(false, "vader");
        assertFalse(IsLost(scn, scn.GetLSCard("stew"))); //test3
        scn = Table(true, "vader", "storm");
        assertFalse(IsLost(scn, scn.GetLSCard("stew"))); //test4
        scn = Table(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertFalse(IsLost(scn, scn.GetLSCard("stew"))); //test5
    }

    @Test
    public void ChasmWalkwayDarkSideGameTextIsCanceledWhileLightSideOccupies() {
        //test1: Luke here, Vader the only Dark Side character; test2: he leaves
        var scn = Table(true, "vader", "luke");
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(IsLost(scn, scn.GetLSCard("stew"))); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(IsLost(scn, scn.GetLSCard("stew"))); //test2
    }

    private boolean MayDeployOwnWalkway(boolean virtualSite) {
        var scn = Start();
        if (virtualSite) scn.MoveLocationToTable(scn.GetDSCard("walkway"));
        scn.MoveCardsToLSHand(scn.GetLSCard("ownwalkway"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn.LSCardPlayAvailable(scn.GetLSCard("ownwalkway"));
    }

    @Test
    public void ChasmWalkwayMayNotBeConverted() {
        assertTrue(MayDeployOwnWalkway(false));
        assertFalse(MayDeployOwnWalkway(true));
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
