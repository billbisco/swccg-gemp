package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Obi-Wan Kenobi, Jedi Knight */
public class Card_13_033_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_33"); // Obi-Wan Kenobi, Jedi Knight
                    put("quigon", "13_39"); // Qui-Gon Jinn, Jedi Master
                    put("combat", "1_28"); // Rebel Trooper
                    put("strength", "13_24"); // Inner Strength
                    put("hallway", "14_51"); // Naboo: Theed Palace Hallway
                    put("naboo", "12_78"); // Naboo
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("sniper", "2_139"); // Sniper
                }},
                35, 35,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ObiWanKenobiJediKnightStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Obi-Wan Kenobi, Jedi Knight", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.REFLECTIONS_III);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.OBIWAN);
        }});
    }

    @Test
    public void ObiWanKenobiJediKnightDeploysForTwoLessOnNaboo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveLocationToTable(scn.GetLSCard("hallway"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("hallway"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("hallway"), scn.GetLSCard("card"));
        assertEquals(force - (7 - 2), scn.GetLSForcePileCount());
    }
    @Test
    public void ObiWanKenobiJediKnightPowerPlusTwoOnlyIfMaulPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("maul"));
        assertEquals(6, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        assertEquals(6 + 2, scn.GetPower(scn.GetLSCard("card")));
    }
    @Test
    public void ObiWanKenobiJediKnightIsImmuneToAttritionLessThanFiveAndSniper() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("card"), "Sniper"));
    }

    /** Maul initiates lightsaber combat against Qui-Gon while Obi-Wan, who has a combat card, is at that site or elsewhere. */
    private VirtualTableScenario GetLightsaberCombat(boolean obiWanPresent) {
        var scn = GetScenario();
        var hallway = scn.GetLSCard("hallway");
        scn.StartGame();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "13_73");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("strength"));
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, scn.GetDSCard("maul"), scn.GetLSCard("quigon"));
        scn.MoveCardsToLocation(obiWanPresent ? hallway : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("card"), scn.GetLSCard("combat"));
        scn.GetLSCard("combat").setCombatCard(true);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSChooseCard(scn.GetDSCard("maul"));
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("quigon"))) scn.DSChooseCard(scn.GetLSCard("quigon"));
        return scn;
    }

    /** Whether Light Side is ever offered to use a combat card during the combat; uses it if so. */
    private boolean LSUsesCombatCard(VirtualTableScenario scn) {
        for (int i = 0; i < 75 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            if (scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("Use combat card")) {
                scn.LSChooseAction("Use combat card");
                if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("combat"))) scn.LSChooseCard(scn.GetLSCard("combat"));
                scn.PassAllResponses();
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
    @Test
    public void ObiWanKenobiJediKnightLetsQuiGonUseHisCombatCardsWhenPresentAtLightsaberCombat() {
        var scn = GetLightsaberCombat(true);
        assertTrue(LSUsesCombatCard(scn));
        assertFalse(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("combat")));
    }
    @Test
    public void ObiWanKenobiJediKnightDoesNotLetQuiGonUseHisCombatCardsWhenNotPresent() {
        var scn = GetLightsaberCombat(false);
        assertFalse(LSUsesCombatCard(scn));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("combat")));
    }
}
