package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_141_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("saber", "1_157");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("focused", "5_141"); // Focused Attack
                    put("dsas", "7_303"); // Death Star Assault Squadron
                    put("vader", "1_168"); // Darth Vader
                    put("db", "1_291"); // Tatooine: Docking Bay 94
                    put("circle", "1_271");
                    put("tie", "1_306");
                    put("system", "1_289");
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
    public void FocusedAttackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("focused").getBlueprint();
        
        assertEquals("Focused Attack", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void FocusedAttackCannotPlayWithOnlyDSASInBattle() {
        var scn = GetScenario();

        var trooper = scn.GetLSFiller(1);
        var focused = scn.GetDSCard("focused");
        var dsas = scn.GetDSCard("dsas");
        var db = scn.GetDSCard("db");

        scn.StartGame();
        scn.MoveCardsToDSHand(focused);
        scn.MoveLocationToTable(db);
        scn.MoveCardsToLocation(db, dsas, trooper);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(db);

        assertFalse(scn.DSCardPlayAvailable(focused));
    }

    @Test
    public void FocusedAttackCanPlayWithCharacterVaderInBattle() {
        var scn = GetScenario();

        var trooper = scn.GetLSFiller(1);
        var focused = scn.GetDSCard("focused");
        var vader = scn.GetDSCard("vader");
        var db = scn.GetDSCard("db");

        scn.StartGame();
        scn.MoveCardsToDSHand(focused);
        scn.MoveLocationToTable(db);
        scn.MoveCardsToLocation(db, vader, trooper);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(db);

        assertTrue(scn.DSCardPlayAvailable(focused));
    }

    @Test
    public void FocusedAttackAddsVadersAbilityToPowerAndTakesAwayImmunityAndBattleDestinyForTheTurn() {
        var scn = GetScenario();
        //test1: before, power 6 with immunity to attrition and one battle destiny
        //test2: after, power 12, no immunity and no battle destiny
        //test3: it lasts for the remainder of the turn, after the battle
        //test4: next turn all is back to normal

        var focused = scn.GetDSCard("focused");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(focused);
        scn.MoveCardsToLocation(site, vader, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(6, scn.GetPower(vader)); //test1
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), vader)); //test1
        assertEquals(1, scn.GetDSBattleDestinyCount()); //test1

        scn.DSPlayCard(focused);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(12, scn.GetPower(vader)); //test2
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), vader)); //test2
        assertEquals(0, scn.GetDSBattleDestinyCount()); //test2
        assertInZone(Zone.TOP_OF_LOST_PILE, focused);

        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(12, scn.GetPower(vader)); //test3
        scn.SkipToLSTurn();
        assertEquals(6, scn.GetPower(vader)); //test4
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), vader)); //test4
    }

    @Test
    public void FocusedAttackMayNotBePlayedInABattleAtASystem() {
        var scn = GetScenario();

        var system = scn.GetDSCard("system");
        var tie = scn.GetDSCard("tie");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToDSHand(scn.GetDSCard("focused"));
        scn.MoveCardsToLocation(system, tie, falcon);
        scn.BoardAsPilot(tie, scn.GetDSCard("vader"));
        scn.BoardAsPilot(falcon, scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("focused")));
    }

    /** Vader (power 6) duels Obi-Wan (power 5, armed with a lightsaber: 7); stops where duel destinies may be added. */
    private void InitiateDuel(VirtualTableScenario scn) {
        var circle = scn.GetDSCard("circle");
        var vader = scn.GetDSCard("vader");
        var obi = scn.GetLSCard("obi");

        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("focused"), circle);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, obi);
        scn.AttachCardsTo(obi, scn.GetLSCard("saber"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(circle);
        scn.DSChooseCard(obi);
        scn.DSChooseCard(vader);
        scn.PassResponses("Use 1 Force");
        scn.PassResponses("Playing ");
        scn.PassResponses("DUEL_INITIATED");
        scn.DSExpectDecision("Duel - add or modify duel destinies");
    }

    @Test
    public void FocusedAttackAddsOneDestinyToYourTotalInADuel() {
        var scn = GetScenario();
        var focused = scn.GetDSCard("focused");

        InitiateDuel(scn);
        scn.DSPlayCard(focused, "Add one duel destiny");
        scn.PassAllResponses();

        // 6 + 4 against 7
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obi"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertInZone(Zone.LOST_PILE, focused);
    }

    @Test
    public void FocusedAttackDuelDestinyMayBeDeclined() {
        var scn = GetScenario();

        InitiateDuel(scn);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("focused")));
        scn.DSPass();
        scn.PassAllResponses();

        // 6 against 7
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("vader"));
        assertInHand(scn.GetDSCard("focused"));
    }
}
