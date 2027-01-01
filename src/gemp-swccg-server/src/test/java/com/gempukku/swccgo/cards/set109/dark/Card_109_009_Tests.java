package com.gempukku.swccgo.cards.set109.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_109_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("iknow", "8_56");
                    put("luke", "1_19");
                    put("sense", "1_109");
                    put("clash", "5_38");
                    put("alter", "1_71");
                    put("revolution", "1_62");
                }},
                new HashMap<>() {{
                    put("crush", "109_9");
                    put("haveyou", "1_248");
                    put("evader", "2_131");
                    put("vader", "1_168");
                    put("blastdoor", "1_210");
                    put("presence", "1_227");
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
    public void CrushTheRebellionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("crush").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENHANCED_CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CrushTheRebellionTakesIHaveYouNowOrEvaderIntoHandOncePerTurn() {
        var scn = GetScenario();
        //test1: only these two cards in the deck may be chosen
        //test2: only once per turn
        //test3: also during the opponent's turn
        var crush = scn.GetDSCard("crush");
        var haveyou = scn.GetDSCard("haveyou");
        var evader = scn.GetDSCard("evader");

        scn.StartGame();
        scn.MoveCardsToDSHand(crush);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(crush);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, crush);
        assertEquals(force, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.MoveCardsToTopOfDSReserveDeck(haveyou, evader);
        scn.DSUseCardAction(crush);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(haveyou, evader)); //test1
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(evader);
        scn.PassAllResponses();
        assertInHand(evader);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(crush)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(crush)); //test3
    }

    /** Light Side plays I Know with Han and Leia for a total of 3 draws. */
    private void LSAddsTwoBattleDestinyAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var iknow = scn.GetLSCard("iknow");
        var vader = scn.GetDSCard("vader");
        var crush = scn.GetDSCard("crush");
        scn.MoveCardsToDSSideOfTable(crush);
        scn.MoveCardsToLocation(site, han, leia, vader);
        scn.MoveCardsToLSHand(iknow);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSPlayCard(iknow, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void CrushTheRebellionOpponentDrawsNoMoreThanTwoBattleDestinyAtMobileSites() {
        var scn = GetScenario();
        //test1: Light Side is limited to 2 at a mobile site

        scn.StartGame();
        LSAddsTwoBattleDestinyAt(scn, scn.GetLSStartingLocation());
        assertEquals(2, scn.GetLSBattleDestinyLimit()); //test1
    }

    @Test
    public void CrushTheRebellionDoesNotLimitBattleDestinyAtOtherSites() {
        var scn = GetScenario();

        scn.StartGame();
        LSAddsTwoBattleDestinyAt(scn, scn.GetDSStartingLocation());
        assertTrue(scn.GetLSBattleDestinyLimit() >= 3);
    }

    @Test
    public void CrushTheRebellionDoesNotLimitYourOwnBattleDestinyAtMobileSites() {
        var scn = GetScenario();
        //test1: 1 for ability and 2 for I Have You Now against Luke
        var luke = scn.GetLSCard("luke");
        var crush = scn.GetDSCard("crush");
        var haveyou = scn.GetDSCard("haveyou");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToDSSideOfTable(crush);
        scn.MoveCardsToLocation(site, luke, vader);
        scn.MoveCardsToDSHand(haveyou);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(haveyou);
        scn.PassAllResponses();
        assertTrue(scn.GetDSBattleDestinyLimit() >= 3); //test1
    }

    /** Dark Side plays Evader while Light Side holds Sense. */
    private void DSPlaysEvaderAgainstRevolution(VirtualTableScenario scn) {
        var revolution = scn.GetLSCard("revolution");
        var sense = scn.GetLSCard("sense");
        var luke = scn.GetLSCard("luke");
        var evader = scn.GetDSCard("evader");
        scn.AttachCardsTo(scn.GetDSStartingLocation(), revolution);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLSHand(sense);
        scn.MoveCardsToDSHand(evader);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(evader);
    }

    @Test
    public void CrushTheRebellionMakesEvaderImmuneToSense() {
        var scn = GetScenario();
        //test1: without Crush The Rebellion Sense may be played
        //test2: with it Sense may not
        var sense = scn.GetLSCard("sense");

        var without = GetScenario();
        without.StartGame();
        DSPlaysEvaderAgainstRevolution(without);
        assertTrue(without.LSCardPlayAvailable(without.GetLSCard("sense"))); //test1
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("crush"));
        DSPlaysEvaderAgainstRevolution(scn);
        scn.LSExpectDecision("Evader");
        assertFalse(scn.LSCardPlayAvailable(sense)); //test2
    }

    /** Light Side plays Clash Of Sabers to cancel Presence Of The Force. */
    private void LSPlaysClashOfSabers(VirtualTableScenario scn) {
        var clash = scn.GetLSCard("clash");
        var crush = scn.GetDSCard("crush");
        var presence = scn.GetDSCard("presence");
        scn.MoveCardsToDSSideOfTable(crush);
        scn.AttachCardsTo(scn.GetDSStartingLocation(), presence);
        scn.MoveCardsToLSHand(clash);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(clash, "Presence Of The Force");
        scn.LSChooseCard(presence);
    }

    @Test
    public void CrushTheRebellionMayLoseOneForceToCancelClashOfSabers() {
        var scn = GetScenario();
        //test1: costs 1 Force lost
        //test2: Clash Of Sabers has no effect
        var clash = scn.GetLSCard("clash");
        var crush = scn.GetDSCard("crush");
        var presence = scn.GetDSCard("presence");

        scn.StartGame();
        LSPlaysClashOfSabers(scn);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(crush);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount()); //test1
        assertInZone(Zone.ATTACHED, presence); //test2
        assertInZone(Zone.LOST_PILE, clash);
    }

    @Test
    public void CrushTheRebellionMayDeclineToCancelClashOfSabers() {
        var scn = GetScenario();
        var presence = scn.GetDSCard("presence");

        scn.StartGame();
        LSPlaysClashOfSabers(scn);
        int lost = scn.GetDSLostPileCount();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, presence);
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void CrushTheRebellionIsImmuneToAlter() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");
        var crush = scn.GetDSCard("crush");
        var blastdoor = scn.GetDSCard("blastdoor");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(crush, blastdoor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        assertTrue(scn.LSHasCardChoiceAvailable(blastdoor));
        assertFalse(scn.LSHasCardChoiceAvailable(crush));
    }
}
