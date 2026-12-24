package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

public class Card_209_029_Tests {
    private static final StartingSetup LSStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("idea", "209_29");
                put("scarif", "209_23");
                put("vault", "209_25");
                put("stardust", "209_18");
                put("warroom", "208_24");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("baze", "207_1");
                    put("chirrut", "207_2");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("pilot", "1_27");
                    put("jedi", "9_24");
                    put("taking", "9_5");
                    put("rogue", "206_7");
                    put("corvette", "1_140");
                    put("beach", "209_24");
                    put("pad", "209_26");
                    put("undercover", "2_40");
                    put("leia", "1_17");
                    put("artoo", "2_14");
                }},
                new HashMap<>()
                {{
                    put("orders", "106_17");
                    put("stormtrooper", "1_194");
                    put("rifle", "1_312");
                    put("dreadnaught", "106_13");
                    put("vader", "1_168");
                }},
                10,
                10,
                LSStart,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TheyHaveNoIdeaWereComingStatsAndKeywordsAreCorrect() {
        /**
         * Title: They Have No Idea We're Coming
         * Side: Light
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Game Text: 0 side — They Have No Idea We're Coming
         * *
         * * Deploy Scarif system, Data Vault (with Stardust there), and Massassi War Room. For remainder of game,
         *              Baze, Chirrut, and Rebel troopers are spies. You may not deploy Taking Them With Us or Jedi.
         *              While this side up, once per turn, may ▼ Rogue One, a corvette, or a Scarif site. Flip this
         *              card if you control two Scarif locations.
         * *
         * * 7 side — Until We Win, Or The Chances Are Spent
         * *
         * * While this side up, your spies are defense value +2 (and power +1 if with Stardust) and are immune to
         *              Undercover. While Stardust on your spy, opponent may not cancel your Force drains at
         *              battlegrounds. Once per turn, may place a Rebel in your Lost Pile out of play to make a
         *              regular move with your Rebel spy during your control phase or cancel an attempt to target
         *              your non-Undercover Rebel spy with a weapon. Flip this card if you do not occupy two Scarif
         *              locations (unless Rogue One at a Scarif site you occupy).
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("idea").getBlueprint();

        assertEquals("They Have No Idea We're Coming", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_9);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheyHaveNoIdeaWereComingBackStatsAndKeywordsAreCorrect() {
        /**
         * Title: Until We Win, Or The Chances Are Spent
         * Side: Light
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Game Text: 0 side — They Have No Idea We're Coming
         * *
         * * Deploy Scarif system, Data Vault (with Stardust there), and Massassi War Room. For remainder of game,
         *              Baze, Chirrut, and Rebel troopers are spies. You may not deploy Taking Them With Us or Jedi.
         *              While this side up, once per turn, may ▼ Rogue One, a corvette, or a Scarif site. Flip this
         *              card if you control two Scarif locations.
         * *
         * * 7 side — Until We Win, Or The Chances Are Spent
         * *
         * * While this side up, your spies are defense value +2 (and power +1 if with Stardust) and are immune to
         *              Undercover. While Stardust on your spy, opponent may not cancel your Force drains at
         *              battlegrounds. Once per turn, may place a Rebel in your Lost Pile out of play to make a
         *              regular move with your Rebel spy during your control phase or cancel an attempt to target
         *              your non-Undercover Rebel spy with a weapon. Flip this card if you do not occupy two Scarif
         *              locations (unless Rogue One at a Scarif site you occupy).
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("idea").getOtherSideBlueprint();

        assertEquals("Until We Win, Or The Chances Are Spent", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_9);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheyHaveNoIdeaWereComingDeploysItsStartingCards() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var scarif = scn.GetLSCard("scarif");
        var vault = scn.GetLSCard("vault");
        var stardust = scn.GetLSCard("stardust");
        var warroom = scn.GetLSCard("warroom");

        scn.StartGame();

        assertInZone(Zone.LOCATIONS, scarif, vault, warroom);
        assertTrue(scn.IsAttachedTo(vault, stardust));
        assertFalse(idea.isFlipped());
    }

    @Test
    public void TheyHaveNoIdeaWereComingMakesBazeChirrutAndRebelTroopersSpies() {
        var scn = GetScenario();

        var baze = scn.GetLSCard("baze");
        var chirrut = scn.GetLSCard("chirrut");
        var trooper = scn.GetLSCard("trooper");
        var pilot = scn.GetLSCard("pilot");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSCard("vault"), baze, chirrut, trooper, pilot, stormtrooper);
        assertTrue(scn.HasKeyword(baze, Keyword.SPY));
        assertTrue(scn.HasKeyword(chirrut, Keyword.SPY));
        assertTrue(scn.HasKeyword(trooper, Keyword.SPY));
        assertFalse(scn.HasKeyword(pilot, Keyword.SPY));
        assertFalse(scn.HasKeyword(stormtrooper, Keyword.SPY));
    }

    @Test
    public void TheyHaveNoIdeaWereComingStopsJediAndTakingThemWithUs() {
        var scn = GetScenario();

        var jedi = scn.GetLSCard("jedi");
        var taking = scn.GetLSCard("taking");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();

        scn.MoveCardsToLSHand(jedi, taking, trooper);
        scn.LSActivateForceCheat(15);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(jedi));
        assertFalse(scn.LSDeployAvailable(taking));
        assertTrue(scn.LSDeployAvailable(trooper));
    }

    @Test
    public void TheyHaveNoIdeaWereComingDeploysRogueOneCorvetteOrScarifSiteOncePerTurn() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var rogue = scn.GetLSCard("rogue");
        var corvette = scn.GetLSCard("corvette");
        var beach = scn.GetLSCard("beach");
        var pad = scn.GetLSCard("pad");

        scn.StartGame();

        scn.MoveLocationToTable(pad);
        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(rogue, corvette, beach);
        scn.LSUseCardAction(idea);
        //Rogue One may land at the docking bay
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(beach);
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, beach);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(idea));
    }

    @Test
    public void TheyHaveNoIdeaWereComingFlipsWhenYouControlTwoScarifLocations() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var vault = scn.GetLSCard("vault");
        var beach = scn.GetLSCard("beach");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();

        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(vault, trooper);
        scn.MoveCardsToLocation(beach, trooper2, stormtrooper);
        //test1: only occupying the second one is not enough
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(idea.isFlipped());
        //test2: controlling both
        scn.MoveCardsToDSHand(stormtrooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(idea.isFlipped());
    }

    @Test
    public void TheyHaveNoIdeaWereComingBackFlipsWhenNotOccupyingTwoScarifLocations() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var vault = scn.GetLSCard("vault");
        var beach = scn.GetLSCard("beach");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();

        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(vault, trooper);
        scn.MoveCardsToLocation(beach, trooper2);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(idea.isFlipped());
        //test1: occupying two is enough
        scn.MoveCardsToLocation(beach, stormtrooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(idea.isFlipped());
        //test2: occupying one
        scn.MoveCardsToLSHand(trooper2);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(idea.isFlipped());
    }

    @Test
    public void TheyHaveNoIdeaWereComingBackStaysUpWhileRogueOneAtOccupiedScarifSite() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var vault = scn.GetLSCard("vault");
        var beach = scn.GetLSCard("beach");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var rogue = scn.GetLSCard("rogue");
        var pad = scn.GetLSCard("pad");

        scn.StartGame();

        scn.MoveLocationToTable(pad);
        scn.MoveCardsToLocation(vault, trooper);
        scn.MoveCardsToLocation(pad, trooper2);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(idea.isFlipped());
        //test1: Rogue One at the only Scarif site you occupy
        scn.MoveCardsToLSHand(trooper);
        scn.MoveCardsToLocation(pad, rogue);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(idea.isFlipped());
        //test2: Rogue One at a site you do not occupy
        scn.MoveCardsToLSHand(trooper2);
        scn.MoveCardsToLocation(vault, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(idea.isFlipped());
    }

    @Test
    public void TheyHaveNoIdeaWereComingBackAddsToSpies() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var vault = scn.GetLSCard("vault");
        var beach = scn.GetLSCard("beach");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var pilot = scn.GetLSCard("pilot");
        var leia = scn.GetLSCard("leia");
        var stardust = scn.GetLSCard("stardust");

        scn.StartGame();

        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(vault, trooper, pilot);
        scn.MoveCardsToLocation(scn.GetLSCard("warroom"), leia);
        scn.MoveCardsToLocation(beach, trooper2);
        int power = scn.GetPower(trooper2);
        int leiaDefense = scn.GetDefense(leia);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(idea.isFlipped());
        //test1: your spies are defense value +2
        assertEquals(3, scn.GetDefense(trooper));
        assertEquals(leiaDefense + 2, scn.GetDefense(leia));
        assertEquals(2, scn.GetDefense(pilot));
        //test2: only the spy with Stardust is power +1
        assertEquals(2, scn.GetPower(trooper));
        assertEquals(0, scn.GetPower(pilot));
        assertEquals(power, scn.GetPower(trooper2));
    }

    @Test
    public void TheyHaveNoIdeaWereComingBackMakesSpiesImmuneToUndercover() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var vault = scn.GetLSCard("vault");
        var beach = scn.GetLSCard("beach");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var undercover = scn.GetLSCard("undercover");

        scn.StartGame();

        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(vault, trooper);
        scn.MoveCardsToLSHand(undercover);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        //test1: front side
        assertTrue(scn.LSDeployAvailable(undercover));
        scn.LSPass();
        scn.DSPass();
        scn.MoveCardsToLocation(beach, trooper2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        //test2: back side
        assertTrue(idea.isFlipped());
        assertFalse(scn.LSDeployAvailable(undercover));
    }

    @Test
    public void TheyHaveNoIdeaWereComingBackStopsOpponentFromCancelingForceDrainsWhileStardustOnSpy() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var vault = scn.GetLSCard("vault");
        var beach = scn.GetLSCard("beach");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var stardust = scn.GetLSCard("stardust");
        var scarif = scn.GetLSCard("scarif");
        var orders = scn.GetDSCard("orders");
        var dreadnaught = scn.GetDSCard("dreadnaught");

        scn.StartGame();

        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(vault, trooper);
        scn.MoveCardsToLocation(beach, trooper2);
        scn.MoveCardsToLocation(scarif, dreadnaught);
        scn.AttachCardsTo(trooper, stardust);
        scn.MoveCardsToDSHand(orders);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(idea.isFlipped());
        scn.LSForceDrainAt(beach);
        assertFalse(scn.DSCardPlayAvailable(orders));
    }

    @Test
    public void TheyHaveNoIdeaWereComingBackLetsOpponentCancelForceDrainWhileStardustNotOnSpy() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var vault = scn.GetLSCard("vault");
        var beach = scn.GetLSCard("beach");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var stardust = scn.GetLSCard("stardust");
        var scarif = scn.GetLSCard("scarif");
        var orders = scn.GetDSCard("orders");
        var dreadnaught = scn.GetDSCard("dreadnaught");

        scn.StartGame();

        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(vault, trooper);
        scn.MoveCardsToLocation(beach, trooper2);
        scn.MoveCardsToLocation(scarif, dreadnaught);
        scn.MoveCardsToDSHand(orders);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(idea.isFlipped());
        scn.LSForceDrainAt(beach);
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(orders));
    }

    @Test
    public void TheyHaveNoIdeaWereComingBackPlacesRebelOutOfPlayToMoveSpyDuringControlPhase() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var vault = scn.GetLSCard("vault");
        var beach = scn.GetLSCard("beach");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var pilot = scn.GetLSCard("pilot");
        var artoo = scn.GetLSCard("artoo");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();

        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(vault, trooper, leia);
        scn.MoveCardsToLocation(beach, trooper2);
        scn.MoveCardsToTopOfOwnLostPile(pilot, artoo);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(idea.isFlipped());
        scn.LSUseCardAction(idea);
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, leia, trooper2));
        scn.LSChooseCard(leia);
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(pilot);
        scn.PassAllResponses();
        assertAtLocation(beach, leia);
        assertInZone(Zone.OUT_OF_PLAY, pilot);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(idea));
    }

    @Test
    public void TheyHaveNoIdeaWereComingBackCancelsWeaponTargetingOfRebelSpy() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var vault = scn.GetLSCard("vault");
        var beach = scn.GetLSCard("beach");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var pilot = scn.GetLSCard("pilot");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(vault, trooper);
        scn.MoveCardsToLocation(beach, trooper2);
        scn.AttachCardsTo(stormtrooper, rifle);
        scn.MoveCardsToTopOfOwnLostPile(pilot);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(idea.isFlipped());
        scn.MoveCardsToLocation(vault, stormtrooper, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(vault);
        scn.PassAllResponses();
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(trooper);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(idea);
        scn.LSChooseCard(pilot);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, pilot);
        assertFalse(trooper.isHit());
    }

    @Test
    public void TheyHaveNoIdeaWereComingBackDoesNotCancelWeaponTargetingOfNonSpy() {
        var scn = GetScenario();

        var idea = scn.GetLSCard("idea");
        var vault = scn.GetLSCard("vault");
        var beach = scn.GetLSCard("beach");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var pilot = scn.GetLSCard("pilot");
        var leia = scn.GetLSCard("leia");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(vault, trooper, pilot);
        scn.MoveCardsToLocation(beach, trooper2);
        scn.AttachCardsTo(stormtrooper, rifle);
        scn.MoveCardsToTopOfOwnLostPile(leia);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(idea.isFlipped());
        scn.MoveCardsToLocation(vault, stormtrooper, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(vault);
        scn.PassAllResponses();
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(pilot);
        scn.PassForceUseResponses();
        assertFalse(scn.LSCardActionAvailable(idea));
    }
}
