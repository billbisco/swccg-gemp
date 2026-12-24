package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_218_016_Tests {
    private static final StartingSetup LS_STARTING_INTERRUPT = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            if (scn.LSDecisionAvailable("Choose starting interrupt")) scn.LSChooseCard(scn.GetLSCard("interface"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("interface", "218_16");
                    put("lobot", "5_6"); // Lobot
                    put("threepio", "1_5"); // C-3PO
                    put("han", "1_11");
                    put("top", "1_146");
                    put("under", "1_143");
                    put("free1", "200_43");
                    put("free2", "200_42");
                    put("free3", "200_41");
                    put("bacta", "1_43"); // Bacta Tank
                    put("corridor", "224_13"); // Cloud City: Lower Corridor (mobile, Scomp link, two Light Side icons)
                    put("beldon", "225_40"); // Cloud City: Beldon's Corridor
                    put("chamber", "225_41"); // Cloud City: Carbonite Chamber
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                LS_STARTING_INTERRUPT, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ComputerInterfaceStatsAreCorrect() {
        /**
         * Title: Computer Interface
         * Side: Light
         * Type: Interrupt
         * Subtype: LOST_OR_STARTING
         * Uniqueness: UNRESTRICTED
         * Destiny: 3
         * Icons: Interrupt, Cloud City, Virtual Set 18
         * Set: Virtual Set 18
         * Lore: Lobot's direct link with the Cloud City central computer allowed him to efficiently manipulate the floating city's resources.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("interface").getBlueprint();

        assertEquals("Computer Interface", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Lobot's direct link with the Cloud City central computer allowed him to efficiently manipulate the floating city's resources.", card.getLore());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }


    @Test
    public void ComputerInterfaceRetrievesLobotOrDroid() {
        for (String card : new String[]{"lobot", "threepio"}) {
            var scn = StartWithInterface();
            scn.MoveCardsToLSHand(scn.GetLSCard("interface"));
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lobot"), scn.GetLSCard("threepio"), scn.GetLSCard("han"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSPlayCard(scn.GetLSCard("interface"), "Retrieve");
            for (int i = 0; i < 20 && scn.GetLSCard(card).getZone() != Zone.USED_PILE; i++) {
                if (LSMayChoose(scn, card)) {
                    assertTrue(LSOnlySees(scn, "han"));
                    scn.LSChooseCard(scn.GetLSCard(card));
                }
                else Step(scn);
            }
            assertInZone(Zone.USED_PILE, scn.GetLSCard(card));
            assertInZone(Zone.LOST_PILE, scn.GetLSCard("interface"), scn.GetLSCard("han"));
        }
    }

    @Test
    public void ComputerInterfaceDrawsTopCardOfUsedPile() {
        var scn = StartWithInterface();
        scn.MoveCardsToLSHand(scn.GetLSCard("interface"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("under"));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("top"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("interface"), "Used Pile");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("top"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("under"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("interface"));
    }

    private VirtualTableScenario StartWithInterface() {
        var scn = GetScenario();
        scn.StartGame();
        while (!scn.AwaitingDSActivatePhaseActions()) {
            if (scn.LSDecisionAvailable("On which side")) scn.LSChoose("Left");
            else if (scn.LSDecisionAvailable("Choose card to deploy")) {
                assertTrue(LSMayChoose(scn, "free3"));
                assertTrue(scn.LSGetADParamAsList("blueprintId").stream().noneMatch(id -> id.equals("1_43")));
                scn.LSChooseCard(scn.GetLSCard(scn.GetLSCard("free1").getZone().isInPlay() ? "free2" : "free1"));
            }
            else scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    @Test
    public void ComputerInterfaceStartingDeploysMobileScompLinkSiteWithOneLightSideIconAndTwoFreeEffects() {
        //test1: the related site with exactly one Light Side icon; test2: two Effects; test3: Interrupt back in Reserve Deck
        var scn = StartWithInterface();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("chamber")); //test1
        assertNotEquals(Zone.LOCATIONS, scn.GetLSCard("corridor").getZone());
        assertNotEquals(Zone.LOCATIONS, scn.GetLSCard("beldon").getZone());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("free1"), scn.GetLSCard("free2")); //test2
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("free3").getZone());
        assertTrue(List.of(Zone.RESERVE_DECK, Zone.HAND).contains(scn.GetLSCard("interface").getZone())); //test3
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
