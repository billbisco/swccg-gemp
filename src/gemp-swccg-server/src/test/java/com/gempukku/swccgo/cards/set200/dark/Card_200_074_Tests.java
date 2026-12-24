package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("throne", "1_138"); // Yavin 4: Massassi Throne Room (not a battleground)
                }},
                new HashMap<>() {{
                    put("arica", "200_74");
                    put("undercover", "2_129"); // Undercover
                    put("garindan", "1_177"); // Garindan (spy)
                    put("lost1", "1_194");
                    put("lost2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AricaStatsAreCorrect() {
        /**
         * Title: Arica
         * Side: Dark
         * Type: Alien, Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 5
         * Power: 4
         * Ability: 5
         * Forfeit: 7
         * Icons: Alien, Imperial, Reflections Ii, Pilot, Warrior, Virtual Set 0
         * Keywords: Female, Musician, Spy
         * Persona: Mara Jade
         * Set: Virtual Set 0
         * Lore: Mara Jade posed as a dancer at Jabba's Palace in an attempt to complete her master's task and kill Luke. Musician. Spy. Unable to convince Jabba to take her on his skiff.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("arica").getBlueprint();

        assertEquals("Arica", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Mara Jade posed as a dancer at Jabba's Palace in an attempt to complete her master's task and kill Luke. Musician. Spy. Unable to convince Jabba to take her on his skiff.", card.getLore());
        assertTrue(card.hasPersona(Persona.MARA_JADE));
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
            add(Icon.REFLECTIONS_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.MUSICIAN);
            add(Keyword.SPY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void AricaIsPowerPlusOneOnTatooine() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("arica"));
        assertEquals(5, scn.GetPower(scn.GetDSCard("arica")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("arica"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("arica")));
    }

    private VirtualTableScenario MovePhase(String target) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("arica"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(target));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("arica"), "Relocate"));
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void AricaRelocatesToLukesLocationOncePerGameDuringYourMovePhase() {
        var scn = MovePhase("luke");
        scn.DSUseCardAction(scn.GetDSCard("arica"), "Relocate");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("arica"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("arica"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("arica"), "Relocate"));
    }

    @Test
    public void AricaDoesNotRelocateWithoutLuke() {
        var scn = MovePhase("han");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("arica"), "Relocate"));
    }

    private VirtualTableScenario ControlPhase(String aricaAt, String lukeAt) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLocation(aricaAt.equals("throne") ? scn.GetLSCard("throne") : scn.GetDSStartingLocation(), scn.GetDSCard("arica"));
        if (lukeAt != null) scn.MoveCardsToLocation(lukeAt.equals("throne") ? scn.GetLSCard("throne") : scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void AricaRetrievesOneForceWhilePresentAtBattlegroundAndLukeIsNot() {
        //test1: 1 Force; test2: once; test3: Luke at a non-battleground does not matter; test4: Luke at a battleground does; test5: she must be at one
        var scn = ControlPhase("battleground", null);
        scn.DSUseCardAction(scn.GetDSCard("arica"), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("arica"), "Retrieve 1 Force")); //test2
        scn = ControlPhase("battleground", "throne");
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("arica"), "Retrieve 1 Force")); //test3
        scn = ControlPhase("battleground", "battleground");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("arica"), "Retrieve 1 Force")); //test4
        scn = ControlPhase("throne", null);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("arica"), "Retrieve 1 Force")); //test5
    }

    @Test
    public void AricaIsImmuneToUndercover() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("arica"), scn.GetDSCard("garindan"));
        scn.MoveCardsToDSHand(scn.GetDSCard("undercover"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("undercover"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("garindan")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("arica")));
    }

    @Test
    public void AricaIsImmuneToAttritionLessThanFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("arica"));
        assertEquals(4, AttritionImmunity(scn, scn.GetDSCard("arica")), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
}
