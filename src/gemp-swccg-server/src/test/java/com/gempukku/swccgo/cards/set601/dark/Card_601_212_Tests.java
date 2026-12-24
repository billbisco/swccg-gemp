package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_212_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fury", "5_29"); // Uncontrollable Fury
                    put("obiwan", "1_21");
                    put("confront", "9_55"); // You Must Confront Vader
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("shuttle", "601_212");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("motti", "1_164");
                    put("piett", "3_85"); // Captain Piett (pilot)
                    put("dantooine", "1_282");
                    put("eriadu", "102_7"); // no Light Side Force icon
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VadersPersonalShuttleStatsAreCorrect() {
        /**
         * Title: Vader's Personal Shuttle
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Maneuver: 3
         * Hyperspeed: 5
         * Forfeit: 4
         * Icons: Starship, Special Edition, Nav Computer, Scomp Link, Legacy Block 2
         * Persona: Vaders Personal Shuttle
         * Set: Virtual Block 2
         * Lore: Customized transport of Lord Vader. Employs advanced sensor jamming gear. Modified with enhanced tactical displays constructed to the Dark Lord's specifications.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("shuttle").getBlueprint();

        assertEquals("Vader's Personal Shuttle", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Customized transport of Lord Vader. Employs advanced sensor jamming gear. Modified with enhanced tactical displays constructed to the Dark Lord's specifications.", card.getLore());
        assertTrue(card.hasPersona(Persona.VADERS_PERSONAL_SHUTTLE));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.SPECIAL_EDITION);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.LAMBDA_CLASS_SHUTTLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Piloted(String pilot, String system) {
        var scn = Start();
        var at = scn.GetDSCard(system);
        scn.MoveLocationToTable(at);
        scn.MoveCardsToLocation(at, scn.GetDSCard("shuttle"));
        if (pilot != null) scn.BoardAsPilot(scn.GetDSCard("shuttle"), scn.GetDSCard(pilot));
        return scn;
    }

    @Test
    public void VadersPersonalShuttleCarriesTwoPilotsAndFourPassengers() {
        var scn = Start();
        assertEquals(2, scn.GetDSCard("shuttle").getBlueprint().getPilotCapacity());
        assertEquals(4, scn.GetDSCard("shuttle").getBlueprint().getPassengerCapacity());
    }

    private int Aboard(String name) {
        var scn = Piloted("piett", "dantooine");
        scn.MoveCardsToDSHand(scn.GetDSCard(name));
        DSReady(scn, 8);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(name));
        scn.DSChooseCard(scn.GetDSCard("shuttle"));
        Settle(scn);
        assertTrue(scn.IsAboard(scn.GetDSCard("shuttle"), scn.GetDSCard(name)));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void VadersPersonalShuttleLetsVaderDeployAboardForThreeLess() {
        assertEquals(6 - 3, Aboard("vader"));
        assertEquals(4, Aboard("tarkin"));
    }

    @Test
    public void VadersPersonalShuttleIsManeuverPlusTwoWhileVaderPilotingAtBattleground() {
        var scn = Piloted("vader", "dantooine");
        assertEquals(3 + 2, scn.GetManeuver(scn.GetDSCard("shuttle")));
        scn = Piloted("piett", "dantooine");
        assertEquals(3, scn.GetManeuver(scn.GetDSCard("shuttle")));
        scn = Piloted("vader", "eriadu");
        assertEquals(3, scn.GetManeuver(scn.GetDSCard("shuttle")));
    }

    private int LostToFury(String system) {
        var scn = Piloted("vader", system);
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetLSCard("fury"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.SkipToPhase(Phase.DRAW);
        int lost = scn.GetDSLostPileCount();
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void VadersPersonalShuttleStopsForceLossToUncontrollableFuryWhileVaderPilotingAtBattleground() {
        assertEquals(0, LostToFury("dantooine"));
        assertEquals(2, LostToFury("eriadu"));
    }

    private int LostToYouMustConfrontVader(String system) {
        var scn = Piloted("vader", system);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("confront"));
        scn.GetLSCard("confront").setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, scn.GetLSCard("luke"), Filters.sameCardId(scn.GetLSCard("luke")));
        scn.SkipToPhase(Phase.DRAW);
        int lost = scn.GetDSLostPileCount();
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void VadersPersonalShuttleStopsForceLossToYouMustConfrontVaderWhileVaderPilotingAtBattleground() {
        assertEquals(0, LostToYouMustConfrontVader("dantooine"));
        assertEquals(2, LostToYouMustConfrontVader("eriadu"));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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
