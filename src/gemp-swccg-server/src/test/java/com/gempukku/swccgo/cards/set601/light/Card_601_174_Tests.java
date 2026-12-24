package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_174_Tests {
    private static final StartingSetup LS_STARTING_INTERRUPT = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("scomp"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scomp", "601_174");
                    put("artoo", "1_24"); // (droid)
                    put("il19", "1115_13"); // IL-19
                    put("episode", "14_4"); // Artoo, Brave Little Droid ([Episode I])
                    put("han", "1_11");
                    put("free1", "200_43"); // (always immune to Alter)
                    put("free2", "200_42"); // (always immune to Alter)
                    put("proficiency", "1_54"); // Lightsaber Proficiency
                    put("quarters", "5_80"); // Cloud City: Guest Quarters
                    put("desert", "1_130"); // (no [Cloud City] icon)
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                LS_STARTING_INTERRUPT, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ScompLinkAccessStatsAreCorrect() {
        /**
         * Title: Scomp Link Access
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_STARTING
         * Uniqueness: UNRESTRICTED
         * Destiny: 3
         * Icons: Interrupt, Legacy Block 6
         * Set: Virtual Block 6
         * Lore: A computer connection access port used mainly by droids to plug into database networks and locate information, evaluate threats, execute diagnostics or perform maintenance.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("scomp").getBlueprint();

        assertEquals("Scomp Link Access", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("A computer connection access port used mainly by droids to plug into database networks and locate information, evaluate threats, execute diagnostics or perform maintenance.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Begin(boolean deploySite) {
        var scn = GetScenario();
        scn.StartGame();
        for (int i = 0; i < 40 && !scn.AwaitingDSActivatePhaseActions() && !scn.AwaitingLSActivatePhaseActions(); i++) {
            for (String card : List.of("free1", "free2")) {
                if (LSMayChoose(scn, card) && scn.GetLSCard(card).getZone() != Zone.SIDE_OF_TABLE) {
                    assertTrue(!LSMayChoose(scn, "proficiency"));
                    scn.LSChooseCard(scn.GetLSCard(card));
                }
            }
            if (LSMayChoose(scn, "quarters")) {
                assertTrue(!LSMayChoose(scn, "desert"));
                if (deploySite) scn.LSChooseCard(scn.GetLSCard("quarters"));
                else scn.LSPass();
            } else if (!scn.AwaitingDSActivatePhaseActions() && !scn.AwaitingLSActivatePhaseActions() && !LSMayChoose(scn, "free1") && !LSMayChoose(scn, "free2")) Step(scn);
        }
        return scn;
    }

    @Test
    public void ScompLinkAccessStartingDeploysTwoEffectsAlwaysImmuneToAlterAndMayDeployCloudCitySite() {
        //test1: two Effects; test2: optional [Cloud City] site; test3: Interrupt back in hand
        for (boolean site : new boolean[]{true, false}) {
            var scn = Begin(site);
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("free1"), scn.GetLSCard("free2")); //test1
            assertEquals(site, scn.GetLSCard("quarters").getZone() == Zone.LOCATIONS); //test2
            assertInHand(scn.GetLSCard("scomp")); //test3
        }
    }

    @Test
    public void ScompLinkAccessTakesNonEpisodeIDroidIntoHand() {
        var scn = Begin(false);
        scn.MoveCardsToHand(scn.GetLSCard("scomp"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("artoo"), scn.GetLSCard("il19"), scn.GetLSCard("episode"), scn.GetLSCard("han"));
        scn.LSPlayCard(scn.GetLSCard("scomp"), "Take droid");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "artoo"); i++) Step(scn);
        for (String other : List.of("il19", "episode", "han")) assertTrue(LSOnlySees(scn, other));
        scn.LSChooseCard(scn.GetLSCard("artoo"));
        Settle(scn);
        assertInHand(scn.GetLSCard("artoo"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("scomp"));
    }

    @Test
    public void ScompLinkAccessPlacesCardFromHandOnUsedPile() {
        var scn = Begin(false);
        scn.MoveCardsToHand(scn.GetLSCard("scomp"), scn.GetLSCard("han"), scn.GetLSCard("artoo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("scomp"), "Place a card");
        Pick(scn, VirtualTableScenario.LS, scn.GetLSCard("han"));
        Settle(scn);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("han"), scn.GetLSCard("scomp"));
        assertInHand(scn.GetLSCard("artoo"));
    }

    @Test
    public void ScompLinkAccessDeploysNoCloudCitySiteWithMassassiThroneRoomOrLocationWithThreeLightSideIcons() {
        for (String location : List.of("1_138", "12_76", "1_137")) {
            var scn = new VirtualTableScenario(
                    new HashMap<>() {{
                        put("scomp", "601_174");
                        put("free1", "200_43");
                        put("free2", "200_42");
                        put("quarters", "5_80");
                    }},
                    new HashMap<>(),
                    30, 30, StartingSetup.LSStartingLocation(location), StartingSetup.DefaultDSGroundLocation,
                    LS_STARTING_INTERRUPT, StartingSetup.NoDSStartingInterrupts,
                    StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
            scn.StartGame();
            boolean offered = false;
            for (int i = 0; i < 40 && !scn.AwaitingDSActivatePhaseActions() && !scn.AwaitingLSActivatePhaseActions(); i++) {
                offered |= LSMayChoose(scn, "quarters");
                Step(scn);
            }
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("free1"), scn.GetLSCard("free2"));
            assertEquals(location.equals("1_137"), offered);
        }
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
}
