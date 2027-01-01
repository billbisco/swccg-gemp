package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_208_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("falcon", "206_8"); // The Falcon ([Resistance] starship)
                    put("poe", "204_8"); // Poe Dameron (a Resistance character)
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("peavey", "208_37");
                    put("finalizer", "204_54"); // Finalizer
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("command", "15_249"); // Imperial Command
                    put("kessel", "1_288"); // Kessel
                    put("other", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CaptainPeaveyStatsAreCorrect() {
        /**
         * Title: Captain Peavey
         * Side: Dark
         * Type: First Order
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 2
         * Ability: 2
         * Forfeit: 5
         * Icons: First Order, Episode Vii, Pilot, Virtual Set 8
         * Keywords: Leader, Captain
         * Set: Virtual Set 8
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("peavey").getBlueprint();

        assertEquals("Captain Peavey", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.FIRST_ORDER);
            add(Icon.EPISODE_VII);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.CAPTAIN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Aboard(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard(ship));
        scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("peavey"));
        return scn;
    }

    @Test
    public void CaptainPeaveyAddsThreeToPowerOfAnythingHePilots() {
        var scn = Aboard("destroyer");
        assertEquals(3 + scn.GetDSCard("destroyer").getBlueprint().getPower(), scn.GetPower(scn.GetDSCard("destroyer")), scn.epsilon);
    }

    private int CostTo(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard(ship));
        scn.MoveCardsToDSHand(scn.GetDSCard("peavey"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("peavey"));
        scn.DSChooseCard(scn.GetDSCard(ship));
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        return pile - scn.GetDSForcePileCount();
    }

    @Test
    public void CaptainPeaveyDeploysMinusOneToFinalizer() {
        assertEquals(2, CostTo("finalizer"));
        assertEquals(3, CostTo("destroyer"));
    }

    @Test
    public void CaptainPeaveyMakesFinalizerImmuneToAttritionLessThanEightOrTenWithResistance() {
        //test1: plain; test2: another starship of opponent; test3: a [Resistance] starship; test4: a Resistance character
        var scn = Aboard("finalizer");
        assertEquals(8, AttritionImmunity(scn, scn.GetDSCard("finalizer")), scn.epsilon); //test1
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("han"));
        assertEquals(8, AttritionImmunity(scn, scn.GetDSCard("finalizer")), scn.epsilon); //test2
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetLSCard("falcon"));
        assertEquals(10, AttritionImmunity(scn, scn.GetDSCard("finalizer")), scn.epsilon); //test3
        scn = Aboard("finalizer");
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("poe"));
        assertEquals(10, AttritionImmunity(scn, scn.GetDSCard("finalizer")), scn.epsilon); //test4
        scn = Aboard("destroyer");
        assertEquals(0, AttritionImmunity(scn, scn.GetDSCard("destroyer")), scn.epsilon);
    }

    @Test
    public void CaptainPeaveyMayBeTakenIntoHandByImperialCommandAsAnAdmiral() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("command"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("peavey"), scn.GetDSCard("other"));
        scn.DSPlayCard(scn.GetDSCard("command"), "Take");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "peavey"));
        assertTrue(DSOnlySees(scn, "other"));
        scn.DSChooseCard(scn.GetDSCard("peavey"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("peavey"));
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
