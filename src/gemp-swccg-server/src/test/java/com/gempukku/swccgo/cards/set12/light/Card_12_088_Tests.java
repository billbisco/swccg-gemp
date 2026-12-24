package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Plead My Case To The Senate / Sanity And Compassion */
public class Card_12_088_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "12_88"); // Plead My Case To The Senate
                put("senate", "12_75"); // Coruscant: Galactic Senate
                put("coruscant", "12_73"); // Coruscant
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("princess", "5_7"); // Princess Leia
                    put("worrt", "6_48"); // Worrt
                    put("surprise", "1_113"); // Surprise Assault
                    put("rifle", "1_153"); // Blaster Rifle
                    put("bay", "1_131"); // Tatooine: Jawa Camp
                    put("agenda1", "12_32"); // Tendau Bendon
                    put("agenda2", "12_8"); // Horox Ryyder
                    put("agenda3", "12_28"); // Senator Palpatine
                    put("plain1", "12_34"); // Yarua
                    put("plain2", "8_22"); // Mon Mothma
                    put("plain3", "7_35"); // Princess Organa
                    put("bonus", "12_15"); // Mas Amedda
                    put("drawn", "12_11"); // Liana Merian
                    put("political", "12_43"); // I Will Not Defer
                    put("other", "12_42"); // Credits Will Do Fine
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("tagge", "1_178"); // General Tagge
                    put("thrawn", "10_40"); // Grand Admiral Thrawn
                    put("praji", "1_167"); // Commander Praji
                    put("counter", "1_238"); // Counter Assault
                    put("rifle", "1_312"); // Blaster Rifle
                    put("senator", "12_110"); // Lott Dod
                    put("political", "12_127"); // Accepting Trade Federation Control
                    put("target", "110_10"); // Mara Jade, The Emperor's Hand
                }},
                20, 20,
                OBJECTIVE, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PleadMyCaseToTheSenateStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("Plead My Case To The Senate", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Starts the game with the given characters of yours at Galactic Senate, on your first turn in the control phase. */
    private VirtualTableScenario GetSenateScenario(String... names) {
        var scn = GetScenario();
        scn.StartGame();
        if (!scn.GetCurrentPlayer().equals(scn.LS))
            scn.SkipToLSTurn();
        for (String name : names)
            scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard(name));
        scn.LSActivateMaxForceAndPass();
        // flipping, and canceling the game text of a senator who is not a Republic character
        while (scn.LSDecisionAvailable("Required responses"))
            scn.LSDecided(0);
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetSenateScenario("agenda1", "agenda2", "plain1");
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void PleadMyCaseToTheSenateDeploysGalacticSenateAndAnotherEpisodeILocation() {
        var scn = GetScenario();
        scn.StartGame();

        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("objective"));
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("senate"), scn.GetLSCard("coruscant"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    private int GetPolitics(VirtualTableScenario scn, PhysicalCardImpl card) {
        return (int) scn.game().getModifiersQuerying().getPolitics(scn.gameState(), card);
    }

    @Test
    public void PleadMyCaseToTheSenateAddsPoliticsToRebelAndImperialLeadersOfAbilityLessThanFour() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetSenateScenario();
            scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("leia"), scn.GetLSCard("princess"), scn.GetLSCard("luke"),
                    scn.GetDSCard("tagge"), scn.GetDSCard("thrawn"), scn.GetDSCard("praji"));

            assertEquals(flipped, scn.GetLSCard("objective").isFlipped());
            assertEquals(2, GetPolitics(scn, scn.GetLSCard("leia"))); // Rebel leader, ability 3
            assertEquals(2, GetPolitics(scn, scn.GetDSCard("tagge"))); // Imperial leader, ability 3
            assertEquals(0, GetPolitics(scn, scn.GetLSCard("princess"))); // Rebel leader, ability 4
            assertEquals(0, GetPolitics(scn, scn.GetDSCard("thrawn"))); // Imperial leader, ability 4
            assertEquals(0, GetPolitics(scn, scn.GetDSCard("praji"))); // Imperial, no leader
        }
    }

    @Test
    public void PleadMyCaseToTheSenateCancelsCounterAssault() {
        var scn = GetScenario();
        var counter = scn.GetDSCard("counter");
        var site = scn.GetLSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(counter);
        scn.EnsureDSForcePile(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.DSPlayCard(counter);
        scn.PassAllResponses();

        // the drain was not canceled, because the Interrupt was
        assertInZone(Zone.TOP_OF_LOST_PILE, counter);
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void PleadMyCaseToTheSenateCancelsSurpriseAssault() {
        var scn = GetScenario();
        var surprise = scn.GetLSCard("surprise");
        var site = scn.GetLSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(surprise);
        scn.EnsureLSForcePile(3);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.LSPlayCard(surprise);
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, surprise);
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void PleadMyCaseToTheSenateLetsCardsOnOwnPoliticalEffectsDeployToTable() {
        var scn = GetSenateScenario();
        var senator = scn.GetLSCard("plain1");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("political"), scn.GetLSCard("other"));
        scn.StackCardsOn(scn.GetLSCard("political"), senator);
        scn.StackCardsOn(scn.GetLSCard("other"), scn.GetLSCard("plain2"));
        scn.EnsureLSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);

        assertTrue(scn.LSDeployAvailable(senator));
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("plain2"))); // stacked, but not on a Political Effect
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(senator);
        scn.LSChooseCard(scn.GetLSCard("senate"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("senate"), senator);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void PleadMyCaseToTheSenateDoesNotLetOpponentDeployCardsOnTheirPoliticalEffects() {
        var scn = GetSenateScenario();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("political"));
        scn.StackCardsOn(scn.GetDSCard("political"), scn.GetDSCard("senator"));
        scn.EnsureDSForcePile(10);
        scn.SkipToDSTurn(Phase.DEPLOY);

        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("senator")));
    }

    /** Luke fires a blaster rifle at a stormtrooper (defense value 1), drawing destiny 6. The rifle adds 1. */
    private void assertWeaponDestinyAtSite(boolean senate) {
        var scn = GetScenario();
        var target = scn.GetDSFiller(1);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        var site = senate ? scn.GetLSCard("senate") : scn.GetLSCard("bay");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), target);
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(target);
        scn.PassForceUseResponses();
        scn.PassWeaponFireWithDestinyDraw();

        // 6 - 6 + 1 is not greater than 1
        assertEquals(!senate, target.isHit());
    }

    @Test
    public void PleadMyCaseToTheSenateSubtractsSixFromWeaponDestinyAtGalacticSenate() {
        assertWeaponDestinyAtSite(true);
    }

    @Test
    public void PleadMyCaseToTheSenateDoesNotSubtractFromWeaponDestinyAtOtherSites() {
        assertWeaponDestinyAtSite(false);
    }

    @Test
    public void PleadMyCaseToTheSenateMakesCreaturesLostOnlyAtGalacticSenate() {
        var scn = GetScenario();
        var worrt = scn.GetLSCard("worrt");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), worrt);
        scn.SkipToPhase(Phase.CONTROL);
        assertAtLocation(scn.GetLSCard("bay"), worrt);

        scn.MoveCardsToLocation(scn.GetLSCard("senate"), worrt);
        scn.PassControlActions();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, worrt);
    }

    @Test
    public void PleadMyCaseToTheSenateCancelsGameTextOfNonRepublicCharactersAtGalacticSenate() {
        var scn = GetSenateScenario("plain1");
        var senate = scn.GetLSCard("senate");
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(senate, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.DEPLOY);

        assertTrue(scn.GetLSCard("luke").isGameTextCanceled());
        assertTrue(scn.GetDSCard("vader").isGameTextCanceled());
        assertFalse(scn.GetLSCard("plain1").isGameTextCanceled());
        assertFalse(scn.GetLSCard("leia").isGameTextCanceled());
    }

    @Test
    public void PleadMyCaseToTheSenateFlipsWithTwoSenatorsOnlyIfOneHasTheAgenda() {
        assertFalse(GetSenateScenario("agenda1").GetLSCard("objective").isFlipped());
        assertFalse(GetSenateScenario("plain1", "plain2").GetLSCard("objective").isFlipped());
        assertTrue(GetSenateScenario("agenda1", "plain1").GetLSCard("objective").isFlipped());
        assertTrue(GetSenateScenario("plain1", "plain2", "plain3").GetLSCard("objective").isFlipped());
    }

    @Test
    public void PleadMyCaseToTheSenateDoesNotCountOpponentsSenatorsOrSenatorsElsewhereToFlip() {
        var scn = GetSenateScenario("plain1", "plain2");
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetDSCard("senator"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("plain3"), scn.GetLSCard("agenda1"));
        scn.SkipToPhase(Phase.DEPLOY);

        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    private VirtualTableScenario GetHandScenario(int handSize) {
        var scn = GetSenateScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("agenda1"), scn.GetLSCard("agenda2"), scn.GetLSCard("plain1"));
        for (int i = 1; i <= handSize; ++i)
            scn.MoveCardsToDSHand(scn.GetDSFiller(i));
        scn.EnsureLSForcePile(8);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    private void assertPlacesRandomCards(int chosen) {
        var scn = GetHandScenario(4);
        var objective = scn.GetLSCard("objective");
        int hand = scn.GetDSHandCount();
        int used = scn.GetDSUsedPileCount();
        int force = scn.GetLSForcePileCount();

        assertTrue(scn.LSCardActionAvailable(objective, "opponent's hand"));
        scn.LSUseCardAction(objective, "opponent's hand");
        assertEquals(1, scn.LSGetChoiceMin());
        assertEquals(2, scn.LSGetChoiceMax());
        scn.LSDecided(chosen);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertEquals(hand - chosen, scn.GetDSHandCount());
        assertEquals(used + chosen, scn.GetDSUsedPileCount());

        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, "opponent's hand"));
    }

    @Test
    public void SanityAndCompassionPlacesOneRandomCardFromOpponentsHandIfOneIsChosen() {
        assertPlacesRandomCards(1);
    }

    @Test
    public void SanityAndCompassionPlacesTwoRandomCardsFromOpponentsHandIfTwoAreChosen() {
        assertPlacesRandomCards(2);
    }

    @Test
    public void SanityAndCompassionPlacesTheOnlyCardInOpponentsHand() {
        var scn = GetHandScenario(1);
        int used = scn.GetDSUsedPileCount();
        scn.LSUseCardAction(scn.GetLSCard("objective"), "opponent's hand");
        scn.PassAllResponses();

        assertEquals(0, scn.GetDSHandCount());
        assertEquals(used + 1, scn.GetDSUsedPileCount());
    }

    @Test
    public void SanityAndCompassionPlacesCardsFromHandOnlyInYourControlPhaseAndForThreeForce() {
        var scn = GetHandScenario(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("objective"), "opponent's hand"));

        var poor = GetFlippedScenario();
        poor.MoveCardsToDSHand(poor.GetDSFiller(1));
        poor.DrainLSForcePileTo(2);
        poor.LSPass();
        poor.DSPass();
        assertFalse(poor.LSCardActionAvailable(poor.GetLSCard("objective"), "opponent's hand"));
    }

    @Test
    public void SanityAndCompassionTakesPoliticalEffectIntoHandOncePerTurn() {
        var scn = GetFlippedScenario();
        var objective = scn.GetLSCard("objective");
        var political = scn.GetLSCard("political");
        scn.SkipToPhase(Phase.DEPLOY);

        assertTrue(scn.LSCardActionAvailable(objective, "Take Political Effect into hand"));
        scn.LSUseCardAction(objective, "Take Political Effect into hand");
        assertTrue(scn.LSHasCardChoiceAvailable(political));
        assertEquals(1, scn.LSGetSelectableCount()); // not the other Effect
        scn.LSChooseCard(political);
        scn.PassAllResponses();
        assertInHand(political);

        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, "Take Political Effect into hand"));

        // not "your turn": again during the opponent's turn
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(objective, "Take Political Effect into hand"));
    }

    /** The total battle destiny that you get for drawing the given card with the Objective flipped. */
    private int GetBattleDestiny(boolean flipped, String name) {
        var scn = GetScenario();
        var site = scn.GetLSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        if (flipped)
            scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("agenda1"), scn.GetLSCard("agenda3"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetDSCard("tagge"), scn.GetDSCard("praji"));
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertEquals(flipped, scn.GetLSCard("objective").isFlipped());
        scn.LSInitiateBattle(site);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(name));
        scn.PrepareDSDestiny(1);
        scn.SkipToDamageSegment(true);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void SanityAndCompassionAddsToDestinyOfSenatorsDrawnForBattleDestiny() {
        //test1: senator without the agenda named on this side
        //test2: senator with it
        //test3: other card
        //test4: front side up
        assertEquals(2 + 2, GetBattleDestiny(true, "drawn")); //test1
        assertEquals(2 + 3, GetBattleDestiny(true, "bonus")); //test2
        assertEquals(1, GetBattleDestiny(true, "filler-01")); //test3
        assertEquals(2, GetBattleDestiny(false, "bonus")); //test4
    }

    /** Fires your blaster rifle at a character of ability 5 with the given card as weapon destiny. */
    private boolean isHitWithWeaponDestiny(String name) {
        var scn = GetScenario();
        var site = scn.GetLSCard("bay");
        var target = scn.GetDSCard("target");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("agenda1"), scn.GetLSCard("agenda3"));
        scn.MoveCardsToLocation(site, target, scn.GetLSFiller(1));
        scn.AttachCardsTo(scn.GetLSFiller(1), scn.GetLSCard("rifle"));
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(name));
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(target);
        scn.PassForceUseResponses();
        scn.PassWeaponFireWithDestinyDraw();
        return target.isHit();
    }

    @Test
    public void SanityAndCompassionAddsToDestinyOfSenatorsDrawnForWeaponDestiny() {
        // both print destiny 2 and the rifle adds 1, against a defense value of 5
        assertFalse(isHitWithWeaponDestiny("drawn"));
        assertTrue(isHitWithWeaponDestiny("bonus"));
    }

    private VirtualTableScenario GetEndOfTurnScenario(int force) {
        var scn = GetFlippedScenario();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("political"), scn.GetLSCard("other"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("political"));
        scn.StackCardsOn(scn.GetLSCard("political"), scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.StackCardsOn(scn.GetLSCard("other"), scn.GetLSFiller(3));
        scn.StackCardsOn(scn.GetDSCard("political"), scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.DRAW);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.PassDrawActions();
        return scn;
    }

    @Test
    public void SanityAndCompassionPlacesAllCardsOnOwnPoliticalEffectsInUsedPileAtEndOfTurn() {
        var scn = GetEndOfTurnScenario(2);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("objective"), "Place cards on your Political Effects"));
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Place cards on your Political Effects");
        scn.PassAllResponses();
        // the order in which they are placed
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.PassAllResponses();

        assertFalse(scn.IsStackedOn(scn.GetLSCard("political"), scn.GetLSFiller(1)));
        assertFalse(scn.IsStackedOn(scn.GetLSCard("political"), scn.GetLSFiller(2)));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("other"), scn.GetLSFiller(3)));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("political"), scn.GetDSFiller(1)));
    }

    @Test
    public void SanityAndCompassionMayDeclineToPlaceCardsOnPoliticalEffectsAtEndOfTurn() {
        var scn = GetEndOfTurnScenario(2);
        scn.LSDecline();
        scn.PassAllResponses();

        assertTrue(scn.IsStackedOn(scn.GetLSCard("political"), scn.GetLSFiller(1)));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("political"), scn.GetLSFiller(2)));
    }

    @Test
    public void SanityAndCompassionNeedsTwoForceToPlaceCardsOnPoliticalEffects() {
        var scn = GetEndOfTurnScenario(1);
        // not offered: it is the opponent's turn already
        assertEquals(scn.DS, scn.GetCurrentPlayer());
        assertTrue(scn.IsStackedOn(scn.GetLSCard("political"), scn.GetLSFiller(1)));
    }

    @Test
    public void SanityAndCompassionFlipsBackWithFewerThanTwoSenators() {
        var scn = GetSenateScenario("agenda1", "plain1");
        var objective = scn.GetLSCard("objective");
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());

        // two senators are enough to stay, even without the agenda
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("plain2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("agenda1"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(objective.isFlipped());

        scn.MoveCardsToLSHand(scn.GetLSCard("plain1"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(objective.isFlipped());
    }
}
