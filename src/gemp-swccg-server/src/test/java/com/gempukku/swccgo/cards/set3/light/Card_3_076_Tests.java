package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_076_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mine", "3_76");
                    put("droid", "1_18");
                    put("carlson", "8_27");
                    put("speeder", "3_69");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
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
    public void InfantryMineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mine").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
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
    public void InfantryMineDeploysAtSameExteriorSiteAsYourMiningDroidOnly() {
        var scn = GetScenario();
        //test1: not at an exterior site without one, not at an interior site with one
        var mine = scn.GetLSCard("mine");
        var droid = scn.GetLSCard("droid");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, droid);
        scn.MoveCardsToLSHand(mine);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(mine)); //test1
    }

    @Test
    public void InfantryMineDeploysAtMarketplaceWithMiningDroidThere() {
        var scn = GetScenario();
        //test1: free
        var mine = scn.GetLSCard("mine");
        var droid = scn.GetLSCard("droid");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, droid);
        scn.MoveCardsToLSHand(mine);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(mine);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(site, mine));
        assertEquals(force, scn.GetLSForcePileCount()); //test1
    }

    /** Vader (defense value 6) deploys to the site with the mine; Light Side draws this destiny. */
    private void VaderDeploysToMine(VirtualTableScenario scn, int destiny) {
        var mine = scn.GetLSCard("mine");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(site, mine);
        scn.MoveCardsToDSHand(vader);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareLSDestiny(destiny);
        scn.DSDeployCardAndPassResponses(vader, site);
    }

    @Test
    public void InfantryMineExplodesWhenCharacterDeploysAndDestinyPlusTwoExceedsDefenseValue() {
        var scn = GetScenario();
        //test1: 5 + 2 against 6
        //test2: the mine is lost too
        var mine = scn.GetLSCard("mine");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        VaderDeploysToMine(scn, 5);
        assertInZone(Zone.LOST_PILE, vader, mine); //test1, test2
    }

    @Test
    public void InfantryMineIsLostWithoutEffectWhenDestinyPlusTwoOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        //test1: 4 + 2 against 6
        var mine = scn.GetLSCard("mine");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        VaderDeploysToMine(scn, 4);
        assertAtLocation(site, vader); //test1
        assertInZone(Zone.LOST_PILE, mine);
    }

    @Test
    public void InfantryMineExplodesWhenYourOwnCharacterMovesToSameSite() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var carlson = scn.GetLSCard("carlson");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.AttachCardsTo(site, mine);
        scn.MoveCardsToLocation(cantina, carlson);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(1);
        scn.LSMoveCard(carlson, site);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, carlson, mine);
    }

    @Test
    public void InfantryMineExplodesWhenCharacterMovesAcrossSameSite() {
        var scn = GetScenario();
        //test1: the mine is at the middle one of three neighbouring sites
        var mine = scn.GetLSCard("mine");
        var carlson = scn.GetLSCard("carlson");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");
        var plains = scn.GetDSCard("plains");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(plains);
        assertTrue(scn.IsAdjacentTo(perimeter, ridge)); //test1
        assertTrue(scn.IsAdjacentTo(ridge, plains));
        scn.AttachCardsTo(ridge, mine);
        scn.MoveCardsToLocation(perimeter, carlson);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(1);
        scn.LSMoveCard(carlson, plains);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, carlson, mine);
    }

    @Test
    public void InfantryMineIgnoresCharacterMovingAboardVehicle() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var carlson = scn.GetLSCard("carlson");
        var speeder = scn.GetLSCard("speeder");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.AttachCardsTo(ridge, mine);
        scn.MoveCardsToLocation(perimeter, speeder);
        scn.BoardAsPassenger(speeder, carlson);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(speeder, ridge);
        scn.PassAllResponses();
        assertAtLocation(ridge, speeder);
        assertTrue(scn.IsAttachedTo(ridge, mine));
        assertTrue(scn.IsAboard(speeder, carlson));
    }
}
