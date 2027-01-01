package com.gempukku.swccgo.cards.set1.dark;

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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Physical Choke battle-won option needs a present Dark Jedi. Dark_Jedi already requires character,
 * and is wired through personaPresentInBattle. These tests cover the Rebel Trooper mode still working
 * and document that DSAS alone does not unlock the top-level Rebel Trooper path incorrectly.
 */
public class Card_1_264_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebelTrooper", "1_28"); // Rebel Trooper (approx; may adjust)
                    put("luke", "1_19");
                    put("leia", "2_16");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("choke", "1_264"); // Physical Choke
                    put("dsas", "7_303"); // Death Star Assault Squadron
                    put("db", "1_291"); // Tatooine: Docking Bay 94
                    put("vader", "1_168");
                    put("tarkin", "1_179");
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
    public void PhysicalChokeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("choke").getBlueprint();
        
        assertEquals("Physical Choke", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PhysicalChokeRebelTrooperModeStillAvailableWithDSASOnTable() {
        var scn = GetScenario();

        var choke = scn.GetDSCard("choke");
        var dsas = scn.GetDSCard("dsas");
        var db = scn.GetDSCard("db");
        var trooper = scn.GetLSCard("rebelTrooper");

        scn.StartGame();
        scn.MoveCardsToDSHand(choke);
        scn.MoveLocationToTable(db);
        scn.MoveCardsToLocation(db, dsas, trooper);

        scn.SkipToPhase(Phase.CONTROL);

        assertTrue(scn.DSCardPlayAvailable(choke, "Choke a Rebel Trooper"));
        // battle-won Dark Jedi mode is not a top-level action; DSAS must not invent one
        assertFalse(scn.DSCardPlayAvailable(choke, "Choke an opponent's character"));
    }

    @Test
    public void PhysicalChokeCausesARebelTrooperToBeImmediatelyLost() {
        var scn = GetScenario();
        //test1: only the Rebel Trooper is a target, not another Rebel nor a stormtrooper
        //test2: the trooper is lost without a destiny draw and without using Force

        var choke = scn.GetDSCard("choke");
        var trooper = scn.GetLSCard("rebelTrooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(choke);
        scn.MoveCardsToLocation(site, trooper, trooper2, luke, stormtrooper);

        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSPlayCard(choke, "Choke a Rebel Trooper");
        assertTrue(scn.DSHasCardChoicesAvailable(trooper, trooper2));
        assertTrue(scn.DSHasCardChoicesNotAvailable(luke, stormtrooper)); //test1
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, trooper);
        assertAtLocation(site, trooper2, luke, stormtrooper);
        assertInZone(Zone.TOP_OF_LOST_PILE, choke);
        assertEquals(force, scn.GetDSForcePileCount()); //test2
        assertEquals(reserve, scn.GetDSReserveDeckCount()); //test2
    }

    /** Vader wins a battle against Luke (ability 4); stops at the window after Dark Side has won. */
    private void WinBattle(VirtualTableScenario scn, String dsCharacter) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("choke"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard(dsCharacter));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
    }

    @Test
    public void PhysicalChokeAfterWinningABattleLosesACharacterIfDestinyIsHigherThanAbility() {
        var scn = GetScenario();

        var choke = scn.GetDSCard("choke");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        WinBattle(scn, "vader");
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(5);
        scn.DSPlayCard(choke, "Choke an opponent's character");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, luke);
        assertInZone(Zone.LOST_PILE, choke);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void PhysicalChokeAfterWinningABattleDoesNothingIfDestinyEqualsAbility() {
        var scn = GetScenario();

        var choke = scn.GetDSCard("choke");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        WinBattle(scn, "vader");
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(choke, "Choke an opponent's character");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();

        assertAtLocation(site, luke);
        assertInZone(Zone.TOP_OF_LOST_PILE, choke);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void PhysicalChokeAfterWinningABattleNeedsADarkJediPresent() {
        var scn = GetScenario();

        scn.StartGame();
        WinBattle(scn, "tarkin");

        // Dark Side is not asked for a response: Light Side already pays battle damage
        assertTrue(scn.DSWonBattle());
        assertTrue(scn.AwaitingLSBattleDamagePayment());
    }

    @Test
    public void PhysicalChokeAfterWinningABattleNeedsOneForce() {
        var scn = GetScenario();

        var choke = scn.GetDSCard("choke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(choke);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DrainDSForcePileTo(0);
        scn.SkipToDamageSegment(false);

        assertTrue(scn.DSWonBattle());
        assertTrue(scn.AwaitingLSBattleDamagePayment());
    }

    @Test
    public void PhysicalChokeMayNotBeUsedAfterLosingABattle() {
        var scn = GetScenario();

        var choke = scn.GetDSCard("choke");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(choke);
        scn.MoveCardsToLocation(site, luke, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(7);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseNo();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        scn.PassAllResponses();

        assertTrue(scn.LSWonBattle());
        assertTrue(scn.AwaitingDSBattleDamagePayment());
    }
}
