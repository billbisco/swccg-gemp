package com.gempukku.swccgo.cards.set3.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Bacta Tank */
public class Card_3_032_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_32"); // Bacta Tank
                    put("luke", "1_19"); // Luke Skywalker
                    put("droid", "1_5"); // C-3PO (See-Threepio)
                    put("jawa", "12_9"); // Jawa
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BactaTankStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Bacta Tank", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BactaTankUsesFourForceToDeployOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetLSForcePileCount());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
    }

    /** Vader wins a battle at Marketplace, and Light Side forfeits the given characters. */
    private void Forfeit(VirtualTableScenario scn, PhysicalCardImpl... characters) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), characters);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
    }

    @Test
    public void BactaTankPlacesCharacterJustLostHereThenTakesPatientIntoHandForItsDeployCost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        Forfeit(scn, scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Stack");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("luke")));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take 'patient' into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("luke"));
        assertEquals(force - scn.GetLSCard("luke").getBlueprint().getDeployCost(), scn.GetLSForcePileCount(), scn.epsilon);
    }

    @Test
    public void BactaTankTakesPatientWhoseDeployCostIsAnAsteriskIntoHandForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.StackCardsOn(scn.GetLSCard("card"), scn.GetLSCard("jawa"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take 'patient' into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("jawa"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void BactaTankMayNotHoldSecondPatient() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.StackCardsOn(scn.GetLSCard("card"), scn.GetLSFiller(1));
        Forfeit(scn, scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertFalse(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("luke")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
    }

    @Test
    public void BactaTankMayNotHoldDroid() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        Forfeit(scn, scn.GetLSCard("luke"), scn.GetLSCard("droid"));
        scn.LSChooseCard(scn.GetLSCard("droid"));
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("droid")));
    }
}
