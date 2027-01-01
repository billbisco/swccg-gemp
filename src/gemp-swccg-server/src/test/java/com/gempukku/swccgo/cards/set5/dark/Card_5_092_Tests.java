package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bewil", "5_92");
                    put("gate", "2_113");
                    put("heart", "5_143");
                    put("rite", "5_151");
                    put("vader", "1_168");
                    put("lower", "5_171");
                    put("eisley", "1_295");
                }},
                20,
                20,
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
    public void CaptainBewilStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bewil").getBlueprint();

        assertEquals("Captain Bewil", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.CAPTAIN);
        }});
    }

    @Test
    public void CaptainBewilTakesLaserGateHeartOfTheChasmOrRiteOfPassageIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var bewil = scn.GetDSCard("bewil");
        var gate = scn.GetDSCard("gate");
        var heart = scn.GetDSCard("heart");
        var rite = scn.GetDSCard("rite");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        //test1: only those three; test2: once
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, bewil);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(gate, heart, rite, vader);
        scn.DSUseCardAction(bewil);
        assertEquals(3, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(rite);
        scn.PassAllResponses();
        assertInHand(rite);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(bewil)); //test2
    }

    private boolean LukeMayMove(boolean toMobileSite, boolean bewilAtSameSite) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("lower"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        var from = toMobileSite ? scn.GetDSCard("lower") : scn.GetDSCard("eisley");
        scn.MoveCardsToLocation(from, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(bewilAtSameSite ? from : scn.GetLSStartingLocation(), scn.GetDSCard("bewil"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSExpectDecision("Move");
        return scn.LSMoveAvailable(scn.GetLSCard("luke"));
    }

    @Test
    public void CaptainBewilPreventsOpponentsCharactersFromMovingFromSameSiteToMobileSite() {
        //test1: Bewil elsewhere; test2: same site; test3: to a site that is not mobile
        assertTrue(LukeMayMove(true, false)); //test1
        assertFalse(LukeMayMove(true, true)); //test2
        assertTrue(LukeMayMove(false, true)); //test3
    }

    @Test
    public void CaptainBewilDoesNotPreventYourCharactersFromMovingToMobileSite() {
        var scn = GetScenario();
        var bewil = scn.GetDSCard("bewil");
        var vader = scn.GetDSCard("vader");
        var lower = scn.GetDSCard("lower");

        scn.StartGame();
        scn.MoveLocationToTable(lower);
        scn.MoveCardsToLocation(lower, bewil, vader);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(vader));
    }
}
