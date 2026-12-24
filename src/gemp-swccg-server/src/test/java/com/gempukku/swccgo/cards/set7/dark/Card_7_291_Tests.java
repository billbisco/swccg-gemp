package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_291_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rennek", "6_35");
                    put("bespin", "5_76");
                    put("endor", "8_68");
                    put("yavin", "1_135");
                    put("hoth", "3_55");
                }},
                new HashMap<>() {{
                    put("street", "7_291");
                    put("bay", "7_289");
                    put("swamp", "7_292");
                    put("raithal", "4_164");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("dagobah", "4_158");
                    put("kashyyyk", "2_146");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SpaceportStreetStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("street").getBlueprint();

        assertEquals("Spaceport Street", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.SPECIAL_EDITION);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPACEPORT_SITE);
        }});
    }

    @Test
    public void SpaceportStreetHasOneDarkAndOneLightForceIcons() {
        var scn = GetScenario();
        var street = scn.GetDSCard("street");

        scn.StartGame();
        scn.MoveLocationToTable(street);
        assertEquals(1, scn.GetDSIconsOnLocation(street));
        assertEquals(1, scn.GetLSIconsOnLocation(street));
    }

    /** Puts the generic site on Raithal. */
    private void PutOnRaithal(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, "Raithal", null).getFirst());
    }

    @Test
    public void SpaceportStreetMayNotDeployToListedSystems() {
        var scn = GetScenario();
        //test1: Bespin, Dagobah, Endor, Hoth, Kashyyyk and Yavin 4
        //test2: Raithal is allowed
        var bespin = scn.GetLSCard("bespin");
        var endor = scn.GetLSCard("endor");
        var yavin = scn.GetLSCard("yavin");
        var hoth = scn.GetLSCard("hoth");
        var street = scn.GetDSCard("street");
        var raithal = scn.GetDSCard("raithal");
        var dagobah = scn.GetDSCard("dagobah");
        var kashyyyk = scn.GetDSCard("kashyyyk");

        scn.StartGame();
        for (var system : java.util.List.of(bespin, dagobah, endor, hoth, kashyyyk, yavin, raithal)) {
            scn.MoveLocationToTable(system);
        }
        for (var name : java.util.List.of("Bespin", "Dagobah", "Endor", "Hoth", "Kashyyyk", "Yavin 4")) {
            assertTrue(scn.gameState().getLocationPlacement(scn.game(), street, name, null).isEmpty()); //test1
        }
        assertFalse(scn.gameState().getLocationPlacement(scn.game(), street, "Raithal", null).isEmpty()); //test2
    }

    @Test
    public void SpaceportStreetSubtractsOneFromPowerOfRebelsHere() {
        var scn = GetScenario();
        //test1: a Rebel, not an alien and not the opponent's Imperial
        var luke = scn.GetLSCard("luke");
        var rennek = scn.GetLSCard("rennek");
        var street = scn.GetDSCard("street");
        var raithal = scn.GetDSCard("raithal");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        scn.MoveLocationToTable(raithal);
        PutOnRaithal(scn, street);
        scn.MoveCardsToLocation(street, luke, rennek, trooper1);
        assertEquals(2, scn.GetPower(luke)); //test1
        assertEquals(1, scn.GetPower(rennek));
        assertEquals(1, scn.GetPower(trooper1));
    }

    /** Spaceport Street, Spaceport Docking Bay and Swamp are on Raithal; it is Dark Side's move phase without Force. */
    private void SkipToMovePhaseWithoutForce(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("raithal"));
        PutOnRaithal(scn, scn.GetDSCard("street"));
        PutOnRaithal(scn, scn.GetDSCard("swamp"));
        PutOnRaithal(scn, scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("street"), scn.GetDSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("trooper2"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.MOVE);
    }

    @Test
    public void SpaceportStreetMovesYourCardsFreeFromHereToRelatedSpaceportSite() {
        var scn = GetScenario();
        var street = scn.GetDSCard("street");
        var bay = scn.GetDSCard("bay");
        var trooper1 = scn.GetDSCard("trooper1");

        SkipToMovePhaseWithoutForce(scn);
        scn.DSUseCardAction(street, "Move from here to related spaceport site");
        scn.DSChooseCard(street);
        scn.DSChooseCard(bay);
        scn.DSChooseCard(trooper1);
        scn.PassAllResponses();
        assertAtLocation(bay, trooper1);
    }

    @Test
    public void SpaceportStreetMovesYourCardsFreeFromRelatedSpaceportSiteToHere() {
        var scn = GetScenario();
        var street = scn.GetDSCard("street");
        var bay = scn.GetDSCard("bay");
        var trooper2 = scn.GetDSCard("trooper2");

        SkipToMovePhaseWithoutForce(scn);
        scn.DSUseCardAction(street, "Move from related spaceport site to here");
        scn.DSChooseCard(bay);
        scn.DSChooseCard(street);
        scn.DSChooseCard(trooper2);
        scn.PassAllResponses();
        assertAtLocation(street, trooper2);
    }

    @Test
    public void SpaceportStreetCannotMoveOutsideYourMovePhase() {
        var scn = GetScenario();
        var street = scn.GetDSCard("street");

        SkipToMovePhaseWithoutForce(scn);
        scn.DSPass();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(street));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(street));
    }
}
