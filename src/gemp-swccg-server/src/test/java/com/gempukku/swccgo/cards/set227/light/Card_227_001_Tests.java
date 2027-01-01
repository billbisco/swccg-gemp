package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_001_Tests {
    private static final StartingSetup LS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "12_89"); // The Hyperdrive Generator's Gone (deploys Credits Will Do Fine)
                put("junkyard", "12_87"); // Tatooine: Watto's Junkyard
                put("outskirts", "11_42"); // Tatooine: City Outskirts
                put("credits", "12_42"); // Credits Will Do Fine
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSExpectDecision("On which side");
            scn.LSChoose("Left");
            scn.LSExpectDecision("next to");
            scn.LSChooseCard(scn.GetDSStartingLocation());
            scn.LSChoose("Left");
        }
    };

    private static final StartingSetup LS_STARTING_INTERRUPT = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("prep"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("prep", "227_1");
                    put("arena", "11_44"); // Tatooine: Podrace Arena
                    put("podracer", "11_47"); // Anakin's Podracer
                    put("race", "11_24"); // Boonta Eve Podrace
                    put("speak", "200_41"); // I Must Be Allowed To Speak
                    put("combo", "217_28"); // Another Pathetic Lifeform & Security Control
                    put("third", "200_38"); // Down With The Emperor!
                    put("cylinders", "211_53"); // Cloning Cylinders (does not deploy for free)
                    put("klorslug", "1_53"); // K'lor'slug (not immune to Alter)
                }},
                new HashMap<>() {{
                    put("podracerDS", "11_97"); // Sebulba's Podracer
                    put("startingEffect", "200_110"); // Knowledge And Defense
                    put("shield", "13_52"); // Allegations Of Corruption (Defensive Shield)
                }},
                30, 30, LS_START, StartingSetup.DefaultDSGroundLocation,
                LS_STARTING_INTERRUPT, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PodracePrepStatsAreCorrect() {
        /**
         * Title: Podrace Prep
         * Side: Light
         * Type: Interrupt
         * Subtype: STARTING
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Interrupt, Tatooine, Episode I, Virtual Set 27
         * Set: Virtual Set 27
         * Lore: Advanced preparation in Podracing is usually the key to winning. A little extra work at the start can mean a lot in the long run.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("prep").getBlueprint();

        assertEquals("Podrace Prep", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Advanced preparation in Podracing is usually the key to winning. A little extra work at the start can mean a lot in the long run.", card.getLore());
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Plays the whole Interrupt; Dark Side then has the given option to choose. */
    private VirtualTableScenario StartUntilOpponentsChoice() {
        var scn = GetScenario();
        scn.StartGame();
        for (int i = 0; i < 40 && !scn.DSDecisionAvailable("Choose an option"); i++) {
            var next = List.of("arena", "podracer", "race").stream().map(scn::GetLSCard)
                    .filter(c -> !c.getZone().isInPlay() && mayChoose(scn, VirtualTableScenario.LS, c)).findFirst();
            if (next.isPresent()) scn.LSChooseCard(next.get());
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("speak"))) {
                assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("cylinders")));
                assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("klorslug")));
                scn.LSChooseCard(scn.GetLSCard("speak"));
            }
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("combo"))) scn.LSChooseCard(scn.GetLSCard("combo"));
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("third"))) scn.LSChooseCard(scn.GetLSCard("third"));
            else if (scn.GetAwaitingDecision(VirtualTableScenario.LS) != null && scn.LSDecisionAvailable("next to")) scn.LSChooseCard(scn.GetLSCard("junkyard"));
            else Step(scn);
        }
        assertTrue(scn.DSDecisionAvailable("Choose an option"));
        return scn;
    }

    @Test
    public void PodracePrepDeploysArenaPodracerPodraceAndThreeEffects() {
        var scn = StartUntilOpponentsChoice();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("arena"));
        assertAtLocation(scn.GetLSCard("arena"), scn.GetLSCard("podracer"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("arena"), scn.GetLSCard("race")));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("speak"), scn.GetLSCard("combo"), scn.GetLSCard("third"));
    }

    private void Finish(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.GetCurrentPhase() != Phase.ACTIVATE; i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("podracerDS"))) scn.DSChooseCard(scn.GetDSCard("podracerDS"));
            else Step(scn);
        }
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("prep"));
    }

    @Test
    public void PodracePrepOpponentMayDeployPodracer() {
        var scn = StartUntilOpponentsChoice();
        scn.DSChoose("Deploy a Podracer");
        Finish(scn);
        assertAtLocation(scn.GetLSCard("arena"), scn.GetDSCard("podracerDS"));
    }

    @Test
    public void PodracePrepOpponentMayDecline() {
        var scn = StartUntilOpponentsChoice();
        scn.DSChoose("Do nothing");
        Finish(scn);
        assertNotAtLocation(scn.GetLSCard("arena"), scn.GetDSCard("podracerDS"));
    }

    @Test
    public void PodracePrepOpponentMayPlayDefensiveShieldFromUnderStartingEffect() {
        var scn = StartUntilOpponentsChoice();
        var shield = scn.GetDSCard("shield");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("startingEffect"));
        scn.StackCardsFaceDownOn(scn.GetDSCard("startingEffect"), shield);
        scn.DSChoose("Play a Defensive Shield");
        if (mayChoose(scn, VirtualTableScenario.DS, shield)) scn.DSChooseCard(shield);
        Finish(scn);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
        assertNotAtLocation(scn.GetLSCard("arena"), scn.GetDSCard("podracerDS"));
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
        else scn.PlayerPass(decider);
    }
}
