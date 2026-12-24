package com.gempukku.swccgo.cards.set225.dark;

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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_225_032_Tests {
    /** The Objective and the cards it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "225_32"); // The First Order Reigns
                put("crait", "225_15"); // Crait
                put("dqar", "211_19"); // D'Qar
                put("plateau", "225_17"); // Crait: Salt Plateau
                put("fleet", "225_34"); // Tracked Fleet
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 12 && !scn.AwaitingDSActivatePhaseActions(); ++i) {
                if (scn.DSDecisionAvailable("On which side"))
                    scn.DSChoose("Left");
                else
                    scn.PassResponses();
            }
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "15_18"); // Young Skywalker
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("solo", "15_14"); // Solo
                    put("wedge", "15_16"); // Wedge
                    put("xwing", "1_146"); // X-wing
                    put("jakku", "204_26"); // Jakku, 2 Light Side icons
                    put("village", "204_31"); // Jakku: Tuanul Village, 2 Light Side icons
                    put("preparation", "2_43"); // Advance Preparation
                    put("clear", "2_59"); // You're All Clear Kid!
                }},
                new HashMap<>() {{
                    put("kylo", "222_10"); // Kylo, Master Of The Knights Of Ren
                    put("trooper1", "204_40"); // First Order Stormtrooper
                    put("trooper2", "204_40"); // First Order Stormtrooper
                    put("phasma", "204_38"); // Captain Phasma, a unique stormtrooper
                    put("walker", "225_19"); // First Order AT-M6
                    put("bantha", "1_307"); // Bantha, not First Order
                    put("supremacy", "225_27"); // Supremacy
                    put("bridge", "225_28"); // Supremacy: Bridge
                    put("cavern", "225_16"); // Crait: Outpost Entrance Cavern
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("kessel", "1_288"); // Kessel
                    put("bow", "204_47"); // Bow To The First Order
                    put("fett", "15_157"); // Boba Fett
                    put("tie", "1_304"); // TIE Fighter
                    put("shuttle", "204_55"); // Kylo Ren's Command Shuttle
                    put("droid", "1_163"); // 5D6-RA-7 (Fivedesix), ability 0
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** Dark Side controls D'Qar at the start of its second turn, which 'annihilates' Tracked Fleet; ends in the given phase. */
    private void Flip(VirtualTableScenario scn, Phase phase) {
        scn.MoveCardsToLocation(scn.GetDSCard("dqar"), scn.GetDSCard("shuttle"));
        scn.SkipToDSTurn(phase);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("fleet"));
        assertTrue(scn.GetDSCard("objective").isFlipped());
    }

    /** May the pending Dark Side choice from a card pile be made with this card? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void TheFirstOrderReignsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("The First Order Reigns", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheFirstOrderReignsDeploysTwoSystemsSiteAndTrackedFleet() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("objective"));
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("crait"), scn.GetDSCard("dqar"), scn.GetDSCard("plateau"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("dqar"), scn.GetDSCard("fleet")));
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    private void AssertDeployRestrictions(VirtualTableScenario scn) {
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("bow")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("fett")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("tie")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("phasma")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("droid")));
    }

    @Test
    public void TheFirstOrderReignsForbidsBowAndAbilityOutsideEpisodeSevenOnEitherSide() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("bow"), scn.GetDSCard("fett"), scn.GetDSCard("tie"), scn.GetDSCard("phasma"), scn.GetDSCard("droid"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        AssertDeployRestrictions(scn);
        Flip(scn, Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        AssertDeployRestrictions(scn);
    }

    @Test
    public void TheFirstOrderReignsDoesNotRestrictOpponent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("wedge"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("wedge")));
    }

    @Test
    public void TheFirstOrderReignsDeploysSupremacyCardOrEpisodeSevenBattlegroundOncePerTurnOnEitherSide() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var cavern = scn.GetDSCard("cavern");
        scn.StartGame();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToBottomOfDSReserveDeck(cavern, scn.GetDSCard("supremacy"), scn.GetDSCard("bridge"), scn.GetDSCard("cantina"), scn.GetDSCard("trooper1"));
        scn.EnsureDSForcePile(8);
        scn.DSUseCardAction(objective, "Deploy Supremacy card or battleground");
        assertTrue(DSMayChoose(scn, cavern));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("supremacy")));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("bridge")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("cantina")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("trooper1")));
        scn.DSChooseCard(cavern);
        if (scn.DSDecisionAvailable("On which side"))
            scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, cavern);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, "Deploy Supremacy card or battleground"));
        Flip(scn, Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(objective, "Deploy Supremacy card or battleground"));
    }

    @Test
    public void TheFirstOrderReignsMakesSupremacyDeployForSevenToEpisodeSevenSystemsOnly() {
        var scn = GetScenario();
        var supremacy = scn.GetDSCard("supremacy");
        var crait = scn.GetDSCard("crait");
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToDSHand(supremacy);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.DrainDSForcePileTo(7);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(supremacy);
        assertTrue(scn.DSHasCardChoiceAvailable(crait));
        assertTrue(scn.DSHasCardChoiceNotAvailable(kessel));
        scn.DSChooseCard(crait);
        scn.PassAllResponses();
        assertAtLocation(crait, supremacy);
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void TheResistanceIsDoomedNoLongerReducesSupremacysDeployCost() {
        var scn = GetScenario();
        var supremacy = scn.GetDSCard("supremacy");
        scn.StartGame();
        scn.MoveCardsToDSHand(supremacy);
        Flip(scn, Phase.CONTROL);
        scn.EnsureDSForcePile(10);
        scn.DrainDSForcePileTo(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(supremacy));
    }

    /** Dark Side drains at this location; returns the Force that Light Side loses. */
    private int ForceLostToDrainAt(VirtualTableScenario scn, PhysicalCardImpl location) {
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(location);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void TheFirstOrderReignsLimitsForceDrainsAtSystemsToOneForce() {
        var scn = GetScenario();
        //test1: at a system with 2 Light Side icons only 1 Force is lost
        //test2: at a site all of it
        //test3: at a system all of it after flipping
        var jakku = scn.GetLSCard("jakku");
        var village = scn.GetLSCard("village");
        scn.StartGame();
        scn.MoveLocationToTable(jakku);
        scn.MoveLocationToTable(village, scn.gameState().getLocationPlacement(scn.game(), village, "Jakku", null).getFirst());
        scn.MoveCardsToLocation(jakku, scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(village, scn.GetDSCard("trooper1"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(1, ForceLostToDrainAt(scn, jakku)); //test1
        scn.LSPass();
        assertEquals(2, ForceLostToDrainAt(scn, village)); //test2
        Flip(scn, Phase.CONTROL);
        assertEquals(2, ForceLostToDrainAt(scn, jakku)); //test3
    }

    @Test
    public void TheFirstOrderReignsDoesNotLimitOpponentsForceDrainsAtSystems() {
        var scn = GetScenario();
        var crait = scn.GetDSCard("dqar"); // 2 Dark Side icons
        scn.StartGame();
        scn.MoveCardsToLocation(crait, scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(crait);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void TheResistanceIsDoomedDeploysNonUniqueTrooperOrFirstOrderVehicleFromLostPileOncePerTurn() {
        var scn = GetScenario();
        //test1: a non-unique trooper or [First Order] vehicle, not a unique trooper or another vehicle
        //test2: its cost is paid
        //test3: once per turn
        var objective = scn.GetDSCard("objective");
        var trooper = scn.GetDSCard("trooper1");
        scn.StartGame();
        scn.MoveCardsToTopOfDSLostPile(trooper, scn.GetDSCard("walker"), scn.GetDSCard("phasma"), scn.GetDSCard("bantha"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(objective, "Deploy card from Lost Pile"));
        Flip(scn, Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(objective, "Deploy card from Lost Pile");
        assertTrue(DSMayChoose(scn, trooper)); //test1
        assertTrue(DSMayChoose(scn, scn.GetDSCard("walker"))); //test1
        assertFalse(DSMayChoose(scn, scn.GetDSCard("phasma"))); //test1
        assertFalse(DSMayChoose(scn, scn.GetDSCard("bantha"))); //test1
        scn.DSChooseCard(trooper);
        scn.DSChooseCard(scn.GetDSCard("plateau"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("plateau"), trooper);
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, "Deploy card from Lost Pile")); //test3
    }

    private float ForceDrainAmount(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        float amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
        return amount;
    }

    @Test
    public void TheResistanceIsDoomedAddsToForceDrainsWithTwoFirstOrderCharactersWhileKyloOccupiesCrait() {
        var scn = GetScenario();
        //test1: +1 with two First Order characters, not with one
        //test2: not when Kylo is elsewhere
        var plateau = scn.GetDSCard("plateau");
        var walkway = scn.GetLSStartingLocation();
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(plateau, scn.GetDSCard("kylo"));
        scn.MoveCardsToLocation(walkway, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"));
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("phasma"), scn.GetDSFiller(1));
        Flip(scn, Phase.CONTROL);
        float walkwayIcons = scn.GetLSIconsOnLocation(walkway);
        assertEquals(1, ForceDrainAmount(scn, plateau), scn.epsilon); //test1
        assertEquals(walkwayIcons + 1, ForceDrainAmount(scn, walkway), scn.epsilon); //test1
        assertEquals(2, ForceDrainAmount(scn, cantina), scn.epsilon); //test1
        scn.MoveCardsToDSHand(scn.GetDSCard("kylo"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(walkwayIcons, ForceDrainAmount(scn, walkway), scn.epsilon); //test2
    }

    @Test
    public void TheResistanceIsDoomedStopsOpponentsForceDrainsWhereCharacterIsAloneWhileKyloControlsSaltPlateau() {
        var scn = GetScenario();
        //test1: not where a character is alone, or a permanent pilot
        //test2: allowed with two characters
        //test3: allowed when Kylo only occupies Salt Plateau
        var plateau = scn.GetDSCard("plateau");
        var walkway = scn.GetLSStartingLocation();
        var cantina = scn.GetDSCard("cantina");
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(kessel);
        Flip(scn, Phase.CONTROL);
        scn.MoveCardsToLocation(plateau, scn.GetDSCard("kylo"));
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("wedge"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(kessel, scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(walkway)); //test1
        assertFalse(scn.LSForceDrainAvailable(kessel)); //test1
        assertTrue(scn.LSForceDrainAvailable(cantina)); //test2
        scn.MoveCardsToLocation(plateau, scn.GetLSCard("solo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(walkway)); //test3
        assertTrue(scn.LSForceDrainAvailable(kessel)); //test3
    }

    /** Light Side plays Advance Preparation to retrieve 1 Force; returns how many cards leave its Lost Pile. */
    private int Retrieve(VirtualTableScenario scn, PhysicalCardImpl kylosLocation) {
        var preparation = scn.GetLSCard("preparation");
        scn.StartGame();
        Flip(scn, Phase.CONTROL);
        scn.MoveCardsToLocation(kylosLocation, scn.GetDSCard("kylo"));
        scn.MoveCardsToLSHand(preparation, scn.GetLSCard("clear"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(preparation);
        scn.LSChooseCard(scn.GetLSCard("clear"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("clear"));
        return lost - scn.GetLSLostPileCount();
    }

    @Test
    public void TheResistanceIsDoomedCancelsOpponentsForceRetrievalWhileKyloControlsSaltPlateau() {
        var scn = GetScenario();
        assertEquals(0, Retrieve(scn, scn.GetDSCard("plateau")));
    }

    @Test
    public void TheResistanceIsDoomedDoesNotCancelForceRetrievalWhileKyloIsElsewhere() {
        var scn = GetScenario();
        assertEquals(1, Retrieve(scn, scn.GetLSStartingLocation()));
    }

    /** Kylo loses a battle at the given location against these characters and is forfeited. */
    private void ForfeitKylo(VirtualTableScenario scn, PhysicalCardImpl location, String... rebels) {
        var kylo = scn.GetDSCard("kylo");
        scn.StartGame();
        Flip(scn, Phase.CONTROL);
        scn.MoveCardsToLocation(location, kylo);
        for (String rebel : rebels)
            scn.MoveCardsToLocation(location, scn.GetLSCard(rebel));
        scn.LSStartBattleAndSkipToWeaponsSegment(location);
        scn.PrepareLSDestiny(5);
        scn.SkipToPowerSegment();
        if (scn.LSDecisionAvailable("battle destiny?")) {
            scn.LSChooseYes();
            scn.PassAllResponses();
        }
        if (scn.DSDecisionAvailable("battle destiny?"))
            scn.DSChooseNo();
        for (int i = 0; i < 8 && !scn.AwaitingDSBattleDamagePayment(); ++i)
            scn.PassResponses();
        scn.DSChooseCard(kylo);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, kylo);
    }

    @Test
    public void TheResistanceIsDoomedIsPlacedOutOfPlayWhenKyloIsForfeitedAtSaltPlateauWithLuke() {
        var scn = GetScenario();
        ForfeitKylo(scn, scn.GetDSCard("plateau"), "luke", "ben", "wedge");
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("objective"));
    }

    @Test
    public void TheResistanceIsDoomedStaysWhenKyloIsForfeitedWithoutHanLeiaOrLuke() {
        var scn = GetScenario();
        ForfeitKylo(scn, scn.GetDSCard("plateau"), "ben", "wedge");
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("objective"));
    }

    @Test
    public void TheResistanceIsDoomedStaysWhenKyloIsForfeitedElsewhere() {
        var scn = GetScenario();
        ForfeitKylo(scn, scn.GetLSStartingLocation(), "luke", "ben", "wedge");
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("objective"));
    }
}
