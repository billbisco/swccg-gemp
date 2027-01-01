package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Imperial Enforcement */
public class Card_201_030o1_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "201_30o1"); // Imperial Enforcement
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("boba", "7_167"); // Boba Fett
                    put("destiny", "1_178"); // Tagge
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void ImperialEnforcementStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Imperial Enforcement", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void ImperialEnforcementMayInitiateBattlesForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "for free");
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void ImperialEnforcementOncePerTurnMayTakeCharacterJustDrawnForDestinyIntoHandToRedraw() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("destiny"));
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        while (!(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"))))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take destiny card into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("destiny"));
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void ImperialEnforcementIsCanceledIfYourNonImperialCharacterOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("boba"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.ACTIVATE);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("trooper"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("boba"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }
}
