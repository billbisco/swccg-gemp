package com.gempukku.swccgo.cards.set13.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Opee Sea Killer */
public class Card_13_036_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_36"); // Opee Sea Killer
                    put("sando", "13_41"); // Sando Aqua Monster
                    put("luke", "1_19"); // Luke Skywalker
                    put("strikeforce", "9_42"); // Strikeforce
                }},
                new HashMap<>() {{
                    put("darkSando", "13_85"); // Sando Aqua Monster
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("alter", "1_234"); // Alter
                    put("veers", "3_87"); // General Veers
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OpeeSeaKillerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Opee Sea Killer", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OpeeSeaKillerCancelsOpponentsSandoAquaMonsterBeingDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("darkSando"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("darkSando"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("darkSando"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
    }

    @Test
    public void OpeeSeaKillerCancelsEachSandoAquaMonsterAlreadyOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("sando"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("darkSando"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("sando"), scn.GetDSCard("darkSando"));
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("sando"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("sando"), scn.GetDSCard("darkSando"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
    }

    /** Luke and a trooper face Tarkin and a stormtrooper at Marketplace. */
    private VirtualTableScenario GetScenarioWithOpee() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSFiller(1), scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
        return scn;
    }

    private void BattleUntilDarkDrawsDestiny(VirtualTableScenario scn, PhysicalCardImpl destinyCard) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.LSChooseNo();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.MoveCardsToTopOfDSReserveDeck(destinyCard);
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    }

    @Test
    public void OpeeSeaKillerMayStackOpponentsJustDrawnBattleDestinyFaceUp() {
        var scn = GetScenarioWithOpee();
        BattleUntilDarkDrawsDestiny(scn, scn.GetDSFiller(2));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetDSFiller(2)));
        assertInZone(Zone.STACKED, scn.GetDSFiller(2));
    }

    @Test
    public void OpeeSeaKillerStackedBattleDestinyStillCounts() {
        var scn = GetScenarioWithOpee();
        BattleUntilDarkDrawsDestiny(scn, scn.GetDSFiller(2));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassDestinyDrawResponses();
        assertEquals(1, scn.GetDSTotalDestiny());
    }

    @Test
    public void OpeeSeaKillerStackingIsOptional() {
        var scn = GetScenarioWithOpee();
        BattleUntilDarkDrawsDestiny(scn, scn.GetDSFiller(2));
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.LSDecline();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSFiller(2));
    }

    @Test
    public void OpeeSeaKillerMayNotStackYourOwnBattleDestiny() {
        var scn = GetScenarioWithOpee();
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSExpectDecision("DESTINY_DRAWN");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void OpeeSeaKillerPlacesBothCardsInLostPileWhenTheSameTitleIsDrawn() {
        var scn = GetScenarioWithOpee();
        scn.StackCardsOn(scn.GetLSCard("card"), scn.GetDSFiller(2));
        BattleUntilDarkDrawsDestiny(scn, scn.GetDSFiller(3));
        scn.LSChooseCard(scn.GetDSFiller(2));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSFiller(2), scn.GetDSFiller(3));
        assertEquals(0, scn.GetStackedCards(scn.GetLSCard("card")).size());
    }

    @Test
    public void OpeeSeaKillerKeepsItsCardWhenAnotherTitleIsDrawn() {
        var scn = GetScenarioWithOpee();
        scn.StackCardsOn(scn.GetLSCard("card"), scn.GetDSFiller(2));
        BattleUntilDarkDrawsDestiny(scn, scn.GetDSCard("veers"));
        scn.LSExpectDecision("DESTINY_DRAWN");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetDSFiller(2)));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("veers"));
    }

    @Test
    public void OpeeSeaKillerIsImmuneToAlter() {
        var scn = GetScenarioWithOpee();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("strikeforce"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("alter"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("strikeforce")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("card")));
    }
}
