package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("assault", "1_113"); // Surprise Assault (cancels a Force drain)
                    put("projection", "15_47"); // (Force drains -1)
                    put("chewbacca", "2_3"); // (Wookiee)
                    put("haven", "1116_17"); // Kashyyyk: Wookiee Haven
                }},
                new HashMap<>() {{
                    put("camp", "601_16");
                    put("trandoshan", "6_126"); // Trandoshan
                    put("bossk", "4_92"); // Bossk
                    put("storm", "1_194");
                    put("barge", "6_172"); // Jabba's Sail Barge (deploys only on Tatooine)
                    put("sandcrawler", "1_309");
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KashyyykWookieeSlavingCampStatsAreCorrect() {
        /**
         * Title: Kashyyyk: Wookiee Slaving Camp
         * Side: Dark
         * Type: Location
         * Subtype: SITE
         * Uniqueness: UNIQUE
         * Icons: Dark Force, Light Force, Endor, Exterior Site, Planet, Legacy Block 6
         * Set: Virtual Block 6
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("camp").getBlueprint();

        assertEquals("Kashyyyk: Wookiee Slaving Camp", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.ENDOR);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LEGACY_BLOCK_6);
        }});
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("camp"), Icon.LIGHT_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("camp"), Icon.DARK_FORCE));
        assertEquals("While a Trandoshan present and you have no Wookiees on Kashyyyk, you may not modify or cancel opponent's Force drains here.", card.getLocationLightSideGameText());
        assertEquals("Jabba's Sail Barge may deploy here. If your Trandoshan present, Force drain +1 here.", card.getLocationDarkSideGameText());
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Camp(String... here) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        for (String card : here) scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard(card));
        return scn;
    }

    @Test
    public void KashyyykWookieeSlavingCampLetsJabbasSailBargeDeployHere() {
        var scn = Camp("storm");
        scn.MoveCardsToHand(scn.GetDSCard("barge"));
        DSReady(scn, 12);
        scn.DSDeployCard(scn.GetDSCard("barge"));
        for (int i = 0; i < 4 && mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("camp")); i++) scn.DSChooseCard(scn.GetDSCard("camp"));
        Settle(scn);
        assertAtLocation(scn.GetDSCard("camp"), scn.GetDSCard("barge"));
    }

    @Test
    public void KashyyykWookieeSlavingCampAddsOneToForceDrainOnlyIfYourTrandoshanPresent() {
        for (String card : List.of("trandoshan", "bossk", "storm")) {
            var scn = Camp(card);
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(card.equals("storm") ? 1 : 2, DSDrain(scn, scn.GetDSCard("camp")));
        }
    }

    private int Reduced(String who, boolean wookieeOnKashyyyk, boolean wookieeElsewhere) {
        var scn = Camp(who);
        scn.MoveLocationToTable(scn.GetLSCard("haven"));
        scn.AttachCardsTo(scn.GetDSCard("camp"), scn.GetLSCard("projection"));
        if (wookieeOnKashyyyk) scn.MoveCardsToLocation(scn.GetLSCard("haven"), scn.GetLSCard("chewbacca"));
        if (wookieeElsewhere) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewbacca"));
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, scn.GetDSCard("camp"));
    }

    @Test
    public void KashyyykWookieeSlavingCampStopsLightSideModifyingForceDrainsWhileTrandoshanPresentWithoutWookieesOnKashyyyk() {
        assertEquals(2, Reduced("trandoshan", false, false));
        assertEquals(2, Reduced("trandoshan", false, true));
        assertEquals(2 - 1, Reduced("trandoshan", true, false));
        assertEquals(1 - 1, Reduced("storm", false, false));
    }

    @Test
    public void KashyyykWookieeSlavingCampStopsLightSideCancelingForceDrainsWhileTrandoshanPresentWithoutWookieesOnKashyyyk() {
        for (String who : List.of("trandoshan", "storm")) {
            for (boolean wookiee : new boolean[]{true, false}) {
                var scn = Camp(who);
                scn.MoveLocationToTable(scn.GetLSCard("haven"));
                if (wookiee) scn.MoveCardsToLocation(scn.GetLSCard("haven"), scn.GetLSCard("chewbacca"));
                scn.MoveCardsToHand(scn.GetLSCard("assault"));
                scn.SkipToPhase(Phase.CONTROL);
                scn.LSActivateForceCheat(3);
                scn.DSForceDrainAt(scn.GetDSCard("camp"));
                boolean may = who.equals("storm") || wookiee;
                assertEquals(may, OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("assault"), "", scn::AwaitingLSControlPhaseActions));
            }
        }
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
        System.out.println("DBG L" + new Throwable().getStackTrace()[2].getLineNumber() + (dark ? " DS:" : " LS:") + prompt + scn.GetAvailableActions(decider) + " MSG:" + scn.gameState().getLastMessages().getLast());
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
