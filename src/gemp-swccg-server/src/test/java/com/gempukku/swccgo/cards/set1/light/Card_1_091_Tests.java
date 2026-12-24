package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_091_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("badFeeling", "1_91"); // I've Got A Bad Feeling About This
                    put("falcon", "13_21"); // Han, Chewie, And The Falcon
                    put("han", "1_11"); // Han Solo
                    put("db", "1_129"); // Tatooine: Docking Bay 94
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("guard", "6_105");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                10,
                10,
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
    public void IveGotABadFeelingAboutThisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("badFeeling").getBlueprint();
        
        assertEquals("I've Got A Bad Feeling About This", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void IveGotABadFeelingAboutThisDoublesWithHanOnlyAsPermanentPilot() {
        var scn = GetScenario();

        var badFeeling = scn.GetLSCard("badFeeling");
        var falcon = scn.GetLSCard("falcon");
        var db = scn.GetLSCard("db");
        var ds1 = scn.GetDSFiller(1);
        var ds2 = scn.GetDSFiller(2);
        var ds3 = scn.GetDSFiller(3);
        var ds4 = scn.GetDSFiller(4);
        var ds5 = scn.GetDSFiller(5);

        scn.StartGame();
        scn.MoveCardsToLSHand(badFeeling);
        scn.MoveLocationToTable(db);
        scn.MoveCardsToLocation(db, falcon, ds1, ds2, ds3, ds4, ds5);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(db);

        assertTrue(scn.LSCardPlayAvailable(badFeeling, "Double opponent's battle damage"));
        assertFalse(scn.LSCardPlayAvailable(badFeeling, "Triple opponent's battle damage"));
    }

    @Test
    public void IveGotABadFeelingAboutThisTriplesWithCharacterHanPresentInBattle() {
        var scn = GetScenario();

        var badFeeling = scn.GetLSCard("badFeeling");
        var han = scn.GetLSCard("han");
        var db = scn.GetLSCard("db");
        var ds1 = scn.GetDSFiller(1);
        var ds2 = scn.GetDSFiller(2);
        var ds3 = scn.GetDSFiller(3);
        var ds4 = scn.GetDSFiller(4);
        var ds5 = scn.GetDSFiller(5);

        scn.StartGame();
        scn.MoveCardsToLSHand(badFeeling);
        scn.MoveLocationToTable(db);
        scn.MoveCardsToLocation(db, han, ds1, ds2, ds3, ds4, ds5);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(db);

        assertTrue(scn.LSCardPlayAvailable(badFeeling, "Triple opponent's battle damage"));
    }

    /** Light Side (power 3 or 4) battles a Gamorrean Guard (power 4, too little ability for a destiny) and wins with a destiny of 5. */
    private void InitiateAndPlay(VirtualTableScenario scn, String text, PhysicalCardImpl...rebels) {
        var badFeeling = scn.GetLSCard("badFeeling");
        var site = scn.GetDSStartingLocation();

        scn.MoveCardsToLSHand(badFeeling);
        scn.MoveCardsToLocation(site, rebels);
        scn.MoveCardsToLocation(site, scn.GetDSCard("guard"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(5);
        scn.LSInitiateBattle(site);
        scn.LSPlayCard(badFeeling, text);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, badFeeling);
    }

    @Test
    public void IveGotABadFeelingAboutThisDoublesOpponentsBattleDamageIfYouWin() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        InitiateAndPlay(scn, "Double opponent's battle damage", luke);
        scn.SkipToDamageSegment(true);

        // 3 power + 5 destiny against 4 power
        assertTrue(scn.LSWonBattle());
        assertEquals(8, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void IveGotABadFeelingAboutThisTriplesOpponentsBattleDamageIfHanIsPresentAndYouWin() {
        var scn = GetScenario();

        var han = scn.GetLSCard("han");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        InitiateAndPlay(scn, "Triple opponent's battle damage", han, trooper);
        scn.SkipToDamageSegment(true);

        // Han may redraw; Light Side keeps the destiny
        scn.PassAllResponses();

        // 3 + 1 power + 5 destiny against 5 power
        assertTrue(scn.LSWonBattle());
        assertEquals(12, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void IveGotABadFeelingAboutThisDoesNotMultiplyYourOwnBattleDamageIfYouLose() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        InitiateAndPlay(scn, "Double opponent's battle damage", luke);
        scn.SkipToDamageSegment(false);

        assertFalse(scn.LSWonBattle());
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        assertEquals(0, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void IveGotABadFeelingAboutThisNeedsLessPowerThanOpponent() {
        var scn = GetScenario();
        //test1: equal power is not less
        //test2: one less is

        var badFeeling = scn.GetLSCard("badFeeling");
        var trooper = scn.GetLSCard("trooper");
        var dsTrooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(badFeeling);
        scn.MoveCardsToLocation(site, trooper, dsTrooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertFalse(scn.LSCardPlayAvailable(badFeeling)); //test1

        scn = GetScenario();
        badFeeling = scn.GetLSCard("badFeeling");
        site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(badFeeling);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("trooper"), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        assertTrue(scn.LSCardPlayAvailable(badFeeling, "Double opponent's battle damage")); //test2
    }

    @Test
    public void IveGotABadFeelingAboutThisMayNotBePlayedWhenOpponentInitiatesBattle() {
        var scn = GetScenario();

        var badFeeling = scn.GetLSCard("badFeeling");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(badFeeling);
        scn.MoveCardsToLocation(site, luke, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);

        // Light Side is not asked for a response
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }
}
