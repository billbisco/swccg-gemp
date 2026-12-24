package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

public class Card_216_011_Tests {
    private static final StartingSetup DSStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("verge", "216_11");
                put("deathstar", "216_7");
                put("scarif", "216_13");
                put("tower", "216_15");
                put("gate", "216_18");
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
                    put("beachLS", "209_24");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("speeder", "3_69");
                }},
                new HashMap<>()
                {{
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("dreadnaught", "106_13");
                    put("victory", "2_155");
                    put("tie", "1_304");
                    put("krennic", "209_36");
                    put("tarkin", "1_179");
                    put("vader", "1_168");
                    put("ponda", "1_190");
                    put("commander", "2_91");
                    put("battleship", "12_184");
                    put("shield", "201_29");
                    put("walker", "8_171");
                    put("droid", "1_192");
                    put("beach", "216_14");
                    put("pad", "216_17");
                    put("command", "216_16");
                    put("bright", "7_218");
                    put("dantooine", "1_282");
                    put("devastator", "1_301");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                DSStart,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OnTheVergeOfGreatnessStatsAndKeywordsAreCorrect() {
        /**
         * Title: On The Verge Of Greatness
         * Side: Dark
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Game Text: 0 side — On The Verge Of Greatness
         * *
         * * Deploy [Set 16] Death Star and Scarif systems, Citadel Tower, and Shield Gate. For remainder of game,
         *              you may not deploy Endor Shield, non-Imperial characters, or non-Imperial starships. Once per
         *              turn, may ▼ a Scarif battleground. Your non-unique Imperials, vehicles, and capital starships
         *              are deploy -1 (-2 if a Star Destroyer). Non-unique Imperials are forfeit +1. Flip this card
         *              if Krennic or Tarkin at a Scarif battleground site and Death Star orbiting Scarif.
         * *
         * * 7 side — Taking Control Of The Weapon
         * *
         * * While this side up, A Bright Center To The Universe cancels opponent's Force drain modifiers everywhere.
         *              Vader may make a regular move to a battle just initiated. At Death Star, system it orbits,
         *              and sites related to either, your total battle destiny is +1 (+2 if your non-unique card with
         *              ability in battle). During your draw phase, may retrieve a non-unique card with ability. Flip
         *              this card if you do not have a leader at a Scarif battleground site. Place out of play if
         *              Death Star or Shield Gate not on table.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("verge").getBlueprint();

        assertEquals("On The Verge Of Greatness", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OnTheVergeOfGreatnessBackStatsAndKeywordsAreCorrect() {
        /**
         * Title: Taking Control Of The Weapon
         * Side: Dark
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Game Text: 0 side — On The Verge Of Greatness
         * *
         * * Deploy [Set 16] Death Star and Scarif systems, Citadel Tower, and Shield Gate. For remainder of game,
         *              you may not deploy Endor Shield, non-Imperial characters, or non-Imperial starships. Once per
         *              turn, may ▼ a Scarif battleground. Your non-unique Imperials, vehicles, and capital starships
         *              are deploy -1 (-2 if a Star Destroyer). Non-unique Imperials are forfeit +1. Flip this card
         *              if Krennic or Tarkin at a Scarif battleground site and Death Star orbiting Scarif.
         * *
         * * 7 side — Taking Control Of The Weapon
         * *
         * * While this side up, A Bright Center To The Universe cancels opponent's Force drain modifiers everywhere.
         *              Vader may make a regular move to a battle just initiated. At Death Star, system it orbits,
         *              and sites related to either, your total battle destiny is +1 (+2 if your non-unique card with
         *              ability in battle). During your draw phase, may retrieve a non-unique card with ability. Flip
         *              this card if you do not have a leader at a Scarif battleground site. Place out of play if
         *              Death Star or Shield Gate not on table.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("verge").getOtherSideBlueprint();

        assertEquals("Taking Control Of The Weapon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OnTheVergeOfGreatnessDeploysItsStartingCards() {
        var scn = GetScenario();

        var deathstar = scn.GetDSCard("deathstar");
        var scarif = scn.GetDSCard("scarif");
        var tower = scn.GetDSCard("tower");
        var gate = scn.GetDSCard("gate");

        scn.StartGame();

        assertInZone(Zone.LOCATIONS, deathstar, scarif, tower);
        assertTrue(scn.IsAttachedTo(scarif, gate));
    }

    @Test
    public void OnTheVergeOfGreatnessOnlyAllowsImperialCharactersAndStarshipsAndNoEndorShield() {
        var scn = GetScenario();

        var trooper = scn.GetDSCard("trooper");
        var ponda = scn.GetDSCard("ponda");
        var battleship = scn.GetDSCard("battleship");
        var victory = scn.GetDSCard("victory");
        var shield = scn.GetDSCard("shield");

        scn.StartGame();

        scn.MoveCardsToDSHand(trooper, ponda, battleship, victory, shield);
        scn.DSActivateForceCheat(15);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(trooper));
        assertTrue(scn.DSDeployAvailable(victory));
        assertFalse(scn.DSDeployAvailable(ponda));
        assertFalse(scn.DSDeployAvailable(battleship));
        assertFalse(scn.DSDeployAvailable(shield));
    }

    @Test
    public void OnTheVergeOfGreatnessDoesNotLimitOpponentsDeployments() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");

        scn.StartGame();

        scn.MoveCardsToLSHand(luke);
        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(luke));
        assertEquals(speeder.getBlueprint().getDeployCost().intValue(), scn.GetDeployCost(speeder));
    }

    @Test
    public void OnTheVergeOfGreatnessReducesDeployCostOfOwnNonUniqueImperialsVehiclesAndCapitals() {
        var scn = GetScenario();

        var trooper = scn.GetDSCard("trooper");
        var commander = scn.GetDSCard("commander");
        var tarkin = scn.GetDSCard("tarkin");
        var walker = scn.GetDSCard("walker");
        var victory = scn.GetDSCard("victory");
        var dreadnaught = scn.GetDSCard("dreadnaught");
        var tie = scn.GetDSCard("tie");
        var devastator = scn.GetDSCard("devastator");

        scn.StartGame();

        //test1: non-unique Imperials, vehicles and capital starships are -1
        assertEquals(0, scn.GetDeployCost(trooper));
        assertEquals(2, scn.GetDeployCost(commander));
        assertEquals(walker.getBlueprint().getDeployCost() - 1, scn.GetDeployCost(walker), scn.epsilon);
        assertEquals(4, scn.GetDeployCost(dreadnaught));
        //test2: a non-unique Star Destroyer is -2
        assertEquals(4, scn.GetDeployCost(victory));
        //test3: unique cards and starfighters are not reduced
        assertEquals(4, scn.GetDeployCost(tarkin));
        assertEquals(devastator.getBlueprint().getDeployCost(), scn.GetDeployCost(devastator), scn.epsilon);
        assertEquals(1, scn.GetDeployCost(tie));
    }

    @Test
    public void OnTheVergeOfGreatnessAddsOneToForfeitOfNonUniqueImperials() {
        var scn = GetScenario();

        var trooper = scn.GetDSCard("trooper");
        var tarkin = scn.GetDSCard("tarkin");
        var tower = scn.GetDSCard("tower");

        scn.StartGame();

        scn.MoveCardsToLocation(tower, trooper, tarkin);
        assertEquals(3, scn.GetForfeit(trooper));
        assertEquals(6, scn.GetForfeit(tarkin));
    }

    @Test
    public void OnTheVergeOfGreatnessDeploysScarifBattlegroundOncePerTurn() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var beach = scn.GetDSCard("beach");
        var pad = scn.GetDSCard("pad");
        var command = scn.GetDSCard("command");

        scn.StartGame();

        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(beach, pad, command);
        scn.DSUseCardAction(verge, "Deploy a Scarif battleground");
        //only the two battlegrounds
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(beach);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, beach);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(verge));
    }

    @Test
    public void OnTheVergeOfGreatnessFlipsWhenKrennicAtScarifBattlegroundSiteAndDeathStarOrbitsScarif() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var krennic = scn.GetDSCard("krennic");

        scn.StartGame();

        //test1: Death Star does not orbit Scarif yet
        scn.MoveCardsToLocation(tower, krennic);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(verge.isFlipped());
        //test2: Death Star orbits Scarif
        deathstar.setSystemOrbited("Scarif");
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(verge.isFlipped());
    }

    @Test
    public void OnTheVergeOfGreatnessFlipsWithTarkinButNotWithAnotherLeader() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var tarkin = scn.GetDSCard("tarkin");
        var commander = scn.GetDSCard("commander");

        scn.StartGame();

        deathstar.setSystemOrbited("Scarif");
        //test1: another leader is not enough
        scn.MoveCardsToLocation(tower, commander);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(verge.isFlipped());
        //test2: Tarkin
        scn.MoveCardsToLocation(tower, tarkin);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(verge.isFlipped());
    }

    @Test
    public void OnTheVergeOfGreatnessDoesNotFlipWithKrennicAtNonBattlegroundOrSystem() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var pad = scn.GetDSCard("pad");
        var krennic = scn.GetDSCard("krennic");

        scn.StartGame();

        deathstar.setSystemOrbited("Scarif");
        scn.MoveLocationToTable(pad);
        scn.MoveCardsToLocation(pad, krennic);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(verge.isFlipped());
    }

    @Test
    public void OnTheVergeOfGreatnessBackFlipsWithoutLeaderAtScarifBattlegroundSite() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var krennic = scn.GetDSCard("krennic");
        var commander = scn.GetDSCard("commander");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        deathstar.setSystemOrbited("Scarif");
        scn.MoveCardsToLocation(tower, krennic);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(verge.isFlipped());
        //test1: any leader of yours keeps it up
        scn.MoveCardsToDSHand(krennic);
        scn.MoveCardsToLocation(tower, commander, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(verge.isFlipped());
        //test2: no leader
        scn.MoveCardsToDSHand(commander);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(verge.isFlipped());
    }

    @Test
    public void OnTheVergeOfGreatnessBackIsPlacedOutOfPlayWithoutShieldGate() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var krennic = scn.GetDSCard("krennic");
        var gate = scn.GetDSCard("gate");

        scn.StartGame();

        deathstar.setSystemOrbited("Scarif");
        scn.MoveCardsToLocation(tower, krennic);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(verge.isFlipped());
        scn.MoveOutOfPlay(gate);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.OUT_OF_PLAY, verge);
    }

    @Test
    public void OnTheVergeOfGreatnessFrontIsNotPlacedOutOfPlayWithoutShieldGate() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var gate = scn.GetDSCard("gate");

        scn.StartGame();

        scn.MoveOutOfPlay(gate);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.SIDE_OF_TABLE, verge);
    }

    @Test
    public void OnTheVergeOfGreatnessBackKeepsForRemainderOfGameText() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var krennic = scn.GetDSCard("krennic");
        var trooper = scn.GetDSCard("trooper");
        var ponda = scn.GetDSCard("ponda");
        var beach = scn.GetDSCard("beach");

        scn.StartGame();

        deathstar.setSystemOrbited("Scarif");
        scn.MoveCardsToLocation(tower, krennic);
        scn.MoveCardsToDSHand(ponda);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(verge.isFlipped());
        assertEquals(0, scn.GetDeployCost(trooper));
        assertFalse(scn.DSDeployAvailable(ponda));
        scn.MoveCardsToTopOfOwnReserveDeck(beach);
        scn.DSUseCardAction(verge, "Deploy a Scarif battleground");
        scn.DSChooseCard(beach);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(verge));
    }

    @Test
    public void OnTheVergeOfGreatnessBackMovesVaderToBattleJustInitiated() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var beach = scn.GetDSCard("beach");
        var krennic = scn.GetDSCard("krennic");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();

        deathstar.setSystemOrbited("Scarif");
        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(tower, krennic, luke);
        scn.MoveCardsToLocation(beach, vader);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tower);
        scn.DSUseCardAction(verge, "Move Vader");
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(vader));
    }

    @Test
    public void OnTheVergeOfGreatnessBackMayDeclineToMoveVader() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var beach = scn.GetDSCard("beach");
        var krennic = scn.GetDSCard("krennic");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();

        deathstar.setSystemOrbited("Scarif");
        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(tower, krennic, luke);
        scn.MoveCardsToLocation(beach, vader);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tower);
        assertTrue(scn.DSCardActionAvailable(verge, "Move Vader"));
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertAtLocation(beach, vader);
    }

    @Test
    public void OnTheVergeOfGreatnessBackAddsOneToTotalBattleDestinyAtScarifSites() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var krennic = scn.GetDSCard("krennic");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();

        deathstar.setSystemOrbited("Scarif");
        scn.MoveCardsToLocation(tower, krennic, vader, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tower);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(2);
        scn.SkipToDamageSegment(true);
        //the Vader in this battle adds 1 to each battle destiny draw
        assertEquals(5, scn.GetDSTotalDestiny());
        assertEquals(2, scn.GetLSTotalDestiny());
    }

    @Test
    public void OnTheVergeOfGreatnessBackAddsTwoToTotalBattleDestinyWithNonUniqueCardWithAbility() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var krennic = scn.GetDSCard("krennic");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();

        deathstar.setSystemOrbited("Scarif");
        scn.MoveCardsToLocation(tower, krennic, vader, trooper, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tower);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        //the Vader in this battle adds 1 to each battle destiny draw
        assertEquals(6, scn.GetDSTotalDestiny());
    }

    @Test
    public void OnTheVergeOfGreatnessBackDoesNotAddToBattleDestinyElsewhere() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var krennic = scn.GetDSCard("krennic");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        deathstar.setSystemOrbited("Scarif");
        scn.MoveCardsToLocation(tower, krennic);
        scn.MoveCardsToLocation(chasm, vader, trooper, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chasm);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertTrue(verge.isFlipped());
        //the Vader in this battle adds 1 to each battle destiny draw
        assertEquals(4, scn.GetDSTotalDestiny());
    }

    @Test
    public void OnTheVergeOfGreatnessBackRetrievesNonUniqueCardWithAbilityOnceDuringDrawPhase() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var krennic = scn.GetDSCard("krennic");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();

        deathstar.setSystemOrbited("Scarif");
        scn.MoveCardsToLocation(tower, krennic);
        scn.MoveCardsToTopOfOwnLostPile(trooper, vader, droid);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(verge, "Retrieve"));
        scn.SkipToPhase(Phase.DRAW);
        scn.DSUseCardAction(verge, "Retrieve");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, trooper);
        assertInZone(Zone.LOST_PILE, vader);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(verge, "Retrieve"));
    }

    @Test
    public void OnTheVergeOfGreatnessBackMakesABrightCenterCancelForceDrainModifiersEverywhere() {
        var scn = GetScenario();

        var verge = scn.GetDSCard("verge");
        var deathstar = scn.GetDSCard("deathstar");
        var tower = scn.GetDSCard("tower");
        var krennic = scn.GetDSCard("krennic");
        var bright = scn.GetDSCard("bright");
        var dantooine = scn.GetDSCard("dantooine");
        var beachLS = scn.GetLSCard("beachLS");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();

        scn.MoveLocationToTable(beachLS);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(beachLS, rebel);
        scn.MoveCardsToDSHand(bright);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(bright);
        scn.DSChooseCard(deathstar);
        scn.DSChooseCard(dantooine);
        scn.PassAllResponses();
        //test1: front side: a site not related to the target system keeps its Force drain +1
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(verge.isFlipped());
        scn.LSForceDrainAt(beachLS);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal());
        scn.PassForceDrainStartResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        //test2: back side: canceled everywhere
        deathstar.setSystemOrbited("Scarif");
        scn.MoveCardsToLocation(tower, krennic);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(verge.isFlipped());
        scn.LSForceDrainAt(beachLS);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(1, scn.GetForceDrainTotal());
    }
}
