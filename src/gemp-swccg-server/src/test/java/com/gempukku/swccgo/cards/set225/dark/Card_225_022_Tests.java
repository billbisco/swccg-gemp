package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("sidious", "225_22");
                    put("mara", "226_8"); // Mara Jade, The Emperor's Hand (your apprentice)
                    put("storm", "1_194");
                    put("bay", "12_166"); // Coruscant: Docking Bay
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("coruscant", "12_165"); // Coruscant
                    put("scan", "2_120"); // Hyperwave Scan
                    put("unlimited", "217_24"); // Unlimited Power!
                    put("fool", "223_27"); // Young Fool
                    put("card1", "1_244");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MasterSidiousStatsAreCorrect() {
        /**
         * Title: Master Sidious
         * Side: Dark
         * Type: Dark Jedi Master, Imperial, Republic
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 6
         * Power: 5
         * Ability: 7
         * Forfeit: 8
         * Icons: Dark Jedi Master, Imperial, Republic, Episode I, Warrior, Separatist, Virtual Set 25
         * Keywords: Leader
         * Persona: Sidious
         * Set: Virtual Set 25
         * Lore: Leader. Trade Federation.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("sidious").getBlueprint();

        assertEquals("Master Sidious", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Leader. Trade Federation.", card.getLore());
        assertTrue(card.hasPersona(Persona.SIDIOUS));
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
            add(CardType.IMPERIAL);
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.IMPERIAL);
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.SEPARATIST);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void MasterSidiousAloneOnCoruscantMakesYourApprenticeImmuneToAttrition() {
        //test1: alone on Coruscant; test2: not alone; test3: not on Coruscant
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("sidious"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mara"));
        assertTrue(AttritionImmunity(scn, scn.GetDSCard("mara")) > 50); //test1
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("storm"));
        assertFalse(AttritionImmunity(scn, scn.GetDSCard("mara")) > 50); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("sidious"));
        assertFalse(AttritionImmunity(scn, scn.GetDSCard("mara")) > 50); //test3
    }

    @Test
    public void MasterSidiousIsImmuneToAttrition() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sidious"));
        assertTrue(AttritionImmunity(scn, scn.GetDSCard("sidious")) > 50);
    }

    private VirtualTableScenario MovePhase(String from, String apprenticeAt, int force) {
        var scn = Start();
        for (String name : List.of("bay", "cantina", "coruscant")) scn.MoveLocationToTable(scn.GetDSCard(name));
        scn.MoveCardsToLocation(scn.GetDSCard(from), scn.GetDSCard("sidious"));
        scn.MoveCardsToLocation(scn.GetDSCard(apprenticeAt), scn.GetDSCard("mara"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.DrainDSForcePileTo(force);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sidious"), "Relocate"));
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void MasterSidiousOnCoruscantUsesOneForceToRelocateToYourApprenticesSite() {
        var scn = MovePhase("bay", "cantina", 2);
        scn.DSUseCardAction(scn.GetDSCard("sidious"), "Relocate");
        scn.DSChooseCard(scn.GetDSCard("cantina"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("cantina"), scn.GetDSCard("sidious"));
        assertEquals(1, scn.GetDSForcePileCount());
    }

    @Test
    public void MasterSidiousDoesNotRelocateFromElsewhereOrToSystemOrWithoutForce() {
        var scn = MovePhase("cantina", "bay", 2);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sidious"), "Relocate"));
        scn = MovePhase("bay", "coruscant", 2);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sidious"), "Relocate"));
        scn = MovePhase("bay", "cantina", 0);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sidious"), "Relocate"));
    }

    @Test
    public void MasterSidiousTakesOneOfThreeCardsIntoHandOncePerGame() {
        for (String name : List.of("scan", "unlimited", "fool")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sidious"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("scan"), scn.GetDSCard("unlimited"), scn.GetDSCard("fool"), scn.GetDSCard("card1"));
            scn.DSUseCardAction(scn.GetDSCard("sidious"), "Take card into hand");
            scn.PassAllResponses();
            assertTrue(DSMayChoose(scn, name));
            assertTrue(DSOnlySees(scn, "card1"));
            scn.DSChooseCard(scn.GetDSCard(name));
            scn.PassAllResponses();
            assertInHand(scn.GetDSCard(name));
            scn.SkipToLSTurn();
            scn.SkipToDSTurn(Phase.CONTROL);
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sidious"), "Take card into hand"));
        }
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }
}
