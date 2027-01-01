package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("finn", "225_45");
                    put("luke", "1_19");
                    put("paige", "216_41"); // Paige Tico
                    put("rose", "209_11"); // Rose Tico
                    put("jannah", "215_12"); // Jannah
                    put("rey", "204_9"); // Rey (ability 4)
                    put("poe", "204_8"); // Poe Dameron (leader)
                    put("trooper", "1_28");
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("otherSaber", "3_71"); // Anakin's Lightsaber
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void FinnResistanceHeroStatsAreCorrect() {
        /**
         * Title: Finn, Resistance Hero
         * Side: Light
         * Type: Resistance
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 4
         * Forfeit: 6
         * Icons: Resistance, Episode Vii, Warrior, Virtual Set 25
         * Keywords: Leader
         * Persona: Finn
         * Set: Virtual Set 25
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("finn").getBlueprint();

        assertEquals("Finn, Resistance Hero", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.FINN));
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.EPISODE_VII);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private int PowerDestinies(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("finn"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions() && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        return scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), VirtualTableScenario.LS, false, false);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void FinnResistanceHeroAddsDestinyToPowerWithRoseOrJannahHere() {
        assertEquals(0, PowerDestinies(Start()));
        for (String friend : new String[]{"rose", "jannah"}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(friend));
            assertEquals(1, PowerDestinies(scn));
            scn = Start();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(friend));
            assertEquals(0, PowerDestinies(scn));
        }
    }

    @Test
    public void FinnResistanceHeroAddsOnlyOneDestinyToPowerWithLukeOrPaigeOutOfPlay() {
        for (String gone : new String[]{"luke", "paige"}) {
            var scn = Start();
            scn.MoveOutOfPlay(scn.GetLSCard(gone));
            assertEquals(1, PowerDestinies(scn));
        }
        var scn = Start();
        scn.MoveOutOfPlay(scn.GetLSCard("trooper"));
        assertEquals(0, PowerDestinies(scn));
        scn = Start();
        scn.MoveOutOfPlay(scn.GetLSCard("luke"));
        scn.MoveOutOfPlay(scn.GetLSCard("paige"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rose"));
        assertEquals(1, PowerDestinies(scn));
    }

    @Test
    public void FinnResistanceHeroDeploysResistanceCharacterOfLesserAbilityHereOncePerGame() {
        //test1: not a leader, equal ability or non-Resistance; test2: at Finn's location only; test3: once per game
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("finn"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("jannah"), scn.GetLSCard("rose"), scn.GetLSCard("rey"), scn.GetLSCard("poe"), scn.GetLSCard("trooper"));
        int pile = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("finn"), "Deploy Resistance character");
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("rose")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("rey"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("poe")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("trooper")));
        scn.LSChooseCard(scn.GetLSCard("jannah"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jannah")); //test2
        assertEquals(pile - 3, scn.GetLSForcePileCount());
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("finn"), "Deploy Resistance character")); //test3
    }

    @Test
    public void FinnResistanceHeroMayUseJediLightsaber() {
        //test1: Jedi Lightsaber deploys on him; test2: another lightsaber does not; test3: he may fire it
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("finn"), scn.GetDSCard("st1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("saber"), scn.GetLSCard("otherSaber"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("otherSaber"))); //test2
        scn.LSDeployCard(scn.GetLSCard("saber"));
        scn.LSChooseCard(scn.GetLSCard("finn"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("finn"), scn.GetLSCard("saber"))); //test1
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertTrue(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Fire", scn::IsReachedPowerSegment)); //test3
    }

    @Test
    public void FinnResistanceHeroImmuneToAttritionLessThanFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("finn"));
        assertEquals(4, ImmunityOf(scn, scn.GetLSCard("finn")), scn.epsilon);
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
