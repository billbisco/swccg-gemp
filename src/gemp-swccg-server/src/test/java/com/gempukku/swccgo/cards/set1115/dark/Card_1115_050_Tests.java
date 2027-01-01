package com.gempukku.swccgo.cards.set1115.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_050_Tests {
    private static final String DOWNLOAD = "Deploy Tatooine battleground site from Reserve Deck";
    private static final String PEEK = "Peek at top cards of Reserve Deck";

    /** Tatooine, Devastator and the only battleground sites in the deck: Mos Eisley, Jundland Wastes and (illegal) Jabba's Palace. */
    private static final StartingSetup ObjectiveSetup = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("entanglements", "1115_50");
                put("tatooine", "1_289");
                put("devastator", "1_301");
                put("moseisley", "1_295");
                put("jundland", "1_293");
                put("jp", "6_171");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("moseisley"), scn.GetDSCard("jundland")));
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("jp")));
            scn.DSChooseCard(scn.GetDSCard("moseisley"));
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("farm", "1_294");
                    put("dantooine", "1_282");
                    put("garindan", "1_177");
                    put("slave", "109_8");
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("st3", "1_194");
                    put("st4", "1_194");
                    put("dewback", "7_312");
                    put("occupation", "7_244");
                    put("troubleV", "1102_41");
                    put("trouble", "1_256");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                ObjectiveSetup,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Dark Side controls Mos Eisley, Jundland Wastes and the Lars farm with one stormtrooper each. */
    private VirtualTableScenario flippedScenario() {
        return flippedScenario(false);
    }

    private VirtualTableScenario flippedScenario(boolean withTatooineOccupation) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        scn.MoveLocationToTable(scn.GetDSCard("farm"));
        scn.MoveCardsToLocation(scn.GetDSCard("moseisley"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), scn.GetDSCard("st2"));
        scn.MoveCardsToLocation(scn.GetDSCard("farm"), scn.GetDSCard("st3"));
        if (withTatooineOccupation) {
            scn.AttachCardsTo(scn.GetDSCard("tatooine"), scn.GetDSCard("occupation"));
        }
        scn.DSActivateMaxForceAndPass();
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("entanglements").isFlipped());
        return scn;
    }

    /** True if the shown card may be chosen (a Reserve Deck search shows every card, legal or not). */
    private boolean canSelect(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetBPChoices();
        var selectable = scn.DSGetADParamAsList("selectable");
        int index = shown.indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(selectable.get(index));
    }

    private void checkSide(VirtualTableScenario scn, com.gempukku.swccgo.game.SwccgCardBlueprint bp, String title, int destiny) {
        assertEquals(title, bp.getTitle());
        assertFalse(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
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
    public void ImperialEntanglementsVStatsAndIconsMatchBothPrintedSides() {
        var scn = GetScenario();
        checkSide(scn, scn.GetDSCard("entanglements").getBlueprint(), "Imperial Entanglements", 0);
        checkSide(scn, scn.GetDSCard("entanglements").getOtherSideBlueprint(), "No One To Stop Us This Time", 7);
    }

    @Test
    public void ImperialEntanglementsVDeploysTatooineDevastatorThereAndChosenNonJabbasPalaceBattlegroundSite() {
        var scn = GetScenario();
        scn.StartGame();

        assertInZone(Zone.LOCATIONS, scn.GetDSCard("tatooine"), scn.GetDSCard("moseisley"));
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("devastator"));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("jundland"), scn.GetDSCard("jp"));
        assertFalse(scn.GetDSCard("entanglements").isFlipped());
        assertTrue(scn.AwaitingDSActivatePhaseActions());
    }

    private void checkDeploymentRestrictions(VirtualTableScenario scn) {
        var dantooine = scn.GetDSCard("dantooine");
        var garindan = scn.GetDSCard("garindan");
        var slave = scn.GetDSCard("slave");
        var jp = scn.GetDSCard("jp");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToDSHand(dantooine, garindan, slave, jp, vader);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);

        assertFalse(scn.DSCardPlayAvailable(dantooine));
        assertFalse(scn.DSCardPlayAvailable(garindan));
        assertFalse(scn.DSCardPlayAvailable(slave));
        assertFalse(scn.DSCardPlayAvailable(jp));
        assertTrue(scn.DSCardPlayAvailable(vader));
    }

    @Test
    public void ImperialEntanglementsVPreventsSystemsNonImperialsAndJabbasPalaceSites() {
        var scn = GetScenario();
        scn.StartGame();
        checkDeploymentRestrictions(scn);
    }

    @Test
    public void ImperialEntanglementsVDeploymentRestrictionsLastForRemainderOfGameAfterFlipping() {
        checkDeploymentRestrictions(flippedScenario());
    }

    @Test
    public void ImperialEntanglementsVDeploysTatooineBattlegroundSiteFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("entanglements");
        var jundland = scn.GetDSCard("jundland");
        scn.StartGame();
        scn.SkipToPhase(Phase.DEPLOY);

        assertTrue(scn.DSCardActionAvailable(objective, DOWNLOAD));
        scn.DSUseCardAction(objective, DOWNLOAD);
        assertTrue(canSelect(scn, jundland));
        assertTrue(canSelect(scn, scn.GetDSCard("farm")));
        assertFalse(canSelect(scn, scn.GetDSCard("jp")));
        assertFalse(canSelect(scn, scn.GetDSCard("dantooine")));
        scn.DSChooseCard(jundland);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, jundland);

        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, DOWNLOAD));

        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(objective, DOWNLOAD));
    }

    @Test
    public void NoOneToStopUsThisTimeVDoesNotDeploySites() {
        var scn = flippedScenario();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("entanglements"), DOWNLOAD));
    }

    /** Dark Side occupies two Tatooine battleground sites and drains at Tatooine; returns Force lost by Light Side to each. */
    private int[] forceLostToOccupationAndDrain(VirtualTableScenario scn) {
        var occupation = scn.GetDSCard("occupation");
        var tatooine = scn.GetDSCard("tatooine");
        scn.SkipToPhase(Phase.CONTROL);

        int before = scn.GetLSLostPileCount();
        scn.DSUseCardAction(occupation, "Make opponent lose");
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        int afterOccupation = scn.GetLSLostPileCount();
        scn.LSPass();
        assertTrue(scn.DSForceDrainAvailable(tatooine));
        scn.DSForceDrainAt(tatooine);
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return new int[]{afterOccupation - before, scn.GetLSLostPileCount() - afterOccupation};
    }

    @Test
    public void ImperialEntanglementsVOpponentLosesNoForceToTatooineOccupationOrDrainAtTatooineSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        scn.MoveCardsToLocation(scn.GetDSCard("moseisley"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), scn.GetDSCard("st2"));
        scn.AttachCardsTo(scn.GetDSCard("tatooine"), scn.GetDSCard("occupation"));
        int[] lost = forceLostToOccupationAndDrain(scn);
        assertFalse(scn.GetDSCard("entanglements").isFlipped());
        assertEquals(0, lost[0]);
        assertEquals(0, lost[1]);
    }

    @Test
    public void ImperialEntanglementsVStillLetsDrainsAtTatooineSitesHurtOpponent() {
        var scn = GetScenario();
        var moseisley = scn.GetDSCard("moseisley");
        scn.StartGame();
        scn.MoveCardsToLocation(moseisley, scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(moseisley);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void NoOneToStopUsThisTimeVOpponentLosesForceToTatooineOccupationAndDrainAtTatooineSystem() {
        int[] lost = forceLostToOccupationAndDrain(flippedScenario(true));
        assertEquals(3, lost[0]);
        assertTrue(lost[1] > 0);
    }

    @Test
    public void ImperialEntanglementsVDoesNotFlipWithOnlyTwoTatooineSitesControlled() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        scn.MoveLocationToTable(scn.GetDSCard("farm"));
        scn.MoveCardsToLocation(scn.GetDSCard("moseisley"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), scn.GetDSCard("st2"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetDSCard("entanglements").isFlipped());
    }

    private int darkBattleDestinies(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void NoOneToStopUsThisTimeVAddsOneBattleDestinyWhereTrooperRidesDewback() {
        var scn = flippedScenario();
        var moseisley = scn.GetDSCard("moseisley");
        scn.MoveCardsToLocation(moseisley, scn.GetDSCard("dewback"), scn.GetLSCard("luke"));
        scn.BoardAsPassenger(scn.GetDSCard("dewback"), scn.GetDSCard("st1"));
        assertEquals(1, darkBattleDestinies(scn, moseisley));
    }

    @Test
    public void NoOneToStopUsThisTimeVAddsNoBattleDestinyWhereTrooperStandsBesideDewback() {
        var scn = flippedScenario();
        var moseisley = scn.GetDSCard("moseisley");
        scn.MoveCardsToLocation(moseisley, scn.GetDSCard("dewback"), scn.GetLSCard("luke"));
        assertEquals(0, darkBattleDestinies(scn, moseisley));
    }

    @Test
    public void NoOneToStopUsThisTimeVAddsNoBattleDestinyAtAnotherSite() {
        var scn = flippedScenario();
        var moseisley = scn.GetDSCard("moseisley");
        scn.MoveCardsToLocation(moseisley, scn.GetDSCard("dewback"));
        scn.BoardAsPassenger(scn.GetDSCard("dewback"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), scn.GetLSCard("luke"));
        assertEquals(0, darkBattleDestinies(scn, scn.GetDSCard("jundland")));
    }

    @Test
    public void ImperialEntanglementsVAddsNoBattleDestinyForRiddenDewback() {
        var scn = GetScenario();
        var moseisley = scn.GetDSCard("moseisley");
        scn.StartGame();
        scn.MoveCardsToLocation(moseisley, scn.GetDSCard("dewback"), scn.GetDSCard("st1"), scn.GetLSCard("luke"));
        scn.BoardAsPassenger(scn.GetDSCard("dewback"), scn.GetDSCard("st1"));
        assertEquals(0, darkBattleDestinies(scn, moseisley));
    }

    private boolean localTroubleOffered(VirtualTableScenario scn, String localTrouble) {
        scn.MoveCardsToLocation(scn.GetDSCard("moseisley"), scn.GetDSCard("st1"), scn.GetDSCard("st4"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard(localTrouble));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        return scn.DSCardPlayAvailable(scn.GetDSCard(localTrouble));
    }

    @Test
    public void NoOneToStopUsThisTimeVLetsVirtualSet2LocalTroublePlayAtExteriorTatooineSite() {
        assertTrue(localTroubleOffered(flippedScenario(), "troubleV"));
    }

    @Test
    public void NoOneToStopUsThisTimeVDoesNotLetOtherLocalTroublePlayAtExteriorTatooineSite() {
        assertFalse(localTroubleOffered(flippedScenario(), "trouble"));
    }

    @Test
    public void ImperialEntanglementsVDoesNotLetVirtualSet2LocalTroublePlayAtExteriorTatooineSite() {
        var scn = GetScenario();
        scn.StartGame();
        assertFalse(localTroubleOffered(scn, "troubleV"));
    }

    @Test
    public void NoOneToStopUsThisTimeVPeeksAtOneCardPerTatooineLocationOccupiedAndTakesOne() {
        var scn = flippedScenario();
        var objective = scn.GetDSCard("entanglements");
        var fourth = scn.GetDSCard("garindan");
        var fifth = scn.GetDSCard("slave");
        scn.SkipToPhase(Phase.CONTROL);
        // Tatooine, Mos Eisley, Jundland Wastes and the farm are occupied, so X = 4
        scn.MoveCardsToTopOfDSReserveDeck(fifth, fourth, scn.GetDSCard("dantooine"), scn.GetDSCard("dewback"), scn.GetDSCard("vader"));

        scn.DSUseCardAction(objective, PEEK);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("vader"), scn.GetDSCard("dewback"), scn.GetDSCard("dantooine"), fourth));
        assertTrue(scn.DSHasCardChoiceNotAvailable(fifth));
        scn.DSChooseCard(fourth);
        scn.PassAllResponses();

        assertInHand(fourth);
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("vader"), scn.GetDSCard("dewback"), scn.GetDSCard("dantooine"), fifth);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, PEEK));
    }

    @Test
    public void NoOneToStopUsThisTimeVDoesNotPeekOutsideYourControlPhase() {
        var scn = flippedScenario();
        var objective = scn.GetDSCard("entanglements");
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(objective, PEEK));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, PEEK));
    }

    @Test
    public void NoOneToStopUsThisTimeVMakesOnlyOpponentsCharactersUseOneMoreForceToMoveFromTatooineSites() {
        var scn = flippedScenario();
        var luke = scn.GetLSCard("luke");
        var moseisley = scn.GetDSCard("moseisley");
        var jundland = scn.GetDSCard("jundland");
        var st1 = scn.GetDSCard("st1");
        scn.MoveCardsToLocation(moseisley, luke);

        scn.SkipToPhase(Phase.MOVE);
        int darkForce = scn.GetDSForcePileCount();
        scn.DSMoveCard(st1, jundland);
        scn.PassAllResponses();
        assertAtLocation(jundland, st1);
        assertEquals(darkForce - 1, scn.GetDSForcePileCount());

        scn.SkipToLSTurn(Phase.MOVE);
        int lightForce = scn.GetLSForcePileCount();
        scn.LSMoveCard(luke, jundland);
        scn.PassAllResponses();
        assertAtLocation(jundland, luke);
        assertEquals(lightForce - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void NoOneToStopUsThisTimeVFlipsBackOnlyWhenOpponentControlsMoreTatooineSites() {
        var scn = flippedScenario();
        var objective = scn.GetDSCard("entanglements");
        // 1 each: no flip
        scn.MoveOutOfPlay(scn.GetDSCard("st2"));
        scn.MoveOutOfPlay(scn.GetDSCard("st3"));
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(objective.isFlipped());

        // 2 to 1: flips
        scn.MoveCardsToLocation(scn.GetDSCard("farm"), scn.GetLSCard("rebel"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(objective.isFlipped());
        assertEquals("Imperial Entanglements", objective.getTitle());
    }
}
