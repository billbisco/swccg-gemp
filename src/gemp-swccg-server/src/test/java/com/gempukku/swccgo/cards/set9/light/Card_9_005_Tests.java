package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Taking Them With Us */
public class Card_9_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("system", "1_127"); // Tatooine
                    put("camp", "1_131"); // Tatooine: Jawa Camp
                    put("capital", "9_79"); // Mon Calamari Star Cruiser
                    put("cannon", "9_89"); // Heavy Turbolaser Battery
                    put("warrior", "2_5"); // Commander Vanden Willard
                    put("pilot", "1_3"); // Biggs Darklighter
                    put("fighter", "1_146"); // X-wing
                    put("order", "9_5"); // Taking Them With Us
                }},
                new HashMap<>() {{
                    put("capital", "1_302"); // Imperial-Class Star Destroyer
                    put("cannon", "1_323"); // Turbolaser Battery
                    put("warrior", "1_178"); // General Tagge
                    put("pilot", "1_167"); // Commander Praji
                    put("fighter", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TakingThemWithUsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("order").getBlueprint();

        assertEquals("Taking Them With Us", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ADMIRALS_ORDER);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Tatooine system and Jawa Camp, with your unarmed or armed capital starship against the opponent's. */
    private VirtualTableScenario GetSpaceScenario(boolean ownArmed, boolean opponentArmed, boolean order) {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(scn.GetLSCard("camp"));
        if (order)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("capital"), scn.GetDSCard("capital"), scn.GetDSCard("fighter"));
        if (ownArmed)
            scn.AttachCardsTo(scn.GetLSCard("capital"), scn.GetLSCard("cannon"));
        if (opponentArmed)
            scn.AttachCardsTo(scn.GetDSCard("capital"), scn.GetDSCard("cannon"));
        return scn;
    }

    private void InitiateBattle(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.LSInitiateBattle(scn.GetLSCard("system"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void TakingThemWithUsLetsEachPlayerWithArmedCapitalStarshipDrawOneBattleDestinyIfUnableToOtherwise() {
        //test1: only your capital starship is armed
        //test2: only the opponent's capital starship is armed
        //test3: both are armed, but the Admiral's Order is not on table
        for (int test = 1; test <= 3; ++test) {
            var scn = GetSpaceScenario(test != 2, test != 1, test != 3);
            InitiateBattle(scn);
            assertEquals(test == 1 ? 1 : 0, scn.GetLSBattleDestinyCount());
            assertEquals(test == 2 ? 1 : 0, scn.GetDSBattleDestinyCount());
        }
    }

    @Test
    public void TakingThemWithUsLetsEachPlayerReduceDefenseValueOfOpponentsCapitalStarshipOncePerBattle() {
        var scn = GetSpaceScenario(true, true, true);
        var order = scn.GetLSCard("order");
        var own = scn.GetLSCard("capital");
        var opponents = scn.GetDSCard("capital");
        int ownDefense = scn.GetDefense(own);
        int opponentsDefense = scn.GetDefense(opponents);
        InitiateBattle(scn);

        assertTrue(scn.LSCardActionAvailable(order, "Reduce defense value"));
        scn.LSUseCardAction(order, "Reduce defense value");
        if (scn.LSDecisionAvailable("Choose capital starship")) {
            // neither your own starship nor the opponent's starfighter
            assertEquals(1, scn.LSGetCardChoiceCount());
            scn.LSChooseCard(opponents);
        }
        scn.PassAllResponses();
        assertEquals(opponentsDefense - 4, scn.GetDefense(opponents));
        assertEquals(ownDefense, scn.GetDefense(own));

        // the opponent may do so too, although it is your Admiral's Order
        assertTrue(scn.DSCardActionAvailable(order, "Reduce defense value"));
        scn.DSUseCardAction(order, "Reduce defense value");
        if (scn.DSDecisionAvailable("Choose capital starship"))
            scn.DSChooseCard(own);
        scn.PassAllResponses();
        assertEquals(ownDefense - 4, scn.GetDefense(own));

        // once per battle each
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(order));
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(order));
    }

    @Test
    public void TakingThemWithUsDefenseValueReductionLastsUntilEndOfBattle() {
        var scn = GetSpaceScenario(true, false, true);
        var order = scn.GetLSCard("order");
        var opponents = scn.GetDSCard("capital");
        int defense = scn.GetDefense(opponents);
        InitiateBattle(scn);
        scn.LSUseCardAction(order, "Reduce defense value");
        if (scn.LSDecisionAvailable("Choose capital starship"))
            scn.LSChooseCard(opponents);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(0);
        scn.SkipToPowerSegment();
        assertEquals(defense - 4, scn.GetDefense(opponents));
        scn.SkipBattleDestinyDraws(true);
        scn.PassAllResponses();
        scn.PassDamageSegmentActions();
        if (scn.AwaitingLSBattleDamagePayment())
            scn.LSPayRemainingBattleDamageFromReserveDeck();
        if (scn.AwaitingDSBattleDamagePayment())
            scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertEquals(defense, scn.GetDefense(opponents));
    }

    @Test
    public void TakingThemWithUsDefenseValueReductionNeedsYourArmedCapitalStarshipInBattle() {
        var scn = GetSpaceScenario(false, true, true);
        InitiateBattle(scn);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("order")));
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(scn.GetLSCard("order"), "Reduce defense value"));
    }

    @Test
    public void TakingThemWithUsImprovesYourNonPilotWarriorsAtSitesRelatedToSystemsYouOccupy() {
        //test1: you occupy the related system
        //test2: only the opponent occupies it
        for (int test = 1; test <= 2; ++test) {
            var scn = GetSpaceScenario(true, true, true);
            var camp = scn.GetLSCard("camp");
            if (test == 2)
                scn.MoveCardsToLSHand(scn.GetLSCard("capital"));
            var trooper = scn.GetLSFiller(1);
            var elsewhere = scn.GetLSFiller(2);
            var opponents = scn.GetDSFiller(1);
            var pilot = scn.GetLSCard("pilot");
            scn.MoveCardsToLocation(camp, trooper, pilot, opponents);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), elsewhere);

            // Rebel Trooper and Stormtrooper print ability 1 and forfeit 2
            assertEquals(test == 1 ? 1 + 2 : 1, scn.GetDefense(trooper));
            assertEquals(test == 1 ? 2 + 1 : 2, scn.GetForfeit(trooper));
            assertEquals(1, scn.GetDefense(elsewhere));
            assertEquals(2, scn.GetForfeit(elsewhere));
            assertEquals(1, scn.GetDefense(opponents));
            assertEquals(2, scn.GetForfeit(opponents));
            assertEquals(5, scn.GetForfeit(pilot));
            assertEquals(2, scn.GetDefense(pilot));
        }
    }

    @Test
    public void TakingThemWithUsMakesYourNonPilotWarriorsDeployForOneLessToRelatedSites() {
        for (boolean related : new boolean[]{false, true}) {
            var scn = GetSpaceScenario(true, true, true);
            var warrior = scn.GetLSCard("warrior");
            var pilot = scn.GetLSCard("pilot");
            scn.MoveCardsToLSHand(warrior, pilot);
            scn.SkipToLSTurn();
            scn.EnsureLSForcePile(10);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            var site = related ? scn.GetLSCard("camp") : scn.GetLSStartingLocation();
            scn.LSDeployCardAndPassResponses(warrior, site);
            assertEquals(force - (related ? 3 - 1 : 3), scn.GetLSForcePileCount());

            scn.DSPass();
            force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(pilot, site);
            assertEquals(force - 2, scn.GetLSForcePileCount());
        }
    }
}
