package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_205_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tycho", "205_3");
                    put("xwing", "1_146");
                    put("falcon", "1_143");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("advanced", "4_172"); // TIE Avenger (unpiloted)
                    put("tie", "1_304"); // TIE Fighter (permanent pilot)
                    put("destroyer", "1_302");
                    put("slave", "5_177"); // Slave I
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TychoCelchuStatsAreCorrect() {
        /**
         * Title: Tycho Celchu
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Rebel, Pilot, Warrior, Death Star Ii, Virtual Set 5
         * Keywords: Spy, Rogue Squadron
         * Species: Alderaanian
         * Persona: Tycho
         * Set: Virtual Set 5
         * Lore: Spy fighting for the memory of his homeworld of Alderaan. Rogue Squadron pilot. Volunteered to fly an A-wing at the Battle of Endor. Former TIE fighter pilot.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("tycho").getBlueprint();

        assertEquals("Tycho Celchu", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Spy fighting for the memory of his homeworld of Alderaan. Rogue Squadron pilot. Volunteered to fly an A-wing at the Battle of Endor. Former TIE fighter pilot.", card.getLore());
        assertEquals(Species.ALDERAANIAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.TYCHO));
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void TychoCelchuAddsThreeToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("tycho"));
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("falcon")));
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("falcon")));
        assertEquals(0, AttritionImmunity(scn, scn.GetLSCard("falcon")), scn.epsilon);
    }

    @Test
    public void TychoCelchuMakesSnubFighterHePilotsManeuverPlusOneAndImmuneToAttritionLessThanFour() {
        //test1: before he pilots it; test2: while he pilots it
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("xwing"))); //test1
        assertEquals(0, AttritionImmunity(scn, scn.GetLSCard("xwing")), scn.epsilon);
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("tycho"));
        assertEquals(4 + 1, scn.GetManeuver(scn.GetLSCard("xwing"))); //test2
        assertEquals(4, AttritionImmunity(scn, scn.GetLSCard("xwing")), scn.epsilon);
    }

    private VirtualTableScenario Revealing() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("tycho"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("advanced"), scn.GetDSCard("tie"), scn.GetDSCard("destroyer"), scn.GetDSCard("slave"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(10);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("tycho"), "Reveal"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void TychoCelchuStealsUnpilotedTIEFromOpponentsLostPileAndDeploysBothSimultaneously() {
        //test1: only an unpiloted TIE; test2: both deploy; test3: stolen
        var scn = Revealing();
        scn.LSUseCardAction(scn.GetLSCard("tycho"), "Reveal");
        for (int i = 0; i < 10 && !mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("advanced")); i++) Step(scn);
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("tie"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("destroyer")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("slave")));
        scn.LSChooseCard(scn.GetDSCard("advanced"));
        for (int i = 0; i < 20 && scn.GetDSCard("advanced").getZone() != Zone.AT_LOCATION; i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("tibrin"))) scn.LSChooseCard(scn.GetLSCard("tibrin"));
            else Step(scn);
        }
        Settle(scn);
        assertAtLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("advanced")); //test2
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("advanced"), scn.GetLSCard("tycho")));
        assertEquals(VirtualTableScenario.LS, scn.GetDSCard("advanced").getOwner()); //test3
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
}
