package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_162_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "3_69");
                    put("xwing", "1_146");
                    put("kaadu", "14_61");
                    put("luke", "1_19");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("mine", "3_162");
                    put("miner", "1_186");
                    put("ridge", "3_149");
                    put("perimeter", "3_144");
                    put("plains", "3_148");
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
    public void VehicleMineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mine").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.AUTOMATED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MINE);
        }});
    }

    @Test
    public void VehicleMineDeploysAtSameExteriorSiteAsYourMiningDroid() {
        var scn = GetScenario();
        var mine = scn.GetDSCard("mine");
        var miner = scn.GetDSCard("miner");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), miner);
        scn.MoveCardsToDSHand(mine);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(mine);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), mine));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void VehicleMineCannotDeployAtInteriorSiteOrWithoutAMiningDroid() {
        var scn = GetScenario();
        //test1: mining droid at an interior site
        //test2: no mining droid on table
        var mine = scn.GetDSCard("mine");
        var miner = scn.GetDSCard("miner");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), miner);
        scn.MoveCardsToDSHand(mine);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(mine)); //test1
        scn.MoveCardToZone(scn.DS, miner, Zone.LOST_PILE);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(mine)); //test2
    }

    /** Light Side deploys the card to the mined Marketplace; Dark Side draws the destiny. */
    private void LSDeploysToMinedSite(VirtualTableScenario scn, PhysicalCardImpl card, int destiny) {
        var mine = scn.GetDSCard("mine");
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(site, mine);
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1));
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareDSDestiny(destiny);
        scn.LSDeployCardAndPassResponses(card, site);
    }

    @Test
    public void VehicleMineExplodesWhenVehicleDeploysAndTargetIsLostWhenDestinyPlusTwoExceedsDefenseValue() {
        var scn = GetScenario();
        //test1: 3 + 2 against maneuver 4
        var speeder = scn.GetLSCard("speeder");
        var mine = scn.GetDSCard("mine");

        scn.StartGame();
        LSDeploysToMinedSite(scn, speeder, 3);
        assertInZone(Zone.LOST_PILE, speeder, mine); //test1
    }

    @Test
    public void VehicleMineExplodesButTargetSurvivesWhenDestinyPlusTwoOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        //test1: 2 + 2 against maneuver 4
        //test2: Vehicle Mine is lost all the same
        var speeder = scn.GetLSCard("speeder");
        var mine = scn.GetDSCard("mine");

        scn.StartGame();
        LSDeploysToMinedSite(scn, speeder, 2);
        assertAtLocation(scn.GetDSStartingLocation(), speeder); //test1
        assertInZone(Zone.LOST_PILE, mine); //test2
    }

    @Test
    public void VehicleMineDoesNotExplodeForCreatureVehicle() {
        var scn = GetScenario();
        var kaadu = scn.GetLSCard("kaadu");
        var mine = scn.GetDSCard("mine");

        scn.StartGame();
        LSDeploysToMinedSite(scn, kaadu, 7);
        assertAtLocation(scn.GetDSStartingLocation(), kaadu);
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), mine));
    }

    @Test
    public void VehicleMineDoesNotExplodeForCharacter() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var mine = scn.GetDSCard("mine");

        scn.StartGame();
        LSDeploysToMinedSite(scn, luke, 7);
        assertAtLocation(scn.GetDSStartingLocation(), luke);
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), mine));
    }

    /** The X-wing lands at the mined Marketplace; Dark Side draws the destiny. */
    private void XwingLandsAtMinedSite(VirtualTableScenario scn, int destiny) {
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");
        var mine = scn.GetDSCard("mine");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(tatooine);
        scn.AttachCardsTo(site, mine);
        scn.MoveCardsToLocation(tatooine, xwing);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareDSDestiny(destiny);
        scn.LSUseCardAction(xwing, "Land");
        scn.LSChooseCard(site);
        scn.PassAllResponses();
    }

    @Test
    public void VehicleMineUsesFiveAsDefenseValueOfAStarfighter() {
        var scn = GetScenario();
        //test1: 3 + 2 against 5: the X-wing (maneuver 4) survives
        //test2: 4 + 2 against 5: it is lost
        var xwing = scn.GetLSCard("xwing");
        var mine = scn.GetDSCard("mine");

        var survives = GetScenario();
        survives.StartGame();
        XwingLandsAtMinedSite(survives, 3);
        assertAtLocation(survives.GetDSStartingLocation(), survives.GetLSCard("xwing")); //test1
        assertInZone(Zone.LOST_PILE, survives.GetDSCard("mine"));
        scn.StartGame();
        XwingLandsAtMinedSite(scn, 4);
        assertInZone(Zone.LOST_PILE, xwing, mine); //test2
    }

    @Test
    public void VehicleMineExplodesWhenVehicleMovesAcrossSameSite() {
        var scn = GetScenario();
        //test1: three neighbouring Hoth sites with the mine at the middle one
        //test2: the speeder moving from one end to the other is lost at the middle one
        var speeder = scn.GetLSCard("speeder");
        var mine = scn.GetDSCard("mine");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");
        var plains = scn.GetDSCard("plains");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(plains);
        assertTrue(scn.IsAdjacentTo(perimeter, ridge)); //test1
        assertTrue(scn.IsAdjacentTo(ridge, plains));
        assertFalse(scn.IsAdjacentTo(perimeter, plains));
        scn.AttachCardsTo(ridge, mine);
        scn.MoveCardsToLocation(perimeter, speeder);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareDSDestiny(7);
        scn.LSMoveCard(speeder, plains);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, speeder, mine); //test2
    }
}
