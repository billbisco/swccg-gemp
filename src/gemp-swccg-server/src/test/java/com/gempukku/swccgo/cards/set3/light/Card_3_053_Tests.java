package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("failed", "3_53");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("ozzel", "3_82");
                    put("stormtrooper", "1_194");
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
    public void YouHaveFailedMeForTheLastTimeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("failed").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side starts a battle at the Marketplace while Light Side holds the card. */
    private void DSStartsBattle(VirtualTableScenario scn) {
        var failed = scn.GetLSCard("failed");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(failed);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("ptional responses");
    }

    @Test
    public void YouHaveFailedMeForTheLastTimeMakesLeaderLostIfOpponentDoesNotWinBattle() {
        var scn = GetScenario();
        //test1: only a leader of ability < 6 in the battle may be targeted
        //test2: nothing happens until the battle is decided
        //test3: then he is lost before anything can be forfeited
        var failed = scn.GetLSCard("failed");
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var ozzel = scn.GetDSCard("ozzel");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, vader, ozzel);
        scn.MoveCardsToLocation(site, tarkin, stormtrooper, luke, obiwan);
        DSStartsBattle(scn);
        scn.LSPlayCard(failed);
        assertTrue(scn.LSHasCardChoiceAvailable(tarkin));
        assertTrue(scn.LSHasCardChoicesNotAvailable(stormtrooper, ozzel)); //test1
        scn.LSChooseCard(tarkin);
        scn.PassAllResponses();
        assertAtLocation(site, tarkin); //test2
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, tarkin); //test3
    }

    @Test
    public void YouHaveFailedMeForTheLastTimeLeavesLeaderAloneIfOpponentWinsBattle() {
        var scn = GetScenario();
        var failed = scn.GetLSCard("failed");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, vader);
        scn.MoveCardsToLocation(site, tarkin, stormtrooper, trooper);
        DSStartsBattle(scn);
        scn.LSPlayCard(failed);
        scn.LSChooseCard(tarkin);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);

        scn.LSPayBattleDamageFromCardInPlay(trooper);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertAtLocation(site, tarkin);
    }

    @Test
    public void YouHaveFailedMeForTheLastTimePlacesOzzelOutOfPlay() {
        var scn = GetScenario();
        var failed = scn.GetLSCard("failed");
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var vader = scn.GetDSCard("vader");
        var ozzel = scn.GetDSCard("ozzel");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, vader);
        scn.MoveCardsToLocation(site, ozzel, stormtrooper, luke, obiwan);
        DSStartsBattle(scn);
        scn.LSPlayCard(failed);
        scn.LSChooseCard(ozzel);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, ozzel);
    }

    @Test
    public void YouHaveFailedMeForTheLastTimeCannotBePlayedWithoutVaderOnTable() {
        var scn = GetScenario();
        var failed = scn.GetLSCard("failed");
        var luke = scn.GetLSCard("luke");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, tarkin, luke);
        DSStartsBattle(scn);
        assertFalse(scn.LSCardPlayAvailable(failed));
    }

    @Test
    public void YouHaveFailedMeForTheLastTimeCannotTargetVaderHimselfOrNonLeaders() {
        var scn = GetScenario();
        var failed = scn.GetLSCard("failed");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, tarkin);
        scn.MoveCardsToLocation(site, vader, stormtrooper, luke);
        DSStartsBattle(scn);
        scn.LSExpectDecision("BATTLE_INITIATED");
        assertFalse(scn.LSCardPlayAvailable(failed));
    }

    @Test
    public void YouHaveFailedMeForTheLastTimeCannotBePlayedWhenYouInitiateTheBattle() {
        var scn = GetScenario();
        var failed = scn.GetLSCard("failed");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, vader);
        scn.MoveCardsToLocation(site, tarkin, luke);
        scn.MoveCardsToLSHand(failed);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSExpectDecision("BATTLE_INITIATED");
        assertFalse(scn.LSCardPlayAvailable(failed));
    }
}
