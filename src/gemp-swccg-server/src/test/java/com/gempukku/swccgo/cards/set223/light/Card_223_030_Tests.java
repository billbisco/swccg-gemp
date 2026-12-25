package com.gempukku.swccgo.cards.set223.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "223_30");
                    put("k2so", "206_5");
                    put("agent", "2_48");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("trooper3", "1_28");
                    put("mosEisley", "1_133");
                    put("bay", "1_129");
                }},
                new HashMap<>() {{
                    put("box", "11_75");
                    put("arica", "601_180");
                    put("yalnal", "1_261");
                    put("arena", "11_94");
                    put("race", "11_79");
                    put("podracer", "11_97");
                }},
                20, 20,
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
    public void ACloseRaceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("A Close Race", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ACloseRaceSuspendsWattosBoxWhileYouOccupyThreeBattlegrounds() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var trooper3 = scn.GetLSCard("trooper3");
        var mosEisley = scn.GetLSCard("mosEisley");
        var bay = scn.GetLSCard("bay");
        var box = scn.GetDSCard("box");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToDSSideOfTable(box);
        scn.MoveLocationToTable(mosEisley);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.MoveCardsToLocation(mosEisley, trooper2);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(box.isSuspended());
        scn.MoveCardsToLocation(bay, trooper3);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(box.isSuspended());
    }

    @Test
    public void ACloseRacePlacesALostUndercoverSpyOutOfPlay() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");
        var k2so = scn.GetLSCard("k2so");
        var agent = scn.GetLSCard("agent");
        var arica = scn.GetDSCard("arica");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToLocation(dsSite, arica, k2so);
        scn.MakeCardGoUndercover(arica);
        scn.MoveCardsToLSHand(agent);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(5);
        scn.LSPlayCard(agent);
        scn.LSChooseCard(k2so);
        scn.LSChooseCard(arica);
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, arica.getZone());
    }

    private int GetForceLostToPodrace(boolean shield) {
        var scn = GetScenario();
        var podracer = scn.GetDSCard("podracer");
        scn.StartGame();
        if (shield)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveLocationToTable(scn.GetDSCard("arena"));
        scn.AttachCardsTo(scn.GetDSCard("arena"), scn.GetDSCard("race"), podracer);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("race"), "Initiate");
        scn.PassAllResponses();
        for (int destiny = 3; destiny <= 7; destiny++) {
            scn.StackCardsOn(podracer, scn.GetDSDestiny(destiny));
            scn.GetDSDestiny(destiny).setRaceDestinyForPlayer(scn.DS);
        }
        scn.LSPass();
        scn.DSPass();
        scn.SkipToPhase(Phase.MOVE);
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetLSLostPileCount();
    }

    @Test
    public void ACloseRaceLosesNoForceToBoontaEvePodrace() {
        assertEquals(0, GetForceLostToPodrace(true));
        assertEquals(6, GetForceLostToPodrace(false));
    }
}
