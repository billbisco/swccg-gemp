package com.gempukku.swccgo.cards.set1115.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_012_Tests {
    private static final String REBEL = "Rebel / Rebel starship";
    private static final String ALIEN = "Alien / Independent starship";
    private static final String REPUBLIC = "Republic / Republic starship";
    private static final String GET_SYSTEM = "Deploy battleground system from Reserve Deck";
    private static final String GET_SITE = "Deploy Rebel Cell site from Reserve Deck";
    private static final String GET_CHARACTER = "Deploy character of ability 2 or 3 to a Rebel Cell site";
    private static final String TAKE_CARD = "Take any one card into hand";

    /** Starts with the named planet system and the named pair. */
    private static StartingSetup hiddenBase(String system, String pair) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", "1115_12");
                    put("yavin", "1_135");
                    put("clakdor", "2_60");
                    put("hoth", "3_55");
                    put("hls", "1115_22");
                    put("otherHls", "1240_102");
                    put("uncharted", "1115_33");
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.LSExpectDecision("Choose planet system to deploy");
                assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("yavin"), scn.GetLSCard("clakdor")));
                assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("hoth")));
                scn.LSChooseCard(scn.GetLSCard(system));
                scn.LSExpectDecision("Choose pair you may deploy");
                scn.LSChoose(pair);
            }
        };
    }

    private VirtualTableScenario GetScenario() {
        return GetScenario("yavin", REBEL);
    }

    private VirtualTableScenario GetScenario(String system, String pair) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("station", "1115_23");
                    put("perimeter", "1115_24");
                    put("corellia", "2_61");
                    put("ralltiir", "2_65");
                    put("luke", "1_19");
                    put("biggs", "1_3");
                    put("leia", "1_17");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("boshek", "1_4");
                    put("amedda", "12_15");
                    put("mace", "12_13");
                    put("falcon", "1_143");
                    put("skate", "1115_7");
                    put("xwing", "1_146");
                    put("awing", "9_62");
                    put("red1", "1_144");
                    put("speeder", "3_69");
                    put("artillery", "3_77");
                    put("incom", "7_66");
                    put("koensayr", "7_67");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("garindan", "1_177");
                    put("tie", "1_304");
                }},
                30, 30,
                hiddenBase(system, pair),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void placeAtYavin4(VirtualTableScenario scn, String site) {
        var card = scn.GetLSCard(site);
        scn.MoveLocationToTable(card, scn.gameState().getLocationPlacement(scn.game(), card, "Yavin 4", null).getFirst());
    }

    /** Leia, Biggs and a trooper occupy the three Rebel Cell sites, one each. */
    private VirtualTableScenario flippedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        placeAtYavin4(scn, "station");
        placeAtYavin4(scn, "perimeter");
        scn.MoveCardsToLocation(scn.GetLSCard("hls"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSCard("station"), scn.GetLSCard("biggs"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("trooper"));
        scn.DSActivateMaxForceAndPass();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    /** True if the shown card may be chosen (a Reserve Deck search shows every card, legal or not). */
    private boolean canSelect(VirtualTableScenario scn, PhysicalCardImpl card) {
        int index = scn.LSGetBPChoices().indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(scn.LSGetADParamAsList("selectable").get(index));
    }

    private void checkSide(VirtualTableScenario scn, SwccgCardBlueprint bp, String title, int destiny) {
        assertEquals(title, bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(destiny, bp.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    @Test
    public void HiddenBaseVStatsAndIconsMatchBothPrintedSides() {
        var scn = GetScenario();
        checkSide(scn, scn.GetLSCard("objective").getBlueprint(), "Hidden Base", 0);
        checkSide(scn, scn.GetLSCard("objective").getOtherSideBlueprint(), "Systems Will Slip Through Your Fingers", 7);
    }

    @Test
    public void HiddenBaseVDeploysPlanetSystemWithVirtualSet15HiddenLandingSiteAndUnchartedSettlements() {
        var scn = GetScenario();
        scn.StartGame();
        var hls = scn.GetLSCard("hls");
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("yavin"), hls);
        assertEquals("Yavin 4", hls.getPartOfSystem());
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("otherHls"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("objective"), scn.GetLSCard("uncharted")));
    }

    @Test
    public void HiddenBaseVMayStartWithNonBattlegroundPlanetSystem() {
        var scn = GetScenario("clakdor", REBEL);
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("clakdor"));
        assertEquals("Clak'dor VII", scn.GetLSCard("hls").getPartOfSystem());
    }

    private void checkPair(VirtualTableScenario scn, String... deployable) {
        var allowed = java.util.List.of(deployable);
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (String name : new String[]{"luke", "xwing", "boshek", "skate", "amedda"}) {
            assertEquals(allowed.contains(name), scn.LSDeployAvailable(scn.GetLSCard(name)));
        }
        // Jedi Masters, vehicles and cards without ability are never restricted
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("mace")));
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("speeder")));
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("falcon")));
    }

    private VirtualTableScenario withPairInHand(VirtualTableScenario scn) {
        for (String name : new String[]{"luke", "xwing", "boshek", "skate", "amedda", "mace", "speeder", "falcon"}) {
            scn.MoveCardsToLSHand(scn.GetLSCard(name));
        }
        scn.LSActivateForceCheat(15);
        return scn;
    }

    @Test
    public void HiddenBaseVRebelPairRestrictsOtherCardsWithAbility() {
        var scn = GetScenario("yavin", REBEL);
        scn.StartGame();
        checkPair(withPairInHand(scn), "luke", "xwing");
    }

    @Test
    public void HiddenBaseVAlienPairRestrictsOtherCardsWithAbility() {
        var scn = GetScenario("yavin", ALIEN);
        scn.StartGame();
        checkPair(withPairInHand(scn), "boshek", "skate");
    }

    @Test
    public void HiddenBaseVRepublicPairRestrictsOtherCardsWithAbility() {
        var scn = GetScenario("yavin", REPUBLIC);
        scn.StartGame();
        checkPair(withPairInHand(scn), "amedda");
    }

    @Test
    public void HiddenBaseVPairRestrictionLastsForRemainderOfGameAfterFlipping() {
        checkPair(withPairInHand(flippedScenario()), "luke", "xwing");
    }

    private void checkBattlegroundSystemDownload(VirtualTableScenario scn) {
        var objective = scn.GetLSCard("objective");
        var corellia = scn.GetLSCard("corellia");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(objective, GET_SYSTEM);
        assertTrue(canSelect(scn, corellia));
        assertFalse(canSelect(scn, scn.GetLSCard("clakdor")));
        assertFalse(canSelect(scn, scn.GetLSCard("station")));
        scn.LSChooseCard(corellia);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, corellia);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, GET_SYSTEM));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(objective, GET_SYSTEM));
    }

    @Test
    public void HiddenBaseVDeploysBattlegroundSystemOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        checkBattlegroundSystemDownload(scn);
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVStillDeploysBattlegroundSystemOncePerTurn() {
        checkBattlegroundSystemDownload(flippedScenario());
    }

    @Test
    public void HiddenBaseVDeploysRebelCellSiteInsteadOfCharacterThatTurn() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var station = scn.GetLSCard("station");
        scn.StartGame();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(objective, GET_CHARACTER));
        scn.LSUseCardAction(objective, GET_SITE);
        assertTrue(canSelect(scn, station));
        assertFalse(canSelect(scn, scn.GetLSCard("corellia")));
        scn.LSChooseCard(station);
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, station);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, GET_SITE));
        assertFalse(scn.LSCardActionAvailable(objective, GET_CHARACTER));
        assertTrue(scn.LSCardActionAvailable(objective, GET_SYSTEM));
    }

    @Test
    public void HiddenBaseVDeploysAbility2Or3CharacterToRebelCellSiteInsteadOfSiteThatTurn() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var hls = scn.GetLSCard("hls");
        var leia = scn.GetLSCard("leia");
        scn.StartGame();
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        // Neither the other ability-4 or ability-1 characters nor the aliens the pair forbids
        scn.MoveCardsToTopOfLSReserveDeck(leia, scn.GetLSCard("biggs"));
        scn.LSUseCardAction(objective, GET_CHARACTER);
        assertTrue(canSelect(scn, leia));
        assertTrue(canSelect(scn, scn.GetLSCard("biggs")));
        assertFalse(canSelect(scn, scn.GetLSCard("trooper")));
        assertFalse(canSelect(scn, scn.GetLSCard("luke")));
        assertFalse(canSelect(scn, scn.GetLSCard("boshek")));
        scn.LSChooseCard(leia);
        // The Hidden Landing Site is the only Rebel Cell site on table, so it is not offered as a choice
        scn.PassAllResponses();
        assertAtLocation(hls, leia);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, GET_SITE));
        assertFalse(scn.LSCardActionAvailable(objective, GET_CHARACTER));
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVDoesNotDeployRebelCellSitesOrCharacters() {
        var scn = flippedScenario();
        var objective = scn.GetLSCard("objective");
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(objective, GET_SITE));
        assertFalse(scn.LSCardActionAvailable(objective, GET_CHARACTER));
    }

    @Test
    public void HiddenBaseVDoesNotFlipWhileOccupyingOnlyTwoRebelCellSites() {
        var scn = GetScenario();
        scn.StartGame();
        placeAtYavin4(scn, "station");
        placeAtYavin4(scn, "perimeter");
        scn.MoveCardsToLocation(scn.GetLSCard("hls"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSCard("station"), scn.GetLSCard("biggs"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    private int lightDrainAt(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(location);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVAddsOneToYourForceDrainsAtBattlegroundSystems() {
        var scn = flippedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"));
        assertEquals(2, lightDrainAt(scn, scn.GetLSCard("yavin")));
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVDoesNotAddToYourForceDrainsAtSites() {
        var scn = flippedScenario();
        assertEquals(1, lightDrainAt(scn, scn.GetLSCard("perimeter")));
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVDoesNotAddToOpponentsForceDrains() {
        var scn = flippedScenario();
        var yavin = scn.GetLSCard("yavin");
        scn.MoveCardsToLocation(yavin, scn.GetDSCard("tie"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(yavin);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    private float immunity(VirtualTableScenario scn, String card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard(card));
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVGrantsImmunityAtRebelCellSitesAndBattlegroundSystems() {
        var scn = flippedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("hls"), scn.GetLSCard("luke"), scn.GetLSCard("artillery"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper2"));
        scn.SkipToPhase(Phase.DEPLOY);

        assertEquals(4, immunity(scn, "biggs"), scn.epsilon);
        assertEquals(4, immunity(scn, "trooper"), scn.epsilon);
        assertEquals(4, immunity(scn, "artillery"), scn.epsilon);
        assertEquals(4, immunity(scn, "xwing"), scn.epsilon);
        // Leia has her own immunity to attrition < 2
        assertEquals(4, immunity(scn, "leia"), scn.epsilon);
        // Luke is ability 4: only his own immunity to attrition < 3
        assertEquals(3, immunity(scn, "luke"), scn.epsilon);
        // Not a Rebel Cell site
        assertEquals(0, immunity(scn, "trooper2"), scn.epsilon);
    }

    @Test
    public void HiddenBaseVGrantsNoImmunityBeforeFlipping() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("hls"), scn.GetLSCard("biggs"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, immunity(scn, "biggs"), scn.epsilon);
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVMakesIncomAffectNonUniqueStarshipsInsteadOfT47s() {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetLSCard("hls"), scn.GetLSCard("incom"));
        placeAtYavin4(scn, "station");
        placeAtYavin4(scn, "perimeter");
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("awing"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("speeder"));
        // Printed Incom Corporation: T-47s but not A-wings
        assertEquals(3, scn.GetPower(scn.GetLSCard("awing")));
        assertEquals(4, scn.GetPower(scn.GetLSCard("speeder")));

        scn.MoveCardsToLocation(scn.GetLSCard("hls"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSCard("station"), scn.GetLSCard("biggs"));
        scn.DSActivateMaxForceAndPass();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("objective").isFlipped());
        assertEquals(4, scn.GetPower(scn.GetLSCard("awing")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("speeder")));
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVMakesKoensayrRetrieveAnyNonUniqueStarship() {
        var scn = flippedScenario();
        var ralltiir = scn.GetLSCard("ralltiir");
        var koensayr = scn.GetLSCard("koensayr");
        scn.MoveLocationToTable(ralltiir);
        scn.AttachCardsTo(ralltiir, koensayr);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("awing"), scn.GetLSCard("speeder"), scn.GetLSCard("red1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(koensayr, "Retrieve");
        scn.PassAllResponses();
        assertTrue(canSelect(scn, scn.GetLSCard("awing")));
        assertFalse(canSelect(scn, scn.GetLSCard("speeder")));
        assertFalse(canSelect(scn, scn.GetLSCard("red1")));
    }

    private boolean takeCardOffered(VirtualTableScenario scn) {
        return scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(scn.GetLSCard("objective"), TAKE_CARD);
    }

    /** Luke joins Leia at the Hidden Landing Site and Light Side battles the given character there. */
    private void battleAtHiddenLandingSite(VirtualTableScenario scn, String loser) {
        scn.MoveCardsToLocation(scn.GetLSCard("hls"), scn.GetLSCard("luke"), scn.GetDSCard(loser));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("hls"));
        scn.SkipToDamageSegment(false);
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVTakesAnyCardAfterWinningBattleAgainstImperial() {
        var scn = flippedScenario();
        var corellia = scn.GetLSCard("corellia");
        battleAtHiddenLandingSite(scn, "st1");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("objective"), TAKE_CARD));
        scn.LSUseCardAction(scn.GetLSCard("objective"), TAKE_CARD);
        scn.LSChooseCard(corellia);
        scn.PassAllResponses();
        assertInHand(corellia);
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVTakesCardAfterWinningBattleAgainstImperialStarship() {
        var scn = flippedScenario();
        var yavin = scn.GetLSCard("yavin");
        scn.MoveCardsToLocation(yavin, scn.GetLSCard("skate"), scn.GetDSCard("tie"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(yavin);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("objective"), TAKE_CARD));
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVDoesNotTakeCardAfterWinningBattleAgainstAlien() {
        var scn = flippedScenario();
        battleAtHiddenLandingSite(scn, "garindan");
        assertTrue(scn.LSWonBattle());
        assertFalse(takeCardOffered(scn));
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVDoesNotTakeCardAfterLosingBattleToImperial() {
        var scn = flippedScenario();
        // Vader and two stormtroopers (8) against Luke and Leia (6)
        scn.MoveCardsToLocation(scn.GetLSCard("hls"), scn.GetDSCard("st1"), scn.GetDSCard("st2"));
        battleAtHiddenLandingSite(scn, "vader");
        assertFalse(takeCardOffered(scn));
        scn.PassDamageSegmentActions();
        assertTrue(scn.AwaitingLSBattleDamagePayment());
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVTakesCardOnlyOncePerTurn() {
        var scn = flippedScenario();
        var perimeter = scn.GetLSCard("perimeter");
        scn.MoveCardsToLocation(perimeter, scn.GetLSCard("trooper2"), scn.GetLSCard("speeder"), scn.GetDSCard("st2"));
        battleAtHiddenLandingSite(scn, "st1");
        scn.LSUseCardAction(scn.GetLSCard("objective"), TAKE_CARD);
        scn.LSChooseCard(scn.GetLSCard("corellia"));
        scn.PassAllResponses();
        scn.PassDamageSegmentActions();
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("st1"));
        while (scn.AwaitingDSBattleDamagePayment()) {
            scn.DSPayBattleDamageFromReserveDeck();
        }
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSInitiateBattle(perimeter);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        assertFalse(takeCardOffered(scn));
    }

    @Test
    public void SystemsWillSlipThroughYourFingersVFlipsBackOnlyWhenOpponentControlsTwoRebelCellSites() {
        var scn = flippedScenario();
        var objective = scn.GetLSCard("objective");
        scn.MoveOutOfPlay(scn.GetLSCard("leia"));
        scn.MoveOutOfPlay(scn.GetLSCard("biggs"));
        scn.MoveCardsToLocation(scn.GetLSCard("hls"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());

        scn.MoveCardsToLocation(scn.GetLSCard("station"), scn.GetDSCard("st2"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(objective.isFlipped());
        assertEquals("Hidden Base", objective.getTitle());
    }
}
