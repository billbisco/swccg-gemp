package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_110_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("droid", "2_12");
                    put("xwing", "1_146");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("ability", "5_110");
                    put("vader", "1_168");
                    put("warrior", "1_194");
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
    public void AbilityAbilityAbilityStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ability").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void AbilityAbilityAbilityDeploysOnOpponentsSideOfTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var ability = scn.GetDSCard("ability");

        scn.StartGame();
        scn.MoveCardsToDSHand(ability);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(ability);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, ability);
        assertEquals(scn.LS, ability.getZoneOwner());
        assertEquals(scn.DS, ability.getOwner());
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), ability, Title.Alter));
    }

    /** Dark Side has two cards with ability on table and Light Side is at its deploy phase. */
    private void SkipToLSDeployPhase(VirtualTableScenario scn) {
        var ability = scn.GetDSCard("ability");
        var vader = scn.GetDSCard("vader");
        var warrior = scn.GetDSCard("warrior");
        scn.MoveCardsToSideOfTable(scn.LS, ability);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, warrior);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void CheckLSLosesTwoForceAtEndOfDeployPhase(VirtualTableScenario scn) {
        var ability = scn.GetDSCard("ability");
        int lost = scn.GetLSLostPileCount();
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertEquals(Zone.SIDE_OF_TABLE, ability.getZone());
    }

    @Test
    public void AbilityAbilityAbilityMakesOpponentLoseTwoForceWhenTheyDeployNothing() {
        var scn = GetScenario();

        scn.StartGame();
        SkipToLSDeployPhase(scn);
        CheckLSLosesTwoForceAtEndOfDeployPhase(scn);
    }

    @Test
    public void AbilityAbilityAbilityMakesOpponentLoseTwoForceWhenTheyDeployOnlyCardWithoutAbility() {
        var scn = GetScenario();
        var droid = scn.GetLSCard("droid");

        scn.StartGame();
        scn.MoveCardsToLSHand(droid);
        SkipToLSDeployPhase(scn);
        scn.LSDeployCard(droid);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.DSPass();
        CheckLSLosesTwoForceAtEndOfDeployPhase(scn);
    }

    private void CheckLSLosesNothingAfterDeploying(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl location) {
        var ability = scn.GetDSCard("ability");
        scn.MoveCardsToLSHand(card);
        SkipToLSDeployPhase(scn);
        scn.LSDeployCard(card);
        scn.LSChooseCard(location);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(Phase.BATTLE, scn.GetCurrentPhase());
        assertEquals(0, scn.GetLSLostPileCount());
        assertEquals(Zone.SIDE_OF_TABLE, ability.getZone());
    }

    @Test
    public void AbilityAbilityAbilityMakesOpponentLoseNothingWhenTheyDeployCharacterWithAbility() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");

        scn.StartGame();
        CheckLSLosesNothingAfterDeploying(scn, han, scn.GetDSStartingLocation());
    }

    @Test
    public void AbilityAbilityAbilityMakesOpponentLoseNothingWhenTheyDeployStarshipWithPermanentPilot() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        CheckLSLosesNothingAfterDeploying(scn, xwing, system);
    }

    @Test
    public void AbilityAbilityAbilityMakesYouLoseNothingAtEndOfYourDeployPhase() {
        var scn = GetScenario();
        var ability = scn.GetDSCard("ability");
        var vader = scn.GetDSCard("vader");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.LS, ability);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, warrior);
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(0, scn.GetDSLostPileCount());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void AbilityAbilityAbilityIsLostWhenOpponentHasMoreCardsWithAbilityThanYou() {
        var scn = GetScenario();
        //test1: equal numbers are fine, and droids do not count
        //test2: one more Light Side card with ability
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var droid = scn.GetLSCard("droid");
        var ability = scn.GetDSCard("ability");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.LS, ability);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, luke, droid);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(Zone.SIDE_OF_TABLE, ability.getZone()); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.LOST_PILE, ability); //test2
    }

    @Test
    public void AbilityAbilityAbilityIsNotLostWhenYouHaveMoreCardsWithAbility() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var ability = scn.GetDSCard("ability");
        var vader = scn.GetDSCard("vader");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.LS, ability);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, warrior, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(Zone.SIDE_OF_TABLE, ability.getZone());
    }
}
