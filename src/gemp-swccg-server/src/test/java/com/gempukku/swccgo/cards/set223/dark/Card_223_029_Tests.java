package com.gempukku.swccgo.cards.set223.dark;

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

public class Card_223_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("didIt", "11_25");
                    put("k2so", "206_5");
                    put("arena", "11_44");
                    put("race", "11_24");
                    put("podracer", "11_47");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("trooper3", "1_28");
                    put("mosEisley", "1_133");
                    put("bay", "1_129");
                }},
                new HashMap<>() {{
                    put("shield", "223_29");
                    put("arica", "601_180");
                    put("yalnal", "1_261");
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
    public void YouveNeverWonARaceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("You've Never Won A Race?", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
    public void YouveNeverWonARaceSuspendsIDidItUnlessOpponentOccupiesThreeBattlegrounds() {
        var scn = GetScenario();
        var didIt = scn.GetLSCard("didIt");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var trooper3 = scn.GetLSCard("trooper3");
        var mosEisley = scn.GetLSCard("mosEisley");
        var bay = scn.GetLSCard("bay");
        var shield = scn.GetDSCard("shield");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        scn.MoveCardsToLSSideOfTable(didIt);
        scn.MoveLocationToTable(mosEisley);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.MoveCardsToLocation(mosEisley, trooper2);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(didIt.isSuspended());
        scn.MoveCardsToLocation(bay, trooper3);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(didIt.isSuspended());
    }

    @Test
    public void YouveNeverWonARacePlacesALostUndercoverSpyOutOfPlay() {
        var scn = GetScenario();
        var k2so = scn.GetLSCard("k2so");
        var shield = scn.GetDSCard("shield");
        var arica = scn.GetDSCard("arica");
        var yalnal = scn.GetDSCard("yalnal");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        scn.MoveCardsToLocation(dsSite, arica, k2so);
        scn.MakeCardGoUndercover(k2so);
        scn.MoveCardsToDSHand(yalnal);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(5);
        scn.DSPlayCard(yalnal);
        scn.DSChooseCard(arica);
        scn.DSChooseCard(k2so);
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, k2so.getZone());
    }

    private int GetForceLostToPodrace(boolean shield) {
        var scn = GetScenario();
        var podracer = scn.GetLSCard("podracer");
        scn.StartGame();
        if (shield)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.AttachCardsTo(scn.GetLSCard("arena"), scn.GetLSCard("race"), podracer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("race"), "Initiate");
        scn.PassAllResponses();
        for (int destiny = 3; destiny <= 7; destiny++) {
            scn.StackCardsOn(podracer, scn.GetLSDestiny(destiny));
            scn.GetLSDestiny(destiny).setRaceDestinyForPlayer(scn.LS);
        }
        scn.DSPass();
        scn.LSPass();
        scn.SkipToPhase(Phase.MOVE);
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetDSLostPileCount();
    }

    @Test
    public void YouveNeverWonARaceLosesNoForceToBoontaEvePodrace() {
        assertEquals(0, GetForceLostToPodrace(true));
        assertEquals(6, GetForceLostToPodrace(false));
    }
}
