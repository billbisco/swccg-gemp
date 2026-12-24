package com.gempukku.swccgo.cards.set216.dark;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19");
                    put("ben", "15_9"); // Old Ben Kenobi (Jedi)
                    put("wedge", "2_23"); // Wedge Antilles
                }},
                new HashMap<>() {{
                    put("legend", "216_1");
                    put("legend2", "216_1");
                    put("vadersaber", "1_324"); // Vader's Lightsaber
                    put("maulsaber", "11_99"); // Maul's Lightsaber
                    put("vader", "1_168"); // Darth Vader (Dark Jedi)
                    put("maul", "11_54"); // Darth Maul (Sith)
                    put("blaster", "1_312");
                    put("storm", "1_194");
                    put("inquisitor", "213_6"); // Fifth Brother (Inquisitor)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ASithLegendStatsAreCorrect() {
        /**
         * Title: A Sith Legend
         * Side: Dark
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Icons: Interrupt, Episode I, Virtual Set 16
         * Set: Virtual Set 16
         * Lore: At his peak, no one could stand up to the Dark Lord of the Sith. His superior tactics devastated those who opposed him.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("legend").getBlueprint();

        assertEquals("A Sith Legend", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals("At his peak, no one could stand up to the Dark Lord of the Sith. His superior tactics devastated those who opposed him.", card.getLore());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Reveal(String card) {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("legend"), scn.GetDSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("storm"), scn.GetDSCard("blaster"));
        for (String name : List.of("vadersaber", "maulsaber", "vader", "maul")) {
            if (!name.equals(card)) scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(name));
        }
        scn.DSPlayCard(scn.GetDSCard("legend"), "Reveal");
        scn.DSChooseCard(scn.GetDSCard(card));
        for (int i = 0; i < 10 && !scn.DSDecisionAvailable("Choose card to take into hand"); i++) Step(scn);
        return scn;
    }

    @Test
    public void ASithLegendRevealsLightsaberToTakeMatchingDarkJediOrSithIntoHand() {
        for (var pair : List.of(new String[]{"vadersaber", "vader", "maul"}, new String[]{"maulsaber", "maul", "vader"})) {
            var scn = Reveal(pair[0]);
            assertTrue(DSMayChoose(scn, pair[1]));
            assertTrue(DSOnlySees(scn, pair[2]));
            scn.DSChooseCard(scn.GetDSCard(pair[1]));
            scn.PassAllResponses();
            assertInHand(scn.GetDSCard(pair[1]), scn.GetDSCard(pair[0]));
            assertInZone(Zone.LOST_PILE, scn.GetDSCard("legend"));
        }
    }

    @Test
    public void ASithLegendRevealsDarkJediOrSithToTakeMatchingLightsaberIntoHand() {
        var scn = Reveal("maul");
        assertTrue(DSMayChoose(scn, "maulsaber"));
        assertTrue(DSOnlySees(scn, "vadersaber"));
        assertTrue(DSOnlySees(scn, "blaster"));
        scn.DSChooseCard(scn.GetDSCard("maulsaber"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("maulsaber"));
    }

    @Test
    public void ASithLegendRevealsNothingButLightsaberDarkJediOrSith() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("legend"), scn.GetDSCard("storm"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("legend"), "Reveal"));
    }

    private VirtualTableScenario With(String dark) {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("legend"), scn.GetDSCard("legend2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(dark), scn.GetLSCard("leia"), scn.GetLSCard("ben"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wedge"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void ASithLegendCancelsGameTextOfNonJediCharacterPresentWithDarkJediOrInquisitorOncePerGame() {
        //test1: not a Jedi, not elsewhere; test2: game text canceled for remainder of turn; test3: once per game
        var scn = With("vader");
        scn.DSPlayCard(scn.GetDSCard("legend"), "Cancel game text");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("leia"), scn.GetLSCard("luke")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("ben"), scn.GetLSCard("wedge"))); //test1
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetLSCard("leia"))); //test2
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("legend"));
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("legend2"), "Cancel game text")); //test3
        for (int i = 0; i < 80 && scn.GetCurrentPlayer().equals(VirtualTableScenario.DS); i++) Step(scn);
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetLSCard("leia")));
    }

    @Test
    public void ASithLegendNeedsDarkJediOrInquisitorPresent() {
        assertTrue(With("inquisitor").DSActionAvailable("Cancel game text"));
        assertFalse(With("storm").DSActionAvailable("Cancel game text"));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
        else scn.PlayerPass(decider);
    }
}
