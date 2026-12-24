package com.gempukku.swccgo.cards.set6.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shasa", "6_039");
                    put("swamp", "4_87");
                    put("tib", "6_19");
                    put("harc", "7_20");
                    put("palace", "6_81");
                }},
                new HashMap<>() {{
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
    public void ShasaTielStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shasa").getBlueprint();
        
        assertEquals("Shasa Tiel", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void ShasaTielChoosesOrderOfOpponentsForcePileDuringOpponentsTurn() {
        var scn = GetScenario();

        var shasa = scn.GetLSCard("shasa");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), shasa);
        scn.LSActivateForceCheat(3);

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseForceCheat(scn.GetDSForcePileCount());
        var card1 = scn.GetDSDestiny(1);
        var card2 = scn.GetDSDestiny(2);
        scn.MoveCardsToTopOfDSForcePile(card1, card2);
        scn.DSPass();
        scn.LSUseCardAction(shasa, "Examine and reorder");
        scn.PassAllResponses();

        assertTrue(scn.LSDecisionAvailable("Choose next card to put on"));
        scn.LSChooseCard(card2);
        scn.PassAllResponses();

        assertEquals(card1, scn.GetTopOfDSForcePile());
    }

    @Test
    public void ShasaTielIsPowerPlusOneAtASwamp() {
        var scn = GetScenario();

        var shasa = scn.GetLSCard("shasa");
        var swamp = scn.GetLSCard("swamp");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), shasa);
        assertEquals(1, scn.GetPower(shasa));
        scn.MoveCardsToLocation(swamp, shasa);
        assertEquals(2, scn.GetPower(shasa));
    }

    @Test
    public void ShasaTielAtAudienceChamberMakesYourOtherIshiTibsPowerAndForfeitPlusTwo() {
        var scn = GetScenario();
        //test1: no bonus while she is elsewhere
        //test2: at Audience Chamber, your other Ishi Tib is power and forfeit +2 anywhere
        //test3: not herself, nor a character of another species

        var shasa = scn.GetLSCard("shasa");
        var tib = scn.GetLSCard("tib");
        var trooper = scn.GetLSFiller(1);
        var palace = scn.GetLSCard("palace");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(palace);
        scn.MoveCardsToLocation(site, shasa, tib, trooper);
        assertEquals(1, scn.GetPower(tib)); //test1
        assertEquals(2, scn.GetForfeit(tib)); //test1

        scn.MoveCardsToLocation(palace, shasa);
        assertEquals(3, scn.GetPower(tib)); //test2
        assertEquals(4, scn.GetForfeit(tib)); //test2
        assertEquals(1, scn.GetPower(shasa)); //test3
        assertEquals(3, scn.GetForfeit(shasa)); //test3
        assertEquals(1, scn.GetPower(trooper)); //test3
        assertEquals(2, scn.GetForfeit(trooper)); //test3
    }

    @Test
    public void ShasaTielExaminesForcePileForThreeForceOnlyInOpponentsControlPhase() {
        var scn = GetScenario();
        //test1: with 2 Force it may not be used
        //test2: with 3 Force it may, and it uses them
        //test3: once per control phase
        //test4: not in your own control phase

        var shasa = scn.GetLSCard("shasa");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), shasa);
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(shasa)); //test1

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(shasa)); //test4

        scn.EnsureLSForcePile(3);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseForceCheat(scn.GetDSForcePileCount());
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSDestiny(1), scn.GetDSDestiny(2));
        int force = scn.GetLSForcePileCount();
        scn.DSPass();
        scn.LSUseCardAction(shasa, "Examine and reorder");
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount()); //test2
        scn.LSChooseCard(scn.GetDSDestiny(1));
        scn.PassAllResponses();
        assertEquals(scn.GetDSDestiny(2), scn.GetTopOfDSForcePile()); //test2

        scn.EnsureLSForcePile(3);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(shasa)); //test3
    }
}
