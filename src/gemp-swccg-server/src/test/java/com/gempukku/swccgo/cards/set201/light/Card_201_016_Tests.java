package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.effects.FlipCardEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_201_016_Tests {
    private static final StartingSetup LS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("hiddenbase", "7_136"); // Hidden Base
                put("secret", "3_55"); // Hoth
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("anoat", "201_16");
                    put("yoxgit", "209_14"); // Yoxgit (Ugnaught)
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("ugnaught", "5_105"); // (deploy 2, forfeit 2)
                    put("engineer", "5_94"); // Cloud City Engineer (no Ugnaught, deploy 3)
                    put("destroyer", "1_302");
                    put("precautions", "8_132"); // Security Precautions
                    put("hoth", "3_143");
                    put("tie", "1_304");
                    put("kessel", "1_288");
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                LS_OUTSIDE_DECK, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AnoatStatsAreCorrect() {
        /**
         * Title: Anoat
         * Side: Light
         * Type: Location
         * Subtype: SYSTEM
         * Uniqueness: UNIQUE
         * Icons: Light Force, Dark Force, Dagobah, Planet, Virtual Set 1
         * Set: Virtual Set 1
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("anoat").getBlueprint();

        assertEquals("Anoat", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.DAGOBAH);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_1);
        }});
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("anoat"), Icon.LIGHT_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("anoat"), Icon.DARK_FORCE));
        assertEquals("Force loss from Security Precautions is reduced by 4.", card.getLocationLightSideGameText());
        assertEquals("Your Ugnaughts deploy free aboard starships here. If you control, all your Ugnaughts on table are forfeit +2.", card.getLocationDarkSideGameText());
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int DeployCost(String card, String system) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("anoat"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(system.equals("anoat") ? scn.GetLSCard("anoat") : scn.GetDSCard("kessel"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToHand(scn.GetDSCard(card));
        DSReady(scn, 5);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(scn.GetDSCard("destroyer"));
        Settle(scn);
        assertTrue(scn.IsAboard(scn.GetDSCard("destroyer"), scn.GetDSCard(card)));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void AnoatLetsYourUgnaughtsDeployFreeAboardStarshipsHere() {
        assertEquals(0, DeployCost("ugnaught", "anoat"));
        assertEquals(2, DeployCost("ugnaught", "kessel"));
        assertEquals(3, DeployCost("engineer", "anoat"));
    }

    @Test
    public void AnoatMakesAllYourUgnaughtsForfeitPlusTwoIfDarkSideControls() {
        //test1: not controlled; test2: only Dark Side's Ugnaughts; test3: not while Light Side is there too
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("anoat"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ugnaught"), scn.GetDSCard("engineer"), scn.GetLSCard("yoxgit"));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("ugnaught"))); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("anoat"), scn.GetDSCard("tie"));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("ugnaught")));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("engineer")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("yoxgit"))); //test2
        scn.MoveCardsToLocation(scn.GetLSCard("anoat"), scn.GetLSCard("xwing"));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("ugnaught"))); //test3
    }

    private int LostToSecurityPrecautions(boolean anoat) {
        var scn = Start();
        var hiddenbase = scn.GetLSCard("hiddenbase");
        scn.MoveLocationToTable(anoat ? scn.GetLSCard("anoat") : scn.GetDSCard("kessel"));
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveCardsToLocation(scn.GetDSCard("hoth"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("precautions"));
        scn.MoveCardsToSideOfTable(hiddenbase);
        hiddenbase.setObjectiveDeploymentComplete(true);
        scn.StackCardsFaceDownOn(hiddenbase, scn.GetLSCard("secret"));
        scn.MoveCardsToHand(scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(hiddenbase, new FlipCardEffect(null, hiddenbase));
        scn.SkipToPhase(Phase.DEPLOY);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(hiddenbase, "'Probe'");
        scn.DSChooseCard(scn.GetDSCard("hoth"));
        Settle(scn);
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void AnoatReducesForceLossFromSecurityPrecautionsByFour() {
        //two systems on table: 15 - 2 Force lost
        assertEquals(13, LostToSecurityPrecautions(false));
        assertEquals(13 - 4, LostToSecurityPrecautions(true));
    }

    @Test
    public void AnoatDoesNotReduceForceLossFromForceDrain() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("anoat"));
        scn.MoveCardsToLocation(scn.GetLSCard("anoat"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        assertEquals(2, DSDrain(scn, scn.GetLSCard("anoat")));
        assertEquals(lost + 2, scn.GetLSLostPileCount());
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
