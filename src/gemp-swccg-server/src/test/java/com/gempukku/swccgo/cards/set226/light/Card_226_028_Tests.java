package com.gempukku.swccgo.cards.set226.light;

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

public class Card_226_028_Tests {
    /** The Objective and the cards it deploys and stacks at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "226_28"); // The Hidden Path
                put("village", "226_21"); // Mapuzo: Mining Village
                put("safehouse", "226_22"); // Mapuzo: Safehouse
                put("corridor", "226_23"); // Mapuzo: Underground Corridor
                put("fallenOrder", "226_14"); // Fallen Order
                put("kelleran", "226_18"); // Kelleran Beq
                put("quinlan", "226_26"); // Quinlan Vos
                put("obiExile", "226_24"); // Obi-Wan Kenobi, Jedi In Exile
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 10 && !scn.AwaitingDSActivatePhaseActions(); ++i) {
                if (scn.LSDecisionAvailable("On which side"))
                    scn.LSChoose("Left");
                else if (scn.LSDecisionAvailable("Choose cards to stack"))
                    scn.LSChooseCards(scn.GetLSCard("kelleran"), scn.GetLSCard("quinlan"), scn.GetLSCard("obiExile"));
                else if (scn.LSAnyDecisionsAvailable())
                    scn.LSPass();
            }
        }
    };

    private VirtualTableScenario GetScenario() {
        return GetScenario(OBJECTIVE);
    }

    private VirtualTableScenario GetScenario(StartingSetup lightSideStart) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hangar", "226_16"); // Jabiim: Starship Hangar
                    put("operations", "226_15"); // Jabiim: Path Operations Center
                    put("holocron", "216_31"); // Jedi Holocron
                    put("forest", "7_128"); // Swamp
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("anakin", "15_2"); // Anakin Skywalker, ability 4
                    put("luke", "1_19"); // Luke Skywalker
                    put("nabrun", "1_97"); // Nabrun Leids
                    put("resilience", "11_29"); // A Jedi's Resilience
                    put("lukesSaber", "9_90"); // Luke's Lightsaber
                }},
                new HashMap<>() {{
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith, ability 6
                    put("thrawn", "10_40"); // Grand Admiral Thrawn, ability 4
                    put("levitation", "5_160"); // Weapon Levitation
                    put("moseisley", "1_295"); // Tatooine: Mos Eisley
                }},
                20, 20,
                lightSideStart, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** Two Jedi survivors at Tatooine sites, so that the Objective flips at the first table change. */
    private void Flip(VirtualTableScenario scn) {
        var cantina = scn.GetLSCard("cantina");
        scn.MoveOutOfPlay(scn.GetLSCard("fallenOrder")); // it changes the cost, movement and game text of Jedi survivors
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("kelleran"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quinlan"));
    }

    /** Passes until Light Side's next turn; Dark Side pays the Force loss at the end of its turn from Reserve Deck. */
    private void SkipToLSTurn(VirtualTableScenario scn, Phase phase) {
        if (scn.GetCurrentPlayer().equals(scn.LS)) {
            scn.SkipToPhase(Phase.DRAW);
            scn.PassDrawActions();
            scn.PassAllResponses();
        }
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        if (scn.AwaitingDSForceLossPayment())
            scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        scn.SkipToPhase(phase);
    }

    /** May the pending Light Side choice from a card pile be made with this card? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void TheHiddenPathStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("The Hidden Path", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheHiddenPathDeploysThreeMapuzoSitesAndFallenOrder() {
        var scn = GetScenario();
        scn.StartGame();

        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("objective"), scn.GetLSCard("fallenOrder"));
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("village"), scn.GetLSCard("safehouse"), scn.GetLSCard("corridor"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void TheHiddenPathForbidsGenericLocationsAnakinAndJediOnEitherSide() {
        var scn = GetScenario();
        //test1: generic locations, Anakin and Jedi who are no Jedi survivors may not be deployed; other cards may
        //test2: Jedi survivors may be deployed
        //test3: the same holds after flipping

        var forest = scn.GetLSCard("forest");
        var anakin = scn.GetLSCard("anakin");
        var obiwan = scn.GetLSCard("obiwan");
        var luke = scn.GetLSCard("luke");
        var hangar = scn.GetLSCard("hangar");

        scn.StartGame();
        scn.MoveCardsToHand(forest, anakin, obiwan, luke, hangar, scn.GetLSCard("obiExile"));
        SkipToLSTurn(scn, Phase.CONTROL);
        scn.EnsureLSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(forest)); //test1
        assertFalse(scn.LSDeployAvailable(anakin)); //test1
        assertFalse(scn.LSDeployAvailable(obiwan)); //test1
        assertTrue(scn.LSDeployAvailable(luke)); //test1
        assertTrue(scn.LSDeployAvailable(hangar)); //test1
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("obiExile"))); //test2

        Flip(scn);
        SkipToLSTurn(scn, Phase.CONTROL);
        scn.EnsureLSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        assertFalse(scn.LSDeployAvailable(forest)); //test3
        assertFalse(scn.LSDeployAvailable(anakin)); //test3
        assertFalse(scn.LSDeployAvailable(obiwan)); //test3
        assertTrue(scn.LSDeployAvailable(luke)); //test3
    }

    @Test
    public void TheHiddenPathForbidsNabrunLeidsOnlyWhileFrontSideUp() {
        var scn = GetScenario();
        var nabrun = scn.GetLSCard("nabrun");

        scn.StartGame();
        scn.MoveCardsToHand(nabrun);
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetLSCard("luke"));
        SkipToLSTurn(scn, Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardPlayAvailable(nabrun));

        Flip(scn);
        SkipToLSTurn(scn, Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        assertTrue(scn.LSCardPlayAvailable(nabrun));
    }

    @Test
    public void TheHiddenPathDeploysJabiimLocationOncePerTurnOnEitherSide() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        SkipToLSTurn(scn, Phase.DEPLOY);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("hangar"), scn.GetLSCard("operations"), scn.GetLSCard("cantina"));
        scn.LSUseCardAction(objective, "Deploy a Jabiim location");
        assertTrue(LSMayChoose(scn, scn.GetLSCard("hangar")));
        assertTrue(LSMayChoose(scn, scn.GetLSCard("operations")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("cantina")));
        scn.LSChooseCard(scn.GetLSCard("hangar"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("hangar"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective, "Deploy a Jabiim location"));

        Flip(scn);
        SkipToLSTurn(scn, Phase.DEPLOY);
        assertTrue(objective.isFlipped());
        assertTrue(scn.LSCardActionAvailable(objective, "Deploy a Jabiim location"));
    }

    @Test
    public void TheHiddenPathDeploysHolocronOncePerTurn() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var holocron = scn.GetLSCard("holocron");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetLSCard("quinlan"));
        SkipToLSTurn(scn, Phase.DEPLOY);
        scn.MoveCardsToBottomOfLSReserveDeck(holocron);
        scn.LSUseCardAction(objective, "Deploy a holocron");
        scn.LSChooseCard(holocron);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("quinlan"), holocron));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective, "Deploy a holocron"));
    }

    @Test
    public void GatherAlliesAndTrainDoesNotDeployHolocron() {
        var scn = GetScenario();
        scn.StartGame();
        Flip(scn);
        SkipToLSTurn(scn, Phase.CONTROL);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("holocron"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("objective"), "Deploy a holocron"));
    }

    @Test
    public void TheHiddenPathReducesYourForceDrainsAtMapuzoSitesOnlyWhileFrontSideUp() {
        var scn = GetScenario();
        //test1: your Force drain at a Mapuzo site is -1; elsewhere it is not
        //test2: opponent's Force drain at a Mapuzo site is not reduced
        //test3: not after flipping

        var village = scn.GetLSCard("village");
        var trooper = scn.GetLSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("moseisley"));
        scn.MoveCardsToLocation(village, trooper);
        scn.MoveCardsToLocation(scn.GetDSCard("moseisley"), scn.GetLSFiller(2));
        SkipToLSTurn(scn, Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("moseisley"));
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal()); //test1
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSForceDrainAt(village);
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment()); //test1: 1 Dark Side icon - 1
        scn.PassAllResponses();

        scn.MoveCardsToLSHand(trooper);
        scn.MoveCardsToLocation(village, scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(village);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal()); //test2
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();

        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.MoveCardsToLocation(village, trooper);
        Flip(scn);
        SkipToLSTurn(scn, Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        scn.LSForceDrainAt(village);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(1, scn.GetForceDrainTotal()); //test3
    }

    /** Dark Side battles Luke, armed with his lightsaber; may Weapon Levitation be played for its 'steal' text? */
    private boolean MayStealWeapon(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("levitation"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("lukesSaber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("BATTLE_INITIATED");
        scn.LSPass();
        return scn.DSCardPlayAvailable(scn.GetDSCard("levitation"));
    }

    @Test
    public void TheHiddenPathStopsWeaponLevitationFromStealing() {
        assertFalse(MayStealWeapon(GetScenario()));
        assertTrue(MayStealWeapon(GetScenario(StartingSetup.DefaultLSGroundLocation)));
    }

    private float DeployCost(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card);
    }

    @Test
    public void GatherAlliesAndTrainMakesJediSurvivorsDeployForOneLess() {
        var scn = GetScenario();
        var survivor = scn.GetLSCard("obiExile");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveOutOfPlay(scn.GetLSCard("fallenOrder")); // it makes Jedi survivors deploy = 3
        scn.MoveCardsToHand(survivor, luke);
        assertEquals(8, DeployCost(scn, survivor), scn.epsilon);
        Flip(scn);
        SkipToLSTurn(scn, Phase.DEPLOY);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        assertEquals(7, DeployCost(scn, survivor), scn.epsilon);
        assertEquals(luke.getBlueprint().getDeployCost(), DeployCost(scn, luke), scn.epsilon);
    }

    @Test
    public void TheHiddenPathFlipsAndFlipsBackWithJediAtTwoNonMapuzoSites() {
        var scn = GetScenario();
        //test1: one non-Mapuzo site and one Mapuzo site are not enough
        //test2: two non-Mapuzo sites occupied by others than Jedi are not enough
        //test3: Jedi at two non-Mapuzo sites
        //test4: flips back with only one

        var objective = scn.GetLSCard("objective");
        var cantina = scn.GetLSCard("cantina");
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveOutOfPlay(scn.GetLSCard("fallenOrder"));
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("kelleran"));
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetLSCard("quinlan"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(objective.isFlipped()); //test1
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(objective.isFlipped()); //test2
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("quinlan"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(objective.isFlipped()); //test3
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetLSCard("quinlan"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(objective.isFlipped()); //test4
    }

    @Test
    public void GatherAlliesAndTrainPlacesYourHolocronInUsedPileWhenAboutToLeaveTable() {
        var scn = GetScenario();
        var holocron = scn.GetLSCard("holocron");
        var kelleran = scn.GetLSCard("kelleran");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        Flip(scn);
        scn.AttachCardsTo(kelleran, holocron);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("vader"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(cantina);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.DSChooseNo();
        scn.PassAllResponsesUntil("battle destiny?");
        scn.LSChooseNo();
        for (int i = 0; i < 6 && !scn.AwaitingLSBattleDamagePayment(); ++i)
            scn.PassResponses();
        scn.LSChooseCard(kelleran);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, kelleran);
        assertInZone(Zone.USED_PILE, holocron);
    }

    /** Dark Side's battle destiny draw of 5 at the Cantina against Kelleran Beq, with these characters. */
    private int TotalBattleDestinyWith(VirtualTableScenario scn, boolean flipped, PhysicalCardImpl... characters) {
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        Flip(scn);
        if (!flipped)
            scn.MoveCardsToHand(scn.GetLSCard("quinlan"));
        scn.MoveCardsToLocation(cantina, characters);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(cantina);
        scn.PassAllResponses();
        assertEquals(flipped, scn.GetLSCard("objective").isFlipped());
        scn.PrepareDSDestiny(5);
        scn.SkipToDamageSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void GatherAlliesAndTrainReducesOpponentsBattleDestinyWithAbilityOverFour() {
        var scn = GetScenario();
        assertEquals(4, TotalBattleDestinyWith(scn, true, scn.GetDSCard("vader")));
    }

    @Test
    public void GatherAlliesAndTrainDoesNotReduceBattleDestinyWithoutAbilityOverFour() {
        var scn = GetScenario();
        assertEquals(5, TotalBattleDestinyWith(scn, true, scn.GetDSCard("thrawn")));
    }

    @Test
    public void TheHiddenPathDoesNotReduceBattleDestinyWhileFrontSideUp() {
        var scn = GetScenario();
        assertEquals(5, TotalBattleDestinyWith(scn, false, scn.GetDSCard("vader")));
    }

    @Test
    public void GatherAlliesAndTrainDoesNotReduceYourOwnBattleDestiny() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(cantina);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.SkipToDamageSegment(true);
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    @Test
    public void GatherAlliesAndTrainRelocatesJediBetweenJabiimAndBattlegroundSiteForTwoForce() {
        var scn = GetScenario();
        //test1: from a battleground site only to a Jabiim site
        //test2: costs 2 Force
        //test3: once per move phase
        //test4: as a regular move
        //test5: and back in a later turn
        var objective = scn.GetLSCard("objective");
        var hangar = scn.GetLSCard("hangar");
        var kelleran = scn.GetLSCard("kelleran");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveOutOfPlay(scn.GetLSCard("fallenOrder")); // it makes Jedi survivors move for free
        Flip(scn);
        scn.MoveLocationToTable(hangar);
        scn.MoveLocationToTable(scn.GetLSCard("operations"), scn.gameState().getLocationPlacement(scn.game(), scn.GetLSCard("operations"), "Jabiim", null).getFirst());
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        SkipToLSTurn(scn, Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(objective, "Relocate"));
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureLSForcePile(5);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(objective, "Relocate");
        assertTrue(scn.LSHasCardChoicesAvailable(kelleran, scn.GetLSCard("quinlan")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(kelleran);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation())); //test1
        scn.LSChooseCard(hangar);
        scn.PassAllResponses();
        assertAtLocation(hangar, kelleran); //test1
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective, "Relocate")); //test3
        assertFalse(scn.LSMoveAvailable(kelleran)); //test4

        SkipToLSTurn(scn, Phase.MOVE);
        assertTrue(objective.isFlipped());
        scn.EnsureLSForcePile(5);
        scn.LSUseCardAction(objective, "Relocate");
        scn.LSChooseCard(kelleran);
        assertTrue(scn.LSHasCardChoicesAvailable(cantina, scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("corridor")));
        scn.LSChooseCard(cantina);
        scn.PassAllResponses();
        assertAtLocation(cantina, kelleran); //test5
    }

    @Test
    public void GatherAlliesAndTrainRelocationNeedsTwoForceAndIsYourOption() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        scn.StartGame();
        Flip(scn);
        scn.MoveLocationToTable(scn.GetLSCard("hangar"));
        SkipToLSTurn(scn, Phase.BATTLE);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSCardActionAvailable(objective, "Relocate"));
        SkipToLSTurn(scn, Phase.BATTLE);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(objective, "Relocate"));
    }

    @Test
    public void GatherAlliesAndTrainMakesOpponentLoseOneForceAtEndOfTheirTurnOnly() {
        var scn = GetScenario();
        //test1: at the end of opponent's turn opponent loses 1 Force
        //test2: not at the end of your turn
        scn.StartGame();
        Flip(scn);
        scn.SkipToPhase(Phase.DRAW);
        int lost = scn.GetDSLostPileCount();
        scn.PassDrawActions();
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetDSLostPileCount()); //test1
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(lost + 1, scn.GetDSLostPileCount()); //test2
    }

    @Test
    public void GatherAlliesAndTrainDoesNotMakeOpponentLoseForceWithOneBattlegroundSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveOutOfPlay(scn.GetLSCard("fallenOrder"));
        scn.MoveLocationToTable(scn.GetLSCard("operations")); // no Dark Side icon: no battleground
        scn.MoveCardsToLocation(scn.GetLSCard("operations"), scn.GetLSCard("quinlan"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("kelleran"));
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        int lost = scn.GetDSLostPileCount();
        SkipToLSTurn(scn, Phase.CONTROL);
        assertEquals(lost, scn.GetDSLostPileCount());
    }
}
