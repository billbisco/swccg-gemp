package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_13_064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10");
                    put("combat1", "1_3");
                    put("combat2", "1_4");
                    put("sense", "1_109");
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("duel", "11_41");
                }},
                new HashMap<>() {{
                    put("rage", "13_64");
                    put("hatred", "13_65");
                    put("maul", "11_54");
                    put("vader", "1_168");
                    put("circle", "1_271");
                    put("epicDuel", "5_129");
                    put("dscombat", "1_174");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DarkRageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rage").getBlueprint();

        assertEquals("Dark Rage", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }


    private void StackCombatCard(VirtualTableScenario scn, PhysicalCardImpl on, PhysicalCardImpl card) {
        scn.RemoveCardZone(card);
        scn.gameState().stackCard(card, on, true, false, false);
        card.setCombatCard(true);
    }

    @Test
    public void DarkRageTakesDeepHatredIntoHandAndIsLost() {
        var scn = GetScenario();
        var rage = scn.GetDSCard("rage");
        var hatred = scn.GetDSCard("hatred");
        scn.StartGame();
        scn.MoveCardsToDSHand(rage);
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("quigon"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(hatred);
        scn.DSPlayCard(rage, "Take Deep Hatred into hand");
        // immune to Sense
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(hatred);
        scn.PassAllResponses();
        assertInHand(hatred);
        assertInZone(Zone.LOST_PILE, rage);
    }

    @Test
    public void DarkRagePlacesOneOfAJedisCombatCardsInOpponentsUsedPile() {
        var scn = GetScenario();
        var rage = scn.GetDSCard("rage");
        var quigon = scn.GetLSCard("quigon");
        scn.StartGame();
        scn.MoveCardsToDSHand(rage);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quigon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        StackCombatCard(scn, quigon, scn.GetLSCard("combat1"));
        StackCombatCard(scn, quigon, scn.GetLSCard("combat2"));
        scn.SkipToPhase(Phase.CONTROL);
        int usedPile = scn.GetLSUsedPileCount();
        scn.DSPlayCard(rage, "combat card to Used Pile");
        scn.DSChooseCard(quigon);
        scn.PassAllResponses();
        assertEquals(1, scn.GetStackedCards(quigon).size());
        assertEquals(usedPile + 1, scn.GetLSUsedPileCount());
        assertInZone(Zone.LOST_PILE, rage);
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void DarkRageDoesNotTouchCombatCardsWhileMaulHasOne() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        var maul = scn.GetDSCard("maul");
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("rage"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quigon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul);
        StackCombatCard(scn, quigon, scn.GetLSCard("combat1"));
        StackCombatCard(scn, maul, scn.GetDSCard("dscombat"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("rage"), "combat card to Used Pile"));
    }

    @Test
    public void DarkRageNeedsMaulOnTableToRemoveCombatCard() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("rage"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quigon);
        StackCombatCard(scn, quigon, scn.GetLSCard("combat1"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("rage"), "combat card to Used Pile"));
    }

    private VirtualTableScenario lightStartsDuel(int darkForce) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToHand(scn.GetDSCard("rage"), scn.GetLSCard("duel"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(darkForce);
        scn.LSPlayCard(scn.GetLSCard("duel"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 10 && !(scn.DSAnyDecisionsAvailable() && scn.DSGetDecision().getText().toUpperCase().startsWith("DUEL")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    @Test
    public void DarkRageCancelsDuelOpponentInitiated() {
        var scn = lightStartsDuel(3);
        var rage = scn.GetDSCard("rage");
        scn.DSPlayCard(rage, "Cancel duel");
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("Sense"));
        scn.PassAllResponses();

        assertEquals(0, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, rage);
        assertNull(scn.gameState().getDuelState());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
    }

    @Test
    public void DarkRageCannotCancelDuelWithLessThanThreeForce() {
        var scn = lightStartsDuel(2);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("rage"), "Cancel duel"));
    }

    @Test
    public void DarkRageCannotCancelDuelYouInitiated() {
        var scn = GetScenario();
        var rage = scn.GetDSCard("rage");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(rage, scn.GetDSCard("circle"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("epicDuel"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.DSPlayCard(scn.GetDSCard("circle"), "Initiate epic duel");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("Cancel duel"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
