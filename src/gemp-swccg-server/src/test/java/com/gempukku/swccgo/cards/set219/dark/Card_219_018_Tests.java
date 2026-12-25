package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Surely You Can Do Better */
public class Card_219_018_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("hallway", "14_51"); // Naboo: Theed Palace Hallway
                }},
                new HashMap<>() {{
                    put("card", "219_18"); // Surely You Can Do Better
                    put("dooku", "213_3"); // Darth Tyranus
                    put("saber", "200_142"); // Dooku's Lightsaber
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SurelyYouCanDoBetterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Surely You Can Do Better", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_19);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SurelyYouCanDoBetterSubtractsThreeFromPowerOfCharacterPresentWithDookuDuringBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dooku"), scn.GetLSCard("obi"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int power = scn.GetPower(scn.GetLSCard("obi"));
        scn.DSPlayCard(scn.GetDSCard("card"), "Reduce power");
        scn.DSChooseCard(scn.GetLSCard("obi"));
        scn.PassAllResponses();
        assertEquals(power - 3, scn.GetPower(scn.GetLSCard("obi")));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void SurelyYouCanDoBetterDeploysDookusLightsaberFromLostPileWithDookuOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dooku"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("saber"), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("card"), "Deploy card from Lost Pile");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("saber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("dooku"), scn.GetDSCard("saber")));
    }

    @Test
    public void SurelyYouCanDoBetterAddsOneDestinyToOwnersTotalWhenLightsaberCombatWasJustInitiated() {
        var scn = GetScenario();
        scn.StartGame();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "13_73"); // Let Them Make The First Move
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveLocationToTable(scn.GetLSCard("hallway"));
        scn.MoveCardsToLocation(scn.GetLSCard("hallway"), scn.GetLSCard("obi"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        int draws = scn.game().getModifiersQuerying().getNumLightsaberCombatDestinyDraws(scn.gameState(), scn.DS);
        scn.DSPlayCard(scn.GetDSCard("card"), "Add one destiny");
        scn.PassCardPlayResponses();
        assertEquals(draws + 1, scn.game().getModifiersQuerying().getNumLightsaberCombatDestinyDraws(scn.gameState(), scn.DS));
    }
}
