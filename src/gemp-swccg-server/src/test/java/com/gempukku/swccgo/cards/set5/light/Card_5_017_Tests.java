package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("urchins", "5_17");
                    put("obiwan", "1_21");
                    put("eisley", "1_133");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AllMyUrchinsStatsAreCorrect() {
        /**
         * Title: All My Urchins
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Effect, Cloud City
         * Keywords: Deploys On Site
         * Set: Cloud City
         * Lore: One little, two little, three little Bespinites.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("urchins").getBlueprint();

        assertEquals("All My Urchins", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("One little, two little, three little Bespinites.", card.getLore());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario UrchinsWithObiWanAndTrooper() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("urchins"));
        LSReady(scn, 10);
        scn.LSDeployCard(scn.GetLSCard("urchins"));
        if (LSMayChoose(scn, "eisley")) fail();
        for (int i = 0; i < 8 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetDSStartingLocation())) scn.LSChooseCard(scn.GetDSStartingLocation());
            else Step(scn);
        }
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("urchins"));
        return scn;
    }

    @Test
    public void AllMyUrchinsDeploysForTwoForceOnlyWhereYouHavePresence() {
        //test1: a site without your presence may not be chosen (checked while deploying); test2: 2 Force
        var scn = UrchinsWithObiWanAndTrooper(); //test1
        assertEquals(2, scn.GetLSUsedPileCount()); //test2
    }

    @Test
    public void AllMyUrchinsMovesForOneForce() {
        var scn = UrchinsWithObiWanAndTrooper();
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard("urchins"), scn.GetLSCard("eisley"));
        Settle(scn);
        assertAtLocation(scn.GetLSCard("eisley"), scn.GetLSCard("urchins"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("urchins")));
    }

    @Test
    public void AllMyUrchinsCostsYouTwoForceAndIsLostWhenYouInitiateBattle() {
        //test1: lose 2 Force; test2: the Effect is lost
        var scn = UrchinsWithObiWanAndTrooper();
        scn.SkipToPhase(Phase.BATTLE);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        for (int i = 0; i < 12 && scn.GetLSCard("urchins").getZone() == Zone.AT_LOCATION; i++) Step(scn);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("urchins"))); //test2
        assertEquals(lost + 2 + 1, scn.GetLSLostPileCount()); //test1
    }

    @Test
    public void AllMyUrchinsCostsOpponentTwoForceAndStaysWhenOpponentInitiatesBattle() {
        var scn = UrchinsWithObiWanAndTrooper();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        for (int i = 0; i < 12 && !scn.IsActiveBattle(); i++) Step(scn);
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("urchins"));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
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
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
