package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shocking", "5_068");
                    put("falcon", "1_143");
                    put("han", "1_011");
                    put("access", "1_108");
                    put("access2", "1_108");
                    put("r2", "2_14");
                    put("site", "1_132");
                    put("site2", "1_139");
                }},
                new HashMap<>() {{
                    put("conquest", "2_152");
                    put("battery", "1_323"); //Turbolaser Battery
                    put("monnok", "2_135");
                }},
                10,
                10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ShockingInformationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shocking").getBlueprint();
        assertEquals("Shocking Information", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void ShockingInformationMakesCardAllowingScanLostWithCardsOnItAndFourForce() {
        //test1: opponent still looks through hand
        //test2: opponent loses 4 Force
        //test3: card allowing the scan is lost
        //test4: weapon on that card is lost too
        var scn = GetScenario();

        var shocking = scn.GetLSCard("shocking");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var conquest = scn.GetDSCard("conquest");
        var battery = scn.GetDSCard("battery");
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(shocking);
        scn.MoveCardsToLocation(system, falcon, conquest);
        scn.BoardAsPilot(falcon, han);
        scn.AttachCardsTo(conquest, battery);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(system, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass(); //BATTLE_INITIATED - Optional responses
        scn.DSUseCardAction(conquest, "Peek at opponent's hand");
        assertTrue(scn.LSCardPlayAvailable(shocking));
        scn.LSPlayCard(shocking);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("Opponent's hand")); //test1
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("Choose card to put on Lost Pile"));
        scn.DSChooseCard(conquest);
        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, conquest); //test3
        assertInZone(Zone.LOST_PILE, battery); //test4
        assertEquals(6, scn.GetDSLostPileCount()); //test2: 4 Force, Conquest and its weapon
    }

    @Test
    public void ShockingInformationDisablesScompLinksAtTheTargetedLocationForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only a location with a Scomp link may be targeted
        //test2: a droid at that location cannot use the Scomp link this turn
        //test3: a droid at a Scomp link elsewhere still can
        //test4: next turn the Scomp link works again

        var shocking = scn.GetLSCard("shocking");
        var access = scn.GetLSCard("access");
        var r2 = scn.GetLSCard("r2");
        var site = scn.GetLSCard("site");
        var site2 = scn.GetLSCard("site2");

        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveLocationToTable(site2);
        scn.MoveCardsToLSHand(shocking, access);
        scn.MoveCardsToLocation(site, r2);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(access));
        scn.LSPlayCard(shocking);
        assertTrue(scn.LSHasCardChoicesAvailable(site, site2));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation())); //test1
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, shocking);

        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(access)); //test2
        scn.MoveCardsToLocation(site2, r2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(access)); //test3

        scn.MoveCardsToLocation(site, r2);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(access)); //test4
    }

    @Test
    public void ShockingInformationMayNotBePlayedAgainstMonnok() {
        var scn = GetScenario();

        var shocking = scn.GetLSCard("shocking");
        var monnok = scn.GetDSCard("monnok");

        scn.StartGame();
        scn.MoveCardsToLSHand(shocking);
        scn.MoveCardsToDSHand(monnok);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayLostInterrupt(monnok);
        scn.LSExpectDecision("Use 4 Force - Optional responses");
        assertFalse(scn.LSCardPlayAvailable(shocking));
        // Light Side gets no chance to play it before the hand is shown
        scn.PassAllResponsesUntil("Opponent's hand");
        assertInHand(shocking);
    }
}
