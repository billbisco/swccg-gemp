package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("anakin", "216_021");
                    put("door", "2_45");
                    put("luke", "1_19");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("xizor", "10_045");
                    put("bounty", "206_012");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                10,
                10,
                StartingSetup.LSStartingLocation("200_057"),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CoruscantNightClubStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("starting-location").getBlueprint();
        
        assertEquals("Coruscant: Night Club", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("starting-location"), Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("starting-location"), Icon.LIGHT_FORCE));
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CoruscantNightClubCountsAbilityOfCharacterThatMayNotBeExcludedFromBattle() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var trooper = scn.GetLSFiller(1);
        var xizor = scn.GetDSCard("xizor");
        var bounty = scn.GetDSCard("bounty");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, anakin, trooper, xizor);
        scn.AttachCardsTo(anakin, bounty); //may not battle this turn

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(scn.IsParticipatingInBattle(anakin));
        scn.SkipToPowerSegment();
        scn.DSChooseNo(); //Xizor's battle destiny

        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        //Xizor requires ability of 6 or more, which only Anakin provides
        assertTrue(scn.LSDecisionAvailable("battle destiny?"));
    }

    @Test
    public void CoruscantNightClubDoesNotCountAbilityOfCharacterThatMayNotBattleAtOtherSite() {
        var scn = GetScenario();

        var anakin = scn.GetLSCard("anakin");
        var trooper = scn.GetLSFiller(1);
        var xizor = scn.GetDSCard("xizor");
        var bounty = scn.GetDSCard("bounty");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, anakin, trooper, xizor);
        scn.AttachCardsTo(anakin, bounty); //may not battle this turn

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(trooper));
        assertFalse(scn.IsParticipatingInBattle(anakin));
        scn.SkipToPowerSegment();
        scn.DSChooseNo(); //Xizor's battle destiny

        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        assertFalse(scn.LSDecisionAvailable("battle destiny?"));
    }

    @Test
    public void CoruscantNightClubMakesCharactersOfBothPlayersHereDefenseValueMinusOne() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader);
        int lukeDefense = scn.GetDefense(luke);
        int vaderDefense = scn.GetDefense(vader);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, vader);
        assertEquals(lukeDefense - 1, scn.GetDefense(luke));
        assertEquals(vaderDefense - 1, scn.GetDefense(vader));
    }

    @Test
    public void CoruscantNightClubKeepsCharactersFromBeingExcludedFromBattle() {
        //test1: elsewhere, Blast The Door, Kid! excludes Vader
        //test2: at Coruscant: Night Club it has nobody to exclude
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        BattleWithBlastTheDoorKidInHand(scn, scn.GetLSCard("cantina"));
        scn.LSPlayCard(scn.GetLSCard("door"));
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("vader"))); //test1

        scn = GetScenario();
        scn.StartGame();
        BattleWithBlastTheDoorKidInHand(scn, scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions()); //test2
        assertInHand(scn.GetLSCard("door")); //test2
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("vader"))); //test2
    }

    private void BattleWithBlastTheDoorKidInHand(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToLSHand(scn.GetLSCard("door"));
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
    }
}
