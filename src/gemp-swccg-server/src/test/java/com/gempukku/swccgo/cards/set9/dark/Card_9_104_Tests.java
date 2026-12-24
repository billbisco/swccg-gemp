package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_104_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("assault", "1_113");
                }},
                new HashMap<>() {{
                    put("jon", "9_104");
                    put("scout", "8_92");
                    put("spy", "6_103");
                    put("trooper", "1_194");
                    put("backdoor", "8_159");
                    put("ancient", "8_158");
                    put("dark", "8_161");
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
    public void ColonelDavodJonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("jon").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void ColonelDavodJonIsPowerPlusTwoAndImmuneToAttritionLessThanThreeAtExteriorPlanetSite() {
        var scn = GetScenario();
        var jon = scn.GetDSCard("jon");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jon);
        assertEquals(3 + 2, scn.GetPower(jon));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), jon), scn.epsilon);
    }

    @Test
    public void ColonelDavodJonHasNoBonusAtInteriorSite() {
        var scn = GetScenario();
        var jon = scn.GetDSCard("jon");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jon);
        assertEquals(3, scn.GetPower(jon));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), jon), scn.epsilon);
    }

    @Test
    public void ColonelDavodJonDrawsOneBattleDestinyIfNotAbleToOtherwiseAtExteriorPlanetSite() {
        var scn = GetScenario();
        var jon = scn.GetDSCard("jon");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, jon, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void ColonelDavodJonDoesNotAddASecondBattleDestinyWhenYouCanAlreadyDraw() {
        var scn = GetScenario();
        var jon = scn.GetDSCard("jon");
        var scout = scn.GetDSCard("scout");
        var spy = scn.GetDSCard("spy");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, jon, scout, spy, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void ColonelDavodJonDrawsNoBattleDestinyAtInteriorSite() {
        var scn = GetScenario();
        var jon = scn.GetDSCard("jon");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, jon, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    /** Light Side answers a Force drain at Dark Forest with Surprise Assault. */
    private void PlaySurpriseAssaultAtDarkForest(VirtualTableScenario scn, PhysicalCardImpl jonsSite, PhysicalCardImpl drainer) {
        var jon = scn.GetDSCard("jon");
        var dark = scn.GetDSCard("dark");
        var backdoor = scn.GetDSCard("backdoor");
        var ancient = scn.GetDSCard("ancient");
        var assault = scn.GetLSCard("assault");
        scn.MoveLocationToTable(backdoor);
        scn.MoveLocationToTable(ancient);
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(jonsSite, jon);
        scn.MoveCardsToLocation(dark, drainer);
        scn.MoveCardsToLSHand(assault);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DSForceDrainAt(dark);
        scn.LSPlayCard(assault);
        scn.PassAllResponses();
    }

    @Test
    public void ColonelDavodJonCancelsSurpriseAssaultAtRelatedSiteWhereYouHaveAScout() {
        var scn = GetScenario();
        //test1: the Force drain goes on
        var scout = scn.GetDSCard("scout");
        var backdoor = scn.GetDSCard("backdoor");
        var assault = scn.GetLSCard("assault");

        scn.StartGame();
        PlaySurpriseAssaultAtDarkForest(scn, backdoor, scout);
        scn.LSExpectDecision("Choose Force to lose"); //test1
        assertInZone(Zone.LOST_PILE, assault);
    }

    @Test
    public void ColonelDavodJonCancelsSurpriseAssaultAtRelatedSiteWhereYouHaveASpy() {
        var scn = GetScenario();
        var spy = scn.GetDSCard("spy");
        var backdoor = scn.GetDSCard("backdoor");

        scn.StartGame();
        PlaySurpriseAssaultAtDarkForest(scn, backdoor, spy);
        scn.LSExpectDecision("Choose Force to lose");
    }

    @Test
    public void ColonelDavodJonDoesNotCancelSurpriseAssaultWithoutASpyOrScoutThere() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var backdoor = scn.GetDSCard("backdoor");

        scn.StartGame();
        PlaySurpriseAssaultAtDarkForest(scn, backdoor, trooper);
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void ColonelDavodJonDoesNotCancelSurpriseAssaultWithoutAScompLink() {
        var scn = GetScenario();
        var scout = scn.GetDSCard("scout");
        var ancient = scn.GetDSCard("ancient");

        scn.StartGame();
        PlaySurpriseAssaultAtDarkForest(scn, ancient, scout);
        assertFalse(scn.IsActiveForceDrain());
    }
}
