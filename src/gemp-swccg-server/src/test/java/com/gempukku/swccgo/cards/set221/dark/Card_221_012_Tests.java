package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("praji", "221_12");
                    put("devastator", "1_301");
                    put("avenger", "4_166"); // Avenger
                    put("tatooine", "1_289"); // Tatooine
                    put("jundland", "1_293"); // Tatooine: Jundland Wastes
                    put("st1", "1_194");
                    put("djas", "1_171"); // Djas Puhr (no trooper)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CommanderPrajiStatsAreCorrect() {
        /**
         * Title: Commander Praji
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Imperial, Pilot, Warrior, Virtual Set 21
         * Keywords: Commander
         * Persona: Praji
         * Set: Virtual Set 21
         * Lore: Vader's aide on the Devastator. Personally supervised search for Death Star plans on Tatooine by Vader's order. Was graduated with honors from Imperial Navy Academy on Carida.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("praji").getBlueprint();

        assertEquals("Commander Praji", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Vader's aide on the Devastator. Personally supervised search for Death Star plans on Tatooine by Vader's order. Was graduated with honors from Imperial Navy Academy on Carida.", card.getLore());
        assertTrue(card.hasPersona(Persona.PRAJI));
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
        }});
    }

    private VirtualTableScenario Start(String ship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard(ship));
        return scn;
    }

    private float Armor(VirtualTableScenario scn, String ship) {
        return scn.game().getModifiersQuerying().getArmor(scn.gameState(), scn.GetDSCard(ship));
    }

    private float Hyperspeed(VirtualTableScenario scn, String ship) {
        return scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), scn.GetDSCard(ship));
    }

    @Test
    public void CommanderPrajiAddsPowerArmorAndHyperspeed() {
        //test1: power +2 when piloting any starship; test2: armor and hyperspeed +1 aboard Devastator, also as passenger; test3: not aboard Avenger
        for (String ship : List.of("devastator", "avenger")) {
            for (boolean pilot : new boolean[]{true, false}) {
                var scn = Start(ship);
                int power = scn.GetPower(scn.GetDSCard(ship));
                float armor = Armor(scn, ship);
                float hyperspeed = Hyperspeed(scn, ship);
                if (pilot) scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("praji"));
                else scn.BoardAsPassenger(scn.GetDSCard(ship), scn.GetDSCard("praji"));
                int bonus = ship.equals("devastator") ? 1 : 0;
                assertEquals(pilot ? power + 2 : power, scn.GetPower(scn.GetDSCard(ship))); //test1
                assertEquals(armor + bonus, Armor(scn, ship), scn.epsilon); //test2 //test3
                assertEquals(hyperspeed + bonus, Hyperspeed(scn, ship), scn.epsilon);
            }
        }
    }

    private VirtualTableScenario InDeployPhase(String ship, boolean aboard, boolean relatedSite) {
        var scn = Start(ship);
        if (aboard) scn.BoardAsPassenger(scn.GetDSCard(ship), scn.GetDSCard("praji"));
        else scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("praji"));
        scn.MoveCardsToLocation(relatedSite ? scn.GetLSCard("dunes") : scn.GetLSStartingLocation(), scn.GetDSCard("st1"), scn.GetDSCard("djas"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void CommanderPrajiLetsYourTrooperMakeRegularMoveInDeployPhase() {
        //test1: only a trooper; test2: using landspeed at the usual cost; test3: once during the phase; test4: it was the regular move
        var scn = InDeployPhase("devastator", true, true);
        var praji = scn.GetDSCard("praji");
        var st1 = scn.GetDSCard("st1");
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("dunes"), scn.GetDSCard("jundland")));
        int before = scn.GetDSForcePileCount();
        scn.DSUseCardAction(praji, "Move your trooper");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("djas"))); //test1
        scn.DSChooseCard(st1);
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetDSCard("jundland"));
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertAtLocation(scn.GetDSCard("jundland"), st1);
        assertEquals(before - 1, scn.GetDSForcePileCount()); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(praji, "Move your trooper")); //test3
        StepTo(scn, VirtualTableScenario.DS, Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(st1)); //test4
        assertTrue(scn.DSMoveAvailable(scn.GetDSCard("djas")));
    }

    private boolean MayMove(VirtualTableScenario scn) {
        return scn.DSCardActionAvailable(scn.GetDSCard("praji"), "Move your trooper");
    }

    @Test
    public void CommanderPrajiMovesNoTrooperOtherwise() {
        //test1: aboard another starship; test2: not aboard; test3: trooper at an unrelated site; test4: opponent's deploy phase
        assertFalse(MayMove(InDeployPhase("avenger", true, true))); //test1
        assertFalse(MayMove(InDeployPhase("devastator", false, true))); //test2
        assertFalse(MayMove(InDeployPhase("devastator", true, false))); //test3
        var scn = InDeployPhase("devastator", true, true);
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        scn.LSPass();
        assertFalse(MayMove(scn)); //test4
    }

    private void ChooseWhenAsked(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !scn.HasCardChoiceAvailable(player, card); i++) Step(scn);
        scn.ChooseCards(player, card);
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
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }
}
