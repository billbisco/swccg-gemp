package com.gempukku.swccgo.cards.set204.light;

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

public class Card_204_032_Tests {
    private static final StartingSetup LSStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("allies", "204_32");
                put("jakku", "204_26");
                put("niima", "204_27");
                put("falcon", "206_8");
                put("graveyard", "204_14");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("graveyard"));
        }
    };

    private static final StartingSetup AlliesWithoutGraveyard = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("allies", "204_32");
                put("jakku", "204_26");
                put("niima", "204_27");
                put("falcon", "206_8");
                put("graveyard", "204_14");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSPass();
        }
    };

    private static final StartingSetup AgentsStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("agents", "10_29");
                put("city", "7_277");
                put("coruscant", "7_275");
                put("xizor", "10_45");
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
                    put("rey", "204_9");
                    put("luke", "1_19");
                    put("rebeljedi", "217_38");
                    put("harc", "7_20");
                    put("fleet", "9_2");
                    put("poe", "204_8");
                    put("finn", "204_6");
                    put("villager", "204_13");
                    put("villager2", "204_13");
                    put("tuanul", "204_31");
                    put("starships", "204_30");
                    put("encampment", "204_29");
                    put("tie", "204_34");
                    put("solo", "204_11");
                    put("rebel", "1_28");
                    put("corvette", "1_140");
                    put("supply", "221_74");
                }},
                new HashMap<>()
                {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("dreadnaught", "106_13");
                    put("cantina", "1_290");
                    put("castle", "209_50");
                    put("visage", "213_16");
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
    public void OldAlliesStatsAndKeywordsAreCorrect() {
        /**
         * Title: Old Allies
         * Side: Light
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Icons: Episode VII
         * Game Text: 0 side — Old Allies
         * *
         * * Deploy Jakku system and Niima Outpost Shipyard (with [Episode VII] Falcon there). May deploy Graveyard
         *              Of Giants. For remainder of game, you may not deploy Combined Fleet Action, Harc Seff, Luke,
         *              or Jedi. Your Destiny is suspended. Opponent's [Reflections 2] objective targets Rey instead
         *              of Luke. While Rey at a battleground site, Visage Of The Emperor is suspended. Once per turn,
         *              may ▼ a Jakku location. Flip this card if you control Jakku system and occupy two Jakku
         *              battleground sites (or vice versa).
         * *
         * * 7 side — We Need Your Help
         * *
         * * While this side up, once during opponent's control phase, if you control two Jakku battlegrounds and are
         *              about to lose Force (except to a Force drain at a Jakku location), may reduce that Force loss
         *              to 1 (may not be further reduced). Once per turn, during battle involving your Resistance
         *              character, may subtract 2 from a just drawn destiny. While with Han, your [Episode VII]
         *              characters and [Episode VII] starships are defense value +2. Flip this card if you do not
         *              occupy two battlegrounds.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("allies").getBlueprint();

        assertEquals("Old Allies", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_VII);
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OldAlliesBackStatsAndKeywordsAreCorrect() {
        /**
         * Title: We Need Your Help
         * Side: Light
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Icons: Episode VII
         * Game Text: 0 side — Old Allies
         * *
         * * Deploy Jakku system and Niima Outpost Shipyard (with [Episode VII] Falcon there). May deploy Graveyard
         *              Of Giants. For remainder of game, you may not deploy Combined Fleet Action, Harc Seff, Luke,
         *              or Jedi. Your Destiny is suspended. Opponent's [Reflections 2] objective targets Rey instead
         *              of Luke. While Rey at a battleground site, Visage Of The Emperor is suspended. Once per turn,
         *              may ▼ a Jakku location. Flip this card if you control Jakku system and occupy two Jakku
         *              battleground sites (or vice versa).
         * *
         * * 7 side — We Need Your Help
         * *
         * * While this side up, once during opponent's control phase, if you control two Jakku battlegrounds and are
         *              about to lose Force (except to a Force drain at a Jakku location), may reduce that Force loss
         *              to 1 (may not be further reduced). Once per turn, during battle involving your Resistance
         *              character, may subtract 2 from a just drawn destiny. While with Han, your [Episode VII]
         *              characters and [Episode VII] starships are defense value +2. Flip this card if you do not
         *              occupy two battlegrounds.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("allies").getOtherSideBlueprint();

        assertEquals("We Need Your Help", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_VII);
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OldAlliesDeploysItsStartingCards() {
        var scn = GetScenario();

        var jakku = scn.GetLSCard("jakku");
        var niima = scn.GetLSCard("niima");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();

        assertInZone(Zone.LOCATIONS, jakku, niima);
        assertAtLocation(niima, falcon);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("graveyard"));
    }

    protected VirtualTableScenario GetScenarioWithoutGraveyard() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                }},
                new HashMap<>()
                {{
                }},
                10,
                10,
                AlliesWithoutGraveyard,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OldAlliesMayDeclineToDeployGraveyardOfGiants() {
        var scn = GetScenarioWithoutGraveyard();

        var jakku = scn.GetLSCard("jakku");
        var niima = scn.GetLSCard("niima");
        var falcon = scn.GetLSCard("falcon");
        var graveyard = scn.GetLSCard("graveyard");

        scn.StartGame();

        assertInZone(Zone.LOCATIONS, jakku, niima);
        assertAtLocation(niima, falcon);
        assertInZone(Zone.RESERVE_DECK, graveyard);
    }

    @Test
    public void OldAlliesStopsLukeJediHarcSeffAndCombinedFleetAction() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var rebeljedi = scn.GetLSCard("rebeljedi");
        var harc = scn.GetLSCard("harc");
        var fleet = scn.GetLSCard("fleet");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();

        scn.MoveCardsToLSHand(luke, rebeljedi, harc, fleet, rebel);
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(luke));
        assertFalse(scn.LSDeployAvailable(rebeljedi));
        assertFalse(scn.LSDeployAvailable(harc));
        assertFalse(scn.LSDeployAvailable(fleet));
        assertTrue(scn.LSDeployAvailable(rebel));
    }

    protected VirtualTableScenario GetBringHimBeforeMeScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                }},
                new HashMap<>()
                {{
                    put("vader", "1_168");
                }},
                10,
                10,
                LSStart,
                StartingSetup.BHBMObjective,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OldAlliesSuspendsYourDestiny() {
        var scn = GetBringHimBeforeMeScenario();

        var niima = scn.GetLSCard("niima");
        var destiny = scn.GetDSCard("destiny");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveCardsToLocation(niima, vader);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertInZone(Zone.ATTACHED, destiny);
        assertEquals(0, scn.GetLSLostPileCount());
    }

    protected VirtualTableScenario GetAgentsOfBlackSunScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("rey", "204_9");
                    put("luke", "1_19");
                }},
                new HashMap<>()
                {{
                }},
                10,
                10,
                LSStart,
                AgentsStart,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OldAlliesMakesReflectionsTwoObjectiveTargetRey() {
        var scn = GetAgentsOfBlackSunScenario();

        var rey = scn.GetLSCard("rey");
        var luke = scn.GetLSCard("luke");
        var niima = scn.GetLSCard("niima");
        var agents = scn.GetDSCard("agents");
        var xizor = scn.GetDSCard("xizor");

        scn.StartGame();

        //test1: Rey at a battleground site keeps the objective from flipping
        scn.MoveCardsToLocation(niima, xizor, rey);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(agents.isFlipped());
        //test2: Luke does not
        scn.MoveCardsToLSHand(rey);
        scn.MoveCardsToLocation(niima, luke);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(agents.isFlipped());
    }

    @Test
    public void OldAlliesSuspendsVisageOfTheEmperorWhileReyAtBattlegroundSite() {
        var scn = GetScenario();

        var rey = scn.GetLSCard("rey");
        var niima = scn.GetLSCard("niima");
        var encampment = scn.GetLSCard("encampment");
        var castle = scn.GetDSCard("castle");
        var visage = scn.GetDSCard("visage");

        scn.StartGame();

        scn.MoveLocationToTable(castle);
        scn.MoveLocationToTable(encampment);
        scn.AttachCardsTo(castle, visage);
        //test1: Rey at a battleground site
        scn.MoveCardsToLocation(niima, rey);
        scn.SkipToLSTurn();
        assertEquals(0, scn.GetDSLostPileCount());
        //test2: Rey at another site
        scn.MoveCardsToLocation(encampment, rey);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void OldAlliesDeploysJakkuLocationOncePerTurn() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var tuanul = scn.GetLSCard("tuanul");
        var supply = scn.GetLSCard("supply");
        var starships = scn.GetLSCard("starships");
        var encampment = scn.GetLSCard("encampment");

        scn.StartGame();

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(tuanul, starships, encampment, supply);
        scn.LSUseCardAction(allies);
        //only the Jakku locations
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(tuanul);
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, tuanul);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(allies));
    }

    @Test
    public void OldAlliesFlipsWhenControllingJakkuAndOccupyingTwoBattlegroundSites() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var jakku = scn.GetLSCard("jakku");
        var niima = scn.GetLSCard("niima");
        var tuanul = scn.GetLSCard("tuanul");
        var villager = scn.GetLSCard("villager");
        var villager2 = scn.GetLSCard("villager2");
        var corvette = scn.GetLSCard("corvette");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        scn.MoveLocationToTable(tuanul);
        scn.MoveCardsToLocation(jakku, corvette);
        scn.MoveCardsToLocation(niima, villager);
        //test1: one site is not enough
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(allies.isFlipped());
        //test2: occupying two sites, one of them with opponent
        scn.MoveCardsToLocation(tuanul, villager2, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(allies.isFlipped());
    }

    @Test
    public void OldAlliesFlipsWhenOccupyingJakkuAndControllingTwoBattlegroundSites() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var jakku = scn.GetLSCard("jakku");
        var niima = scn.GetLSCard("niima");
        var tuanul = scn.GetLSCard("tuanul");
        var villager = scn.GetLSCard("villager");
        var villager2 = scn.GetLSCard("villager2");
        var corvette = scn.GetLSCard("corvette");
        var trooper = scn.GetDSCard("trooper");
        var dreadnaught = scn.GetDSCard("dreadnaught");

        scn.StartGame();

        scn.MoveLocationToTable(tuanul);
        scn.MoveCardsToLocation(jakku, corvette, dreadnaught);
        scn.MoveCardsToLocation(niima, villager);
        scn.MoveCardsToLocation(tuanul, villager2, trooper);
        //test1: controlling neither the system nor both sites
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(allies.isFlipped());
        //test2: controlling both sites
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(allies.isFlipped());
    }

    @Test
    public void OldAlliesDoesNotFlipWithNonBattlegroundSite() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var jakku = scn.GetLSCard("jakku");
        var niima = scn.GetLSCard("niima");
        var encampment = scn.GetLSCard("encampment");
        var villager = scn.GetLSCard("villager");
        var villager2 = scn.GetLSCard("villager2");
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();

        scn.MoveLocationToTable(encampment);
        scn.MoveCardsToLocation(jakku, corvette);
        scn.MoveCardsToLocation(niima, villager);
        scn.MoveCardsToLocation(encampment, villager2);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(allies.isFlipped());
    }

    private void FlipObjective(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetLSCard("tuanul"));
        scn.MoveCardsToLocation(scn.GetLSCard("jakku"), scn.GetLSCard("corvette"));
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard("villager"));
        scn.MoveCardsToLocation(scn.GetLSCard("tuanul"), scn.GetLSCard("villager2"));
    }

    @Test
    public void OldAlliesBackFlipsWhenNotOccupyingTwoBattlegrounds() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var jakku = scn.GetLSCard("jakku");
        var niima = scn.GetLSCard("niima");
        var tuanul = scn.GetLSCard("tuanul");
        var villager = scn.GetLSCard("villager");
        var villager2 = scn.GetLSCard("villager2");
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();

        FlipObjective(scn);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(allies.isFlipped());
        //test1: two battlegrounds, not both sites
        scn.MoveCardsToLSHand(villager);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(allies.isFlipped());
        //test2: one battleground
        scn.MoveCardsToLSHand(villager2);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(allies.isFlipped());
    }

    @Test
    public void OldAlliesBackReducesForceLossToOneOnceDuringOpponentsControlPhase() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var vader = scn.GetDSCard("vader");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        FlipObjective(scn);
        scn.MoveCardsToLocation(cantina, vader);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(allies.isFlipped());
        scn.DSForceDrainAt(cantina);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal());
        scn.PassResponses("FORCE_LOSS_INITIATED");
        scn.LSUseCardAction(allies);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void OldAlliesBackMayDeclineToReduceForceLoss() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var vader = scn.GetDSCard("vader");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        FlipObjective(scn);
        scn.MoveCardsToLocation(cantina, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(cantina);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        scn.PassResponses("FORCE_LOSS_INITIATED");
        assertTrue(scn.LSCardActionAvailable(allies));
        scn.LSPass();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(2, scn.GetLSLostPileCount());
    }

    @Test
    public void OldAlliesBackDoesNotReduceForceDrainAtJakkuLocation() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var starships = scn.GetLSCard("starships");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveLocationToTable(starships);
        FlipObjective(scn);
        scn.MoveCardsToLocation(starships, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(starships);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal());
        scn.PassResponses("FORCE_LOSS_INITIATED");
        assertTrue(allies.isFlipped());
        assertFalse(scn.LSCardActionAvailable(allies));
    }

    @Test
    public void OldAlliesBackDoesNotReduceForceLossWithoutControllingTwoJakkuBattlegrounds() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var niima = scn.GetLSCard("niima");
        var tuanul = scn.GetLSCard("tuanul");
        var vader = scn.GetDSCard("vader");
        var cantina = scn.GetDSCard("cantina");
        var trooper = scn.GetDSCard("trooper");
        var dreadnaught = scn.GetDSCard("dreadnaught");

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        FlipObjective(scn);
        scn.MoveCardsToLocation(cantina, vader);
        scn.MoveCardsToLocation(niima, trooper);
        scn.MoveCardsToLocation(scn.GetLSCard("jakku"), dreadnaught);
        scn.MoveCardsToLSHand(scn.GetLSCard("corvette"));
        scn.MoveCardsToLocation(scn.GetLSCard("jakku"), scn.GetLSCard("corvette"));
        scn.MoveCardsToDSHand(dreadnaught);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(allies.isFlipped());
        scn.MoveCardsToLocation(scn.GetLSCard("jakku"), dreadnaught);
        scn.DSForceDrainAt(cantina);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        scn.PassResponses("FORCE_LOSS_INITIATED");
        assertFalse(scn.LSCardActionAvailable(allies));
    }

    @Test
    public void OldAlliesBackSubtractsTwoFromDestinyOncePerTurn() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var niima = scn.GetLSCard("niima");
        var poe = scn.GetLSCard("poe");
        var rey = scn.GetLSCard("rey");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        FlipObjective(scn);
        scn.MoveCardsToLocation(niima, rey);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(allies.isFlipped());
        scn.MoveCardsToLocation(niima, vader, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(niima);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(4);
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        //test1: subtract 2 from the destiny just drawn
        scn.LSUseCardAction(allies);
        scn.PassDestinyDrawResponses();
        //the Vader in this battle adds 1 to each battle destiny draw
        assertEquals(4, scn.GetDSTotalDestiny());
        //test2: once per turn
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        assertFalse(scn.LSAnyDecisionsAvailable());
    }

    @Test
    public void OldAlliesBackDoesNotSubtractFromDestinyWithoutResistanceCharacter() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var cantina = scn.GetDSCard("cantina");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        FlipObjective(scn);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, rebel, vader, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(cantina);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(5);
        scn.SkipToDamageSegment(true);
        assertTrue(allies.isFlipped());
        //the Vader in this battle adds 1 to each battle destiny draw
        assertEquals(6, scn.GetDSTotalDestiny());
    }

    @Test
    public void OldAlliesBackAddsToDefenseOfEpisodeSevenCharactersAndStarshipsWithHan() {
        var scn = GetScenario();

        var allies = scn.GetLSCard("allies");
        var niima = scn.GetLSCard("niima");
        var poe = scn.GetLSCard("poe");
        var finn = scn.GetLSCard("finn");
        var rebel = scn.GetLSCard("rebel");
        var solo = scn.GetLSCard("solo");
        var falcon = scn.GetLSCard("falcon");
        var tuanul = scn.GetLSCard("tuanul");
        var villager2 = scn.GetLSCard("villager2");

        scn.StartGame();

        FlipObjective(scn);
        scn.MoveCardsToLocation(niima, finn, rebel, falcon);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(allies.isFlipped());
        int finnDefense = scn.GetDefense(finn);
        int rebelDefense = scn.GetDefense(rebel);
        int falconDefense = scn.GetDefense(falcon);
        int villagerDefense = scn.GetDefense(villager2);
        scn.MoveCardsToLocation(niima, solo);
        //test1: with Han
        assertEquals(finnDefense + 2, scn.GetDefense(finn));
        assertEquals(falconDefense + 2, scn.GetDefense(falcon));
        //test2: not [Episode VII], or not with Han
        assertEquals(rebelDefense, scn.GetDefense(rebel));
        assertEquals(villagerDefense, scn.GetDefense(villager2));
    }
}
