package com.gempukku.swccgo.cards.set222.dark;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("kylo", "222_10");
                    put("trooper", "1_194");
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tatooine", "1_289"); // Tatooine
                    put("sense", "1_267"); // Sense
                    put("ghhhk", "2_132"); // Ghhhk
                    put("other", "1_314");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KyloMasterOfTheKnightsOfRenStatsAreCorrect() {
        /**
         * Title: Kylo, Master Of The Knights Of Ren
         * Side: Dark
         * Type: First Order
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 6
         * Power: 6
         * Ability: 5
         * Forfeit: 7
         * Icons: First Order, Episode Vii, Pilot, Warrior, Virtual Set 22
         * Keywords: Leader, Knight Of Ren
         * Persona: Kylo
         * Set: Virtual Set 22
         * Lore: Knight of Ren. Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("kylo").getBlueprint();

        assertEquals("Kylo, Master Of The Knights Of Ren", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Knight of Ren. Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.KYLO));
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.FIRST_ORDER);
            add(Icon.EPISODE_VII);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.KNIGHT_OF_REN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void KyloMasterOfTheKnightsOfRenAddsThreeToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("kylo"));
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private VirtualTableScenario Battle(boolean lightTurn, boolean alone) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"), scn.GetLSCard("ben"), scn.GetLSCard("luke"));
        if (!alone) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        if (lightTurn) scn.SkipToLSTurn(Phase.CONTROL);
        else scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(3);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("sense"), scn.GetDSCard("ghhhk"), scn.GetDSCard("other"));
        scn.SkipToPhase(Phase.BATTLE);
        if (lightTurn) scn.LSInitiateBattle(scn.GetDSStartingLocation());
        else scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test
    public void KyloMasterOfTheKnightsOfRenAloneInBattleAddsThreeToTotalPowerAndStopsAddedBattleDestinies() {
        var scn = Battle(false, true);
        assertEquals(9, scn.GetDSTotalPower());
        assertTrue(scn.game().getModifiersQuerying().mayNotAddBattleDestinyDraws(scn.gameState(), scn.GetDSCard("kylo")));
        assertTrue(scn.game().getModifiersQuerying().mayNotAddBattleDestinyDraws(scn.gameState(), scn.GetLSCard("ben")));
        scn = Battle(false, false);
        assertEquals(7, scn.GetDSTotalPower());
        assertFalse(scn.game().getModifiersQuerying().mayNotAddBattleDestinyDraws(scn.gameState(), scn.GetDSCard("kylo")));
        assertFalse(scn.game().getModifiersQuerying().mayNotAddBattleDestinyDraws(scn.gameState(), scn.GetLSCard("ben")));
    }

    @Test
    public void KyloMasterOfTheKnightsOfRenDefendingAloneTakesInterruptExceptGhhhkIntoHandOncePerGame() {
        var scn = Battle(true, true);
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("kylo"), "Take Interrupt");
        assertTrue(DSMayChoose(scn, "sense"));
        assertTrue(DSOnlySees(scn, "ghhhk"));
        assertTrue(DSOnlySees(scn, "other"));
        scn.DSChooseCard(scn.GetDSCard("sense"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("sense"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("kylo"), "Take Interrupt"));
    }

    @Test
    public void KyloMasterOfTheKnightsOfRenTakesNoInterruptWhenAttackingOrNotAlone() {
        var scn = Battle(false, true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("kylo"), "Take Interrupt"));
        scn = Battle(true, false);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("kylo"), "Take Interrupt"));
    }

    @Test
    public void KyloMasterOfTheKnightsOfRenIsImmuneToAttritionLessThanFourOrFiveIfAlone() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"));
        assertEquals(5, AttritionImmunity(scn, scn.GetDSCard("kylo")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        assertEquals(4, AttritionImmunity(scn, scn.GetDSCard("kylo")), scn.epsilon);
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
