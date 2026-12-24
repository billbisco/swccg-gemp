package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_112_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("elsek", "8_112");
                    put("avarik", "8_95");
                    put("bike", "8_169");
                    put("walker", "8_172");
                    put("scouttrooper", "8_92");
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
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
    public void SergeantElsekStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("elsek").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BIKER_SCOUT);
        }});
    }

    @Test
    public void SergeantElsekAddsThreeToPowerOfSpeederBikeHePilots() {
        var scn = GetScenario();
        //test1: 1 + 3; a pilot aboard a speeder bike has power 0
        //test2: nothing for another vehicle
        var elsek = scn.GetDSCard("elsek");
        var bike = scn.GetDSCard("bike");
        var walker = scn.GetDSCard("walker");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bike, walker);
        scn.BoardAsPilot(bike, elsek);
        assertEquals(1 + 3, scn.GetPower(bike)); //test1
        scn.MoveCardsToDSHand(elsek);
        scn.BoardAsPilot(walker, elsek);
        assertEquals(3, scn.GetPower(walker)); //test2
    }

    /** Luke battles Vader, Elsek and the other card, and Dark Side draws a battle destiny of 2 (Vader adds 1). */
    private int DSTotalBattleDestinyWith(VirtualTableScenario scn, PhysicalCardImpl other, PhysicalCardImpl otherSite) {
        var luke = scn.GetLSCard("luke");
        var elsek = scn.GetDSCard("elsek");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader, elsek, luke);
        scn.MoveCardsToLocation(otherSite, other);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(2);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassAllResponses();
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void SergeantElsekAddsTwoToYourTotalBattleDestinyWhenInBattleWithAvarik() {
        var scn = GetScenario();
        var avarik = scn.GetDSCard("avarik");
        scn.StartGame();
        assertEquals(2 + 1 + 2, DSTotalBattleDestinyWith(scn, avarik, scn.GetDSStartingLocation()));
    }

    @Test
    public void SergeantElsekDoesNotAddToBattleDestinyWithAnotherBikerScout() {
        var scn = GetScenario();
        var scouttrooper = scn.GetDSCard("scouttrooper");
        scn.StartGame();
        assertEquals(2 + 1, DSTotalBattleDestinyWith(scn, scouttrooper, scn.GetDSStartingLocation()));
    }

    @Test
    public void SergeantElsekDoesNotAddToBattleDestinyWhileAvarikIsElsewhere() {
        var scn = GetScenario();
        var avarik = scn.GetDSCard("avarik");
        scn.StartGame();
        assertEquals(2 + 1, DSTotalBattleDestinyWith(scn, avarik, scn.GetLSStartingLocation()));
    }

    /** Dark Side loses a battle against Luke and Obi-Wan, who draw a battle destiny of 7, and forfeits Elsek. */
    private void DSForfeitsElsekWith(VirtualTableScenario scn, PhysicalCardImpl other, PhysicalCardImpl otherSite) {
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var elsek = scn.GetDSCard("elsek");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, obiwan, elsek);
        scn.MoveCardsToLocation(otherSite, other);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(7);
        scn.SkipToDamageSegment(true);
        assertTrue(scn.GetUnpaidDSBattleDamage() > 3);
        assertTrue(scn.GetUnpaidDSAttrition() > 3);
        scn.DSChooseCard(elsek);
        PassResponsesUntil(scn, () -> !scn.GetCurrentDecision().getText().contains("esponses"));
        assertInZone(Zone.LOST_PILE, elsek);
    }

    @Test
    public void SergeantElsekSatisfiesAllAttritionAndBattleDamageWhenForfeitedAtSameSiteAsYourOtherBikerScout() {
        var scn = GetScenario();
        var scouttrooper = scn.GetDSCard("scouttrooper");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSForfeitsElsekWith(scn, scouttrooper, site);
        assertFalse(scn.IsActiveBattle());
        assertAtLocation(site, scouttrooper);
    }

    @Test
    public void SergeantElsekSatisfiesOnlyHisForfeitWithAnotherTrooperWhoIsNoBikerScout() {
        var scn = GetScenario();
        scn.StartGame();
        DSForfeitsElsekWith(scn, scn.GetDSCard("stormtrooper"), scn.GetDSStartingLocation());
        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.GetUnpaidDSBattleDamage() > 0);
    }

    @Test
    public void SergeantElsekSatisfiesOnlyHisForfeitWhileOtherBikerScoutIsAtAnotherSite() {
        var scn = GetScenario();
        scn.StartGame();
        DSForfeitsElsekWith(scn, scn.GetDSCard("scouttrooper"), scn.GetLSStartingLocation());
        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.GetUnpaidDSBattleDamage() > 0);
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
