package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_084_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("dash", "10_6"); // Dash Rendar (an alien)
                }},
                new HashMap<>() {{
                    put("jabba", "200_84");
                    put("vigo", "10_53"); // Vigo
                    put("fett", "13_59"); // Boba Fett, Bounty Hunter ([Maintenance])
                    put("trooper", "1_194");
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                    put("scum", "6_149"); // Scum And Villainy
                    put("crumb", "6_122"); // Salacious Crumb
                    put("other", "1_314");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JabbaTheHuttStatsAreCorrect() {
        /**
         * Title: Jabba The Hutt
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 3
         * Ability: 4
         * Forfeit: 7
         * Icons: Alien, Jabbas Palace, Virtual Set 0
         * Keywords: Gangster, Leader
         * Species: Hutt
         * Persona: Jabba
         * Set: Virtual Set 0
         * Lore: Jabba Desilijic Tiure. Male heir to Zorba the Hutt. Gangster. Leader of one of the largest criminal organizations in the galaxy. Over six hundred years old.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("jabba").getBlueprint();

        assertEquals("Jabba The Hutt", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Jabba Desilijic Tiure. Male heir to Zorba the Hutt. Gangster. Leader of one of the largest criminal organizations in the galaxy. Over six hundred years old.", card.getLore());
        assertEquals(Species.HUTT, card.getSpecies());
        assertTrue(card.hasPersona(Persona.JABBA));
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GANGSTER);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void JabbaTheHuttDoublesPowerOfNonMaintenanceAlienPresentForOneForce() {
        //test1: non-[Maintenance] aliens only, not himself; test2: doubled for 1 Force
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"), scn.GetDSCard("vigo"), scn.GetDSCard("fett"), scn.GetDSCard("trooper"), scn.GetLSCard("ben"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        int power = scn.GetPower(scn.GetDSCard("vigo")), force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("jabba"), "Double");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vigo"))); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("fett"), scn.GetDSCard("trooper"), scn.GetDSCard("jabba"), scn.GetLSCard("ben")));
        scn.DSChooseCard(scn.GetDSCard("vigo"));
        scn.PassAllResponses();
        assertEquals(2 * power, scn.GetPower(scn.GetDSCard("vigo"))); //test2
        assertEquals(force - 1, scn.GetDSForcePileCount());
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) Step(scn);
        assertFalse(scn.IsActiveBattle());
        assertEquals(power, scn.GetPower(scn.GetDSCard("vigo")));
    }

    @Test
    public void JabbaTheHuttDoublesPowerOnlyDuringBattleHeIsIn() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"), scn.GetDSCard("vigo"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("ben"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("jabba"), "Double"));
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassBattleStartResponses();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("jabba"), "Double"));
    }

    @Test
    public void JabbaTheHuttAtAudienceChamberDeploysScumAndVillainyAndIsImmuneToAttritionLessThanFour() {
        for (boolean chamber : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetDSCard("chamber"));
            scn.MoveCardsToLocation(chamber ? scn.GetDSCard("chamber") : scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
            assertEquals(chamber ? 4 : 0, AttritionImmunity(scn, scn.GetDSCard("jabba")), scn.epsilon);
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(5);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(chamber, scn.DSCardActionAvailable(scn.GetDSCard("jabba"), "Deploy Scum"));
            if (chamber) {
                scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("scum"), scn.GetDSCard("other"));
                scn.DSUseCardAction(scn.GetDSCard("jabba"), "Deploy Scum");
                assertTrue(DSMayChoose(scn, "scum"));
                assertTrue(DSOnlySees(scn, "other"));
                scn.DSChooseCard(scn.GetDSCard("scum"));
                while (!scn.GetDSCard("scum").getZone().isInPlay()) {
                    if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("chamber"))) scn.DSChooseCard(scn.GetDSCard("chamber"));
                    else Step(scn);
                }
                assertTrue(scn.GetDSCard("scum").getZone().isInPlay());
            }
        }
    }

    @Test
    public void JabbaTheHuttRetrievesSalaciousCrumbOncePerGame() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("crumb"), scn.GetDSCard("other"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("jabba"), "OH-HO-HO!");
        for (int i = 0; i < 12 && scn.GetDSCard("crumb").getZone() != Zone.USED_PILE; i++) {
            if (DSMayChoose(scn, "crumb")) {
                assertTrue(DSOnlySees(scn, "other"));
                scn.DSChooseCard(scn.GetDSCard("crumb"));
            }
            else Step(scn);
        }
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("crumb"));
        scn.LSPass();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("other"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("jabba"), "OH-HO-HO!"));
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
