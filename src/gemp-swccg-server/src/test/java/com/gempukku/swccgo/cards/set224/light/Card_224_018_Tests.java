package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_224_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("avar", "224_18");
                    put("cruiser", "9_80"); // Nebulon-B Frigate
                    put("falcon", "1_143");
                    put("tibrin", "6_87");
                    put("figrin", "1_9"); // Figrin D'an (musician)
                    put("tedn", "102_5"); // Tedn Dahai (musician)
                    put("han", "1_11");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JediMarshalAvarKrissStatsAreCorrect() {
        /**
         * Title: Jedi Marshal Avar Kriss
         * Side: Light
         * Type: Jedi Master
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 5
         * Power: 5
         * Ability: 7
         * Forfeit: 7
         * Icons: Jedi Master, Episode I, Pilot, Warrior, Virtual Set 24
         * Keywords: Female, Musician
         * Set: Virtual Set 24
         * Lore: Female musician. High Republic.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("avar").getBlueprint();

        assertEquals("Jedi Marshal Avar Kriss", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Female musician. High Republic.", card.getLore());
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.MUSICIAN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Aboard(String ship, boolean pilot) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(ship));
        if (pilot) scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("avar"));
        else scn.BoardAsPassenger(scn.GetLSCard(ship), scn.GetLSCard("avar"));
        return scn;
    }

    @Test
    public void JediMarshalAvarKrissAddsTwoToPowerOfWhatShePilotsAndThreeToCapitalStarship() {
        for (String ship : List.of("falcon", "cruiser")) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
            scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(ship));
            int printed = ship.equals("falcon") ? 3 : 4;
            scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("avar"));
            assertEquals(printed + (ship.equals("falcon") ? 2 : 3), scn.GetPower(scn.GetLSCard(ship)));
        }
    }

    @Test
    public void JediMarshalAvarKrissMakesCapitalStarshipShePilotsImmuneToAttritionLessThanFive() {
        for (String ship : List.of("falcon", "cruiser")) {
            for (boolean pilot : new boolean[]{true, false}) {
                var scn = Aboard(ship, pilot);
                assertEquals(ship.equals("cruiser") && pilot ? 5 : 0, AttritionImmunity(scn, scn.GetLSCard(ship)), scn.epsilon);
            }
        }
    }

    @Test
    public void JediMarshalAvarKrissIsImmuneToAttritionLessThanFive() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("avar"));
        assertEquals(5, AttritionImmunity(scn, scn.GetLSCard("avar")), scn.epsilon);
    }

    @Test
    public void JediMarshalAvarKrissTakesMusicianFromReserveDeckOrRetrievesOneOncePerGame() {
        //test1: only a musician; test2: taken into hand or retrieved; test3: neither a second time
        for (boolean retrieve : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("avar"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("figrin"), scn.GetLSCard("han"));
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("tedn"), scn.GetLSCard("obiwan"));
            String card = retrieve ? "tedn" : "figrin";
            scn.LSUseCardAction(scn.GetLSCard("avar"), retrieve ? "Retrieve" : "Take a musician");
            for (int i = 0; i < 10 && !LSMayChoose(scn, card); i++) Step(scn);
            assertTrue(LSOnlySees(scn, retrieve ? "obiwan" : "han")); //test1
            scn.LSChooseCard(scn.GetLSCard(card));
            Settle(scn);
            assertInZone(retrieve ? Zone.USED_PILE : Zone.HAND, scn.GetLSCard(card)); //test2
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("avar"), "Retrieve")); //test3
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("avar"), "Take a musician"));
        }
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
