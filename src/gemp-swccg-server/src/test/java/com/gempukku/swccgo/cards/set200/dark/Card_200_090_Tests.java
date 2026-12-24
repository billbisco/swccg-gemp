package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_090_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nabrun", "1_97"); // Nabrun Leids
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("drk", "200_90");
                    put("vader", "1_168");
                    put("maul", "11_54"); // Darth Maul
                    put("mara", "110_10"); // Mara Jade, The Emperor's Hand
                    put("inquisitor", "210_46"); // The Grand Inquisitor
                    put("st1", "1_194");
                    put("eisley", "1_295");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DRK1DarkEyeProbeDroidStatsAreCorrect() {
        /**
         * Title: DRK-1 (Dark Eye Probe Droid)
         * Side: Dark
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 1
         * Power: 1
         * Maneuver: 3
         * Forfeit: 2
         * Icons: Droid, Death Star Ii, Virtual Set 0
         * Set: Virtual Set 0
         * Lore: Patrol droids utilized by the Sith. Each droid has several multispectral imaging devices and a communications package. Used by Maul to track down Amidala.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("drk").getBlueprint();

        assertEquals("DRK-1 (Dark Eye Probe Droid)", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals("Patrol droids utilized by the Sith. Each droid has several multispectral imaging devices and a communications package. Used by Maul to track down Amidala.", card.getLore());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("drk"));
        return scn;
    }

    private boolean NabrunMayTransport(PhysicalCardImpl from, PhysicalCardImpl to, VirtualTableScenario scn) {
        scn.MoveCardsToLocation(from, scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("nabrun"));
        scn.SkipToLSTurn(Phase.CONTROL);
        boolean playable = scn.LSCardPlayAvailable(scn.GetLSCard("nabrun"));
        if (!playable) return false;
        scn.LSPlayCard(scn.GetLSCard("nabrun"));
        for (int i = 0; i < 6; i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, to)) return true;
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke"))) scn.LSChooseCard(scn.GetLSCard("luke"));
            else if (mayChoose(scn, VirtualTableScenario.LS, from)) scn.LSChooseCard(from);
            else return false;
        }
        return false;
    }

    @Test
    public void DRK1StopsNabrunLeidsTransportingToOrFromHere() {
        var scn = Start();
        assertFalse(NabrunMayTransport(scn.GetDSStartingLocation(), scn.GetDSCard("eisley"), scn));
        scn = Start();
        assertFalse(NabrunMayTransport(scn.GetDSCard("eisley"), scn.GetDSStartingLocation(), scn));
        scn = Start();
        assertTrue(NabrunMayTransport(scn.GetDSCard("eisley"), scn.GetLSStartingLocation(), scn));
    }

    /** The character is with the droid; another card is at a second site. */
    private VirtualTableScenario StartRelocate(PhysicalCardImpl other, VirtualTableScenario scn, String... here) {
        for (String name : here) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
        if (other != null) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), other);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("drk"), "Relocate"));
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void DRK1RelocatesDarkJediYourMaraOrInquisitorToSiteWithJediOrDarkJedi() {
        //test1: who may be chosen; test2: 2 Force; test3: only sites with a Jedi or Dark Jedi; test4: the droid goes to Used Pile
        for (String name : List.of("vader", "mara", "inquisitor")) {
            var scn = Start();
            StartRelocate(scn.GetLSCard("obiwan"), scn, "vader", "mara", "inquisitor", "st1");
            int pile = scn.GetDSForcePileCount();
            scn.DSUseCardAction(scn.GetDSCard("drk"), "Relocate");
            assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("vader"), scn.GetDSCard("mara"), scn.GetDSCard("inquisitor"))); //test1
            assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("st1")));
            scn.DSChooseCard(scn.GetDSCard(name));
            for (int i = 0; i < 10 && !scn.CardsAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard(name)); i++) {
                assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("eisley"))); //test3
                if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSStartingLocation())) scn.DSChooseCard(scn.GetLSStartingLocation());
                else Step(scn);
            }
            scn.PassAllResponses();
            assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard(name));
            assertEquals(pile - 2, scn.GetDSForcePileCount()); //test2
            assertInZone(Zone.USED_PILE, scn.GetDSCard("drk")); //test4
        }
    }

    @Test
    public void DRK1NeedsAnotherSiteWithJediOrDarkJedi() {
        var scn = Start();
        StartRelocate(scn.GetLSCard("luke"), scn, "vader");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("drk"), "Relocate"));
        scn = Start();
        StartRelocate(scn.GetDSCard("maul"), scn, "vader");
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("drk"), "Relocate"));
        scn = Start();
        StartRelocate(scn.GetLSCard("obiwan"), scn, "st1");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("drk"), "Relocate"));
    }

    @Test
    public void DRK1RelocatesDarkJediWithCaptivesHeIsEscorting() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        StartRelocate(scn.GetLSCard("obiwan"), scn);
        scn.DSUseCardAction(scn.GetDSCard("drk"), "Relocate");
        for (int i = 0; i < 10 && !scn.CardsAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader")); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("vader"))) scn.DSChooseCard(scn.GetDSCard("vader"));
            else if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSStartingLocation())) scn.DSChooseCard(scn.GetLSStartingLocation());
            else Step(scn);
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetLSCard("luke")));
        assertTrue(scn.GetLSCard("luke").isCaptive());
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
