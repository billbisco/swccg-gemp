package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_065_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guide", "8_65");
                    put("scout", "10_10");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("bunkerscout", "10_10");
                }},
                new HashMap<>() {{
                    put("bunker", "8_160");
                    put("vader", "1_168");
                    put("boba", "105_4");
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
    public void WookieeGuideStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("guide").getBlueprint();

        assertEquals("Wookiee Guide", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void BattleUntilAttritionCalculated(VirtualTableScenario scn, PhysicalCardImpl... characters) {
        var guide = scn.GetLSCard("guide");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, characters);
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLSHand(guide);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(1);
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();

        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_BOTH_PLAYERS");
        scn.DSPass();
    }

    /** Attrition is 5 + 1 (Darth Vader); the destiny drawn for the Interrupt is 2. */
    private void SubtractTwoFromAttrition(VirtualTableScenario scn) {
        var guide = scn.GetLSCard("guide");
        assertEquals(6, scn.GetUnpaidLSAttrition()); //test1
        scn.LSPlayCard(guide, "Reduce opponent's attrition");
        scn.PassAllResponses();
        assertEquals(4, scn.GetUnpaidLSAttrition()); //test2
        assertInZone(Zone.TOP_OF_USED_PILE, guide);
    }

    @Test
    public void WookieeGuideAddsOneToLandspeedOfYourScoutAtExteriorPlanetSiteForRemainderOfTurn() {
        var scn = GetScenario();
        var guide = scn.GetLSCard("guide");
        var scout = scn.GetLSCard("scout");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout, han);
        scn.MoveCardsToLSHand(guide);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPlayCard(guide);
        assertTrue(scn.LSHasCardChoiceAvailable(scout));
        assertTrue(scn.LSHasCardChoiceNotAvailable(han));
        scn.LSChooseCard(scout);
        scn.PassAllResponses();
        assertEquals(2, scn.GetLandspeed(scout));
        assertInZone(Zone.TOP_OF_USED_PILE, guide);
        scn.SkipToDSTurn();
        assertEquals(1, scn.GetLandspeed(scout));
    }

    @Test
    public void WookieeGuideDoesNotTargetScoutAtInteriorSite() {
        var scn = GetScenario();
        var guide = scn.GetLSCard("guide");
        var scout = scn.GetLSCard("scout");
        var bunker = scn.GetDSCard("bunker");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, scout);
        scn.MoveCardsToLSHand(guide);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(guide));
    }

    @Test
    public void WookieeGuideDrawsDestinyToSubtractFromAttritionWhenHanIsWithChewie() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");

        BattleUntilAttritionCalculated(scn, han, chewie);
        SubtractTwoFromAttrition(scn);
    }

    @Test
    public void WookieeGuideDrawsDestinyToSubtractFromAttritionWhenHanIsWithLeia() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");

        BattleUntilAttritionCalculated(scn, han, leia);
        SubtractTwoFromAttrition(scn);
    }

    @Test
    public void WookieeGuideDoesNotSubtractFromAttritionWithoutHan() {
        var scn = GetScenario();
        var guide = scn.GetLSCard("guide");
        var chewie = scn.GetLSCard("chewie");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");

        BattleUntilAttritionCalculated(scn, chewie, leia, luke);
        scn.LSExpectDecision("INITIAL_ATTRITION_CALCULATED");
        assertFalse(scn.LSCardPlayAvailable(guide));
    }

    @Test
    public void WookieeGuideDoesNotSubtractFromAttritionWithoutLeiaOrChewie() {
        var scn = GetScenario();
        var guide = scn.GetLSCard("guide");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");

        BattleUntilAttritionCalculated(scn, han, luke);
        scn.LSExpectDecision("INITIAL_ATTRITION_CALCULATED");
        assertFalse(scn.LSCardPlayAvailable(guide));
    }
}
