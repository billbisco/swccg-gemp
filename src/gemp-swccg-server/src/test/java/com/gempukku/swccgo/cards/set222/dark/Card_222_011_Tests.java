package com.gempukku.swccgo.cards.set222.dark;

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

public class Card_222_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("card", "222_11");
                    put("kylo", "204_43"); // Kylo Ren
                    put("aplek", "222_2"); // Ap'lek (Knight of Ren)
                    put("phasma", "204_38"); // Captain Phasma
                    put("ds2", "1_173"); // DS-61-2
                    put("ds3", "1_174"); // DS-61-3
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void NightBuzzardStatsAreCorrect() {
        /**
         * Title: Night Buzzard
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 4
         * Armor: 5
         * Hyperspeed: 4
         * Forfeit: 7
         * Model Type: Oubliette-Class Transport
         * Icons: Starship, First Order, Pilot, Nav Computer, Scomp Link, Episode VII, Virtual Set 22
         * Set: Virtual Set 22
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Night Buzzard", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertTrue(card.getModelTypes().contains(ModelType.OUBLIETTE_CLASS_TRANSPORT));
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.FIRST_ORDER);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void NightBuzzardHasPermanentPilotKurukOfAbilityThree() {
        var scn = Table();
        assertEquals(3, scn.GetDSAbilityAtLocation(scn.GetLSCard("tatooine")));
        assertEquals(4, scn.GetPower(scn.GetDSCard("card")));
        var pilots = scn.GetDSCard("card").getBlueprint().getPermanentsAboard(scn.GetDSCard("card"));
        assertEquals(1, pilots.size());
        assertTrue(pilots.getFirst().hasPersona(scn.game(), Persona.KURUK));
    }

    @Test
    public void NightBuzzardMayAddOnePilotAndThreePassengers() {
        //test1: a first pilot may deploy aboard as pilot; test2: a second one only as passenger
        var scn = Table();
        assertEquals(3, scn.GetPassengerCapacity(scn.GetDSCard("card")));
        scn.MoveCardsToDSHand(scn.GetDSCard("ds2"), scn.GetDSCard("ds3"));
        DSReady(scn, 8);
        scn.DSDeployCard(scn.GetDSCard("ds2"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.DSExpectDecision("capacity slot");
        scn.DSChoose("Pilot");
        Settle(scn);
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("ds3"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        assertFalse(scn.DSDecisionAvailable("capacity slot"));
        Settle(scn);
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("ds2"))); //test1
        assertTrue(scn.IsAboardAsPassenger(scn.GetDSCard("card"), scn.GetDSCard("ds3"))); //test2
    }

    private int ForceUsed(String character, boolean buzzard, boolean related) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        if (buzzard) scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        DSReady(scn, 10);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(character));
        scn.DSChooseCard(related ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
        Settle(scn);
        assertAtLocation(related ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard(character));
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void NightBuzzardMakesKyloAndKnightsOfRenDeployMinusOneToRelatedLocations() {
        //test1: Kylo and a Knight of Ren; test2: not other First Order characters; test3: not without Night Buzzard; test4: not to an unrelated location
        assertEquals(5 - 1, ForceUsed("kylo", true, true)); //test1
        assertEquals(5 - 1, ForceUsed("aplek", true, true));
        assertEquals(3, ForceUsed("phasma", true, true)); //test2
        assertEquals(5, ForceUsed("kylo", false, true)); //test3
        assertEquals(5, ForceUsed("aplek", false, true));
        assertEquals(5, ForceUsed("kylo", true, false)); //test4
    }

    @Test
    public void NightBuzzardMakesKyloDeployMinusOneAboardAtSameLocation() {
        var scn = Table();
        scn.MoveCardsToDSHand(scn.GetDSCard("kylo"));
        DSReady(scn, 10);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("kylo"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        Settle(scn);
        assertTrue(scn.IsAboard(scn.GetDSCard("card"), scn.GetDSCard("kylo")));
        assertEquals(before - (5 - 1), scn.GetDSForcePileCount());
    }

    @Test
    public void NightBuzzardIsImmuneToAttritionLessThanFour() {
        var scn = Table();
        assertEquals(4, Immunity(scn, scn.GetDSCard("card")), scn.epsilon);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
