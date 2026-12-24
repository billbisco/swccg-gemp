package com.gempukku.swccgo.cards.set111.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Prisoner 2187 */
public class Card_111_005_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "7_139"); // Rescue The Princess
                put("corridor", "215_7"); // Death Star: Detention Block Corridor
                put("bay327", "1_124"); // Death Star: Docking Bay 327
                put("yavinBay", "1_136"); // Yavin 4: Docking Bay
                put("warRoom", "1_139"); // Yavin 4: Massassi War Room
                put("card", "111_5"); // Prisoner 2187
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.ChooseCardBPFromSelection(scn.LS, scn.GetLSCard("card"));
            scn.LSChoose("Right");
            scn.LSChoose("Right");
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                OBJECTIVE, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Prisoner2187StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Prisoner 2187", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(0, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PREMIUM);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
            add(Keyword.FEMALE);
        }});
    }

    /** Prisoner 2187 starts the game imprisoned at the Detention Block Corridor. */
    private VirtualTableScenario GetImprisonedAtStart() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.GetLSCard("card").isImprisoned());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("corridor"), scn.GetLSCard("card")));
        return scn;
    }

    /** Your opponent's move phase: Vader is at the Detention Block Corridor, where the given Leia is imprisoned. */
    private boolean VaderMayTakeIntoCustody(String prisoner) {
        var scn = GetImprisonedAtStart();
        if (prisoner.equals("leia")) {
            scn.MoveCardsToTopOfOwnLostPile(scn.GetLSCard("card"));
            scn.gameState().imprisonCharacter(scn.game(), scn.GetLSCard("leia"), scn.GetLSCard("corridor"));
        }
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.GetLSCard(prisoner).isImprisoned());
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("vader"), "Move using landspeed"));
        return scn.DSCardActionAvailable(scn.GetDSCard("vader"), "Take imprisoned captive into custody");
    }

    @Test
    public void Prisoner2187MayNotBeTransferredWhileImprisoned() {
        assertTrue(VaderMayTakeIntoCustody("leia"));
        assertFalse(VaderMayTakeIntoCustody("card"));
    }

    @Test
    public void Prisoner2187DeploysForFreeOnlyWhileRescueThePrincessIsOnTable() {
        var scn = GetImprisonedAtStart();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("card")));
        scn.MoveOutOfPlay(scn.GetLSCard("objective"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    /** Prisoner 2187 was imprisoned and is now free at Marketplace. */
    private VirtualTableScenario GetFreed(boolean backSideUp) {
        var scn = GetImprisonedAtStart();
        var card = scn.GetLSCard("card");
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLSHand(card);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), card);
        assertFalse(card.isCaptive());
        if (backSideUp) {
            scn.gameState().flipCard(scn.game(), scn.GetLSCard("objective"), true);
            assertTrue(scn.GetLSCard("objective").isFlipped());
        }
        return scn;
    }

    @Test
    public void Prisoner2187AddsTwoToYourForceDrainAtHerSite() {
        var scn = GetFreed(false);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassForceDrainStartResponses();
        assertEquals(1 + 2, scn.GetForceDrainTotal());
    }

    @Test
    public void Prisoner2187DoesNotAddToYourForceDrainAtAnotherSite() {
        var scn = GetFreed(false);
        scn.MoveCardsToLocation(scn.GetLSCard("bay327"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("bay327"));
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    /** Vader battles Prisoner 2187, who is forfeited. */
    private void ForfeitPrisoner(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void Prisoner2187KeepsYourObjectiveFromBeingPlacedOutOfPlayWhenSheIsLost() {
        var scn = GetFreed(false);
        ForfeitPrisoner(scn);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("objective"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void Prisoner2187FlipsSometimesIAmazeEvenMyselfWhenLeiaIsNotOnTable() {
        var scn = GetFreed(true);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        ForfeitPrisoner(scn);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("objective"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }
}
