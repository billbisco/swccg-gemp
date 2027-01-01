package com.gempukku.swccgo.cards.set12.dark;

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

/** My Lord, Is That Legal? / I Will Make It Legal */
public class Card_12_179_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "12_179"); // My Lord, Is That Legal?
                put("senate", "12_167"); // Coruscant: Galactic Senate
                put("coruscant", "12_165"); // Coruscant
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
                    put("senator", "12_11"); // Liana Merian
                    put("political", "12_43"); // I Will Not Defer
                    put("goo", "7_62"); // Goo Nee Tay
                    put("target", "8_8"); // Daughter Of Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("tagge", "1_178"); // General Tagge
                    put("thrawn", "10_40"); // Grand Admiral Thrawn
                    put("praji", "1_167"); // Commander Praji
                    put("counter", "1_238"); // Counter Assault
                    put("rifle", "1_312"); // Blaster Rifle
                    put("agenda1", "12_110"); // Lott Dod
                    put("agenda2", "12_116"); // Passel Argente
                    put("agenda3", "12_98"); // Baskol Yeesrim
                    put("plain1", "12_113"); // Orn Free Taa
                    put("plain2", "12_123"); // Toonbuck Toora
                    put("plain3", "12_126"); // Yeb Yeb Adem'thorn
                    put("bonus", "12_97"); // Aks Moe
                    put("drawn", "12_122"); // Tikkes
                    put("political", "12_127"); // Accepting Trade Federation Control
                    put("other", "8_117"); // Aratech Corporation
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MyLordIsThatLegalStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("My Lord, Is That Legal?", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
        if (!scn.GetCurrentPlayer().equals(scn.DS))
            scn.SkipToDSTurn();
        for (String name : names)
            scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard(name));
        scn.DSActivateMaxForceAndPass();
        // flipping, and canceling the game text of a senator who is not a Republic character
        while (scn.DSDecisionAvailable("Required responses"))
            scn.DSDecided(0);
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetSenateScenario("agenda1", "agenda2", "plain1");
        assertTrue(scn.GetDSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void MyLordIsThatLegalDeploysGalacticSenateAndAnotherEpisodeILocation() {
        var scn = GetScenario();
        scn.StartGame();

        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("objective"));
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("senate"), scn.GetDSCard("coruscant"));
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    private int GetPolitics(VirtualTableScenario scn, PhysicalCardImpl card) {
        return (int) scn.game().getModifiersQuerying().getPolitics(scn.gameState(), card);
    }

    @Test
    public void MyLordIsThatLegalAddsPoliticsToRebelAndImperialLeadersOfAbilityLessThanFour() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetSenateScenario();
            scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetLSCard("leia"), scn.GetLSCard("princess"), scn.GetLSCard("luke"),
                    scn.GetDSCard("tagge"), scn.GetDSCard("thrawn"), scn.GetDSCard("praji"));

            assertEquals(flipped, scn.GetDSCard("objective").isFlipped());
            assertEquals(2, GetPolitics(scn, scn.GetLSCard("leia"))); // Rebel leader, ability 3
            assertEquals(2, GetPolitics(scn, scn.GetDSCard("tagge"))); // Imperial leader, ability 3
            assertEquals(0, GetPolitics(scn, scn.GetLSCard("princess"))); // Rebel leader, ability 4
            assertEquals(0, GetPolitics(scn, scn.GetDSCard("thrawn"))); // Imperial leader, ability 4
            assertEquals(0, GetPolitics(scn, scn.GetDSCard("praji"))); // Imperial, no leader
        }
    }

    @Test
    public void MyLordIsThatLegalCancelsCounterAssault() {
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
    public void MyLordIsThatLegalCancelsSurpriseAssault() {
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
    public void MyLordIsThatLegalLetsCardsOnOwnPoliticalEffectsDeployToTable() {
        var scn = GetSenateScenario();
        var senator = scn.GetDSCard("plain1");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("political"), scn.GetDSCard("other"));
        scn.StackCardsOn(scn.GetDSCard("political"), senator);
        scn.StackCardsOn(scn.GetDSCard("other"), scn.GetDSCard("plain2"));
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);

        assertTrue(scn.DSDeployAvailable(senator));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("plain2"))); // stacked, but not on a Political Effect
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(senator);
        scn.DSChooseCard(scn.GetDSCard("senate"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("senate"), senator);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void MyLordIsThatLegalDoesNotLetOpponentDeployCardsOnTheirPoliticalEffects() {
        var scn = GetSenateScenario();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("political"));
        scn.StackCardsOn(scn.GetLSCard("political"), scn.GetLSCard("senator"));
        scn.EnsureLSForcePile(10);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("senator")));
    }

    /** Luke fires a blaster rifle at a stormtrooper (defense value 1), drawing destiny 6. The rifle adds 1. */
    private void assertWeaponDestinyAtSite(boolean senate) {
        var scn = GetScenario();
        var target = scn.GetDSFiller(1);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        var site = senate ? scn.GetDSCard("senate") : scn.GetLSCard("bay");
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
    public void MyLordIsThatLegalSubtractsSixFromWeaponDestinyAtGalacticSenate() {
        assertWeaponDestinyAtSite(true);
    }

    @Test
    public void MyLordIsThatLegalDoesNotSubtractFromWeaponDestinyAtOtherSites() {
        assertWeaponDestinyAtSite(false);
    }

    @Test
    public void MyLordIsThatLegalMakesCreaturesLostOnlyAtGalacticSenate() {
        var scn = GetScenario();
        var worrt = scn.GetLSCard("worrt");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), worrt);
        scn.SkipToPhase(Phase.CONTROL);
        assertAtLocation(scn.GetLSCard("bay"), worrt);

        scn.MoveCardsToLocation(scn.GetDSCard("senate"), worrt);
        scn.PassControlActions();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, worrt);
    }

    @Test
    public void MyLordIsThatLegalCancelsGameTextOfNonRepublicCharactersAtGalacticSenate() {
        var scn = GetSenateScenario("plain1");
        var senate = scn.GetDSCard("senate");
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(senate, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.DEPLOY);

        assertTrue(scn.GetLSCard("luke").isGameTextCanceled());
        assertTrue(scn.GetDSCard("vader").isGameTextCanceled());
        assertFalse(scn.GetDSCard("plain1").isGameTextCanceled());
        assertFalse(scn.GetLSCard("leia").isGameTextCanceled());
    }

    @Test
    public void MyLordIsThatLegalFlipsWithTwoSenatorsOnlyIfOneHasTheAgenda() {
        assertFalse(GetSenateScenario("agenda1").GetDSCard("objective").isFlipped());
        assertFalse(GetSenateScenario("plain1", "plain2").GetDSCard("objective").isFlipped());
        assertTrue(GetSenateScenario("agenda1", "plain1").GetDSCard("objective").isFlipped());
        assertTrue(GetSenateScenario("plain1", "plain2", "plain3").GetDSCard("objective").isFlipped());
    }

    @Test
    public void MyLordIsThatLegalDoesNotCountOpponentsSenatorsOrSenatorsElsewhereToFlip() {
        var scn = GetSenateScenario("plain1", "plain2");
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetLSCard("senator"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("plain3"), scn.GetDSCard("agenda1"));
        scn.SkipToPhase(Phase.DEPLOY);

        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    private VirtualTableScenario GetHandScenario(int handSize) {
        var scn = GetSenateScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("agenda1"), scn.GetDSCard("agenda2"), scn.GetDSCard("plain1"));
        for (int i = 1; i <= handSize; ++i)
            scn.MoveCardsToLSHand(scn.GetLSFiller(i));
        scn.EnsureDSForcePile(8);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        return scn;
    }

    private void assertPlacesRandomCards(int chosen) {
        var scn = GetHandScenario(4);
        var objective = scn.GetDSCard("objective");
        int hand = scn.GetLSHandCount();
        int used = scn.GetLSUsedPileCount();
        int force = scn.GetDSForcePileCount();

        assertTrue(scn.DSCardActionAvailable(objective, "opponent's hand"));
        scn.DSUseCardAction(objective, "opponent's hand");
        assertEquals(1, scn.DSGetChoiceMin());
        assertEquals(2, scn.DSGetChoiceMax());
        scn.DSDecided(chosen);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertEquals(hand - chosen, scn.GetLSHandCount());
        assertEquals(used + chosen, scn.GetLSUsedPileCount());

        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, "opponent's hand"));
    }

    @Test
    public void IWillMakeItLegalPlacesOneRandomCardFromOpponentsHandIfOneIsChosen() {
        assertPlacesRandomCards(1);
    }

    @Test
    public void IWillMakeItLegalPlacesTwoRandomCardsFromOpponentsHandIfTwoAreChosen() {
        assertPlacesRandomCards(2);
    }

    @Test
    public void IWillMakeItLegalPlacesTheOnlyCardInOpponentsHand() {
        var scn = GetHandScenario(1);
        int used = scn.GetLSUsedPileCount();
        scn.DSUseCardAction(scn.GetDSCard("objective"), "opponent's hand");
        scn.PassAllResponses();

        assertEquals(0, scn.GetLSHandCount());
        assertEquals(used + 1, scn.GetLSUsedPileCount());
    }

    @Test
    public void IWillMakeItLegalPlacesCardsFromHandOnlyInYourControlPhaseAndForThreeForce() {
        var scn = GetHandScenario(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("objective"), "opponent's hand"));

        var poor = GetFlippedScenario();
        poor.MoveCardsToLSHand(poor.GetLSFiller(1));
        poor.DrainDSForcePileTo(2);
        poor.DSPass();
        poor.LSPass();
        assertFalse(poor.DSCardActionAvailable(poor.GetDSCard("objective"), "opponent's hand"));
    }

    @Test
    public void IWillMakeItLegalTakesPoliticalEffectIntoHandOncePerTurn() {
        var scn = GetFlippedScenario();
        var objective = scn.GetDSCard("objective");
        var political = scn.GetDSCard("political");
        scn.SkipToPhase(Phase.DEPLOY);

        assertTrue(scn.DSCardActionAvailable(objective, "Take Political Effect into hand"));
        scn.DSUseCardAction(objective, "Take Political Effect into hand");
        assertTrue(scn.DSHasCardChoiceAvailable(political));
        assertEquals(1, scn.DSGetSelectableCount()); // not the other Effect
        scn.DSChooseCard(political);
        scn.PassAllResponses();
        assertInHand(political);

        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, "Take Political Effect into hand"));

        // not "your turn": again during the opponent's turn
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(objective, "Take Political Effect into hand"));
    }

    /** The total battle destiny that you get for drawing the given card with the Objective flipped. */
    private int GetBattleDestiny(boolean flipped, String name) {
        var scn = GetScenario();
        var site = scn.GetLSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        if (flipped)
            scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("agenda1"), scn.GetDSCard("agenda3"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetDSCard("tagge"), scn.GetDSCard("praji"));
        scn.EnsureDSForcePile(3);
        scn.SkipToDSTurn(Phase.BATTLE);
        assertEquals(flipped, scn.GetDSCard("objective").isFlipped());
        scn.DSInitiateBattle(site);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(name));
        scn.PrepareLSDestiny(1);
        scn.SkipToDamageSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void IWillMakeItLegalAddsToDestinyOfSenatorsDrawnForBattleDestiny() {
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
        var target = scn.GetLSCard("target");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("agenda1"), scn.GetDSCard("agenda3"));
        scn.MoveCardsToLocation(site, target, scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetDSFiller(1), scn.GetDSCard("rifle"));
        scn.EnsureDSForcePile(6);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(name));
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(target);
        scn.PassForceUseResponses();
        scn.PassWeaponFireWithDestinyDraw();
        return target.isHit();
    }

    @Test
    public void IWillMakeItLegalAddsToDestinyOfSenatorsDrawnForWeaponDestiny() {
        // both print destiny 2 and the rifle adds 1, against a defense value of 5
        assertFalse(isHitWithWeaponDestiny("drawn"));
        assertTrue(isHitWithWeaponDestiny("bonus"));
    }

    private VirtualTableScenario GetEndOfTurnScenario(int force) {
        var scn = GetFlippedScenario();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("political"), scn.GetDSCard("other"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("political"));
        scn.StackCardsOn(scn.GetDSCard("political"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.StackCardsOn(scn.GetDSCard("other"), scn.GetDSFiller(3));
        scn.StackCardsOn(scn.GetLSCard("political"), scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.DRAW);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.PassDrawActions();
        return scn;
    }

    @Test
    public void IWillMakeItLegalPlacesAllCardsOnOwnPoliticalEffectsInUsedPileAtEndOfTurn() {
        var scn = GetEndOfTurnScenario(2);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("objective"), "Place cards on your Political Effects"));
        scn.DSUseCardAction(scn.GetDSCard("objective"), "Place cards on your Political Effects");
        scn.PassAllResponses();
        // the order in which they are placed
        scn.DSChooseCard(scn.GetDSFiller(1));
        scn.PassAllResponses();

        assertFalse(scn.IsStackedOn(scn.GetDSCard("political"), scn.GetDSFiller(1)));
        assertFalse(scn.IsStackedOn(scn.GetDSCard("political"), scn.GetDSFiller(2)));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("other"), scn.GetDSFiller(3)));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("political"), scn.GetLSFiller(1)));
    }

    @Test
    public void IWillMakeItLegalMayDeclineToPlaceCardsOnPoliticalEffectsAtEndOfTurn() {
        var scn = GetEndOfTurnScenario(2);
        scn.DSDecline();
        scn.PassAllResponses();

        assertTrue(scn.IsStackedOn(scn.GetDSCard("political"), scn.GetDSFiller(1)));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("political"), scn.GetDSFiller(2)));
    }

    @Test
    public void IWillMakeItLegalNeedsTwoForceToPlaceCardsOnPoliticalEffects() {
        var scn = GetEndOfTurnScenario(1);
        // not offered: it is the opponent's turn already
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertTrue(scn.IsStackedOn(scn.GetDSCard("political"), scn.GetDSFiller(1)));
    }

    @Test
    public void IWillMakeItLegalFlipsBackWithFewerThanTwoSenators() {
        var scn = GetSenateScenario("agenda1", "plain1");
        var objective = scn.GetDSCard("objective");
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());

        // two senators are enough to stay, even without the agenda
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("plain2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("agenda1"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(objective.isFlipped());

        scn.MoveCardsToDSHand(scn.GetDSCard("plain1"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void MyLordIsThatLegalMakesOwnRepublicCharactersImmuneToGooNeeTay() {
        var scn = GetSenateScenario();
        var baskol = scn.GetDSCard("agenda3");
        var tagge = scn.GetDSCard("tagge");
        scn.MoveCardsToDSSideOfTable(scn.GetLSCard("goo"));
        scn.MoveCardsToDSHand(baskol, tagge);
        scn.EnsureDSForcePile(15);
        scn.SkipToPhase(Phase.DEPLOY);

        // both have ability 3 and deploy 3
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(baskol);
        scn.DSChooseCard(scn.GetDSCard("senate"));
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());

        scn.LSPass();
        scn.DSDeployCard(tagge);
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - 3 - 5, scn.GetDSForcePileCount());
    }
}
