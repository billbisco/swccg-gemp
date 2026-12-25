package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_160_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("speeder", "1_149");
                }},
                new HashMap<>() {{
                    put("card", "3_160");
                    put("droid", "1_186");
                    put("mouse", "1_188");
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("plains", "3_148");
                    put("cantina", "1_290");
                }},
                15, 15,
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
        var card = scn.GetDSCard("card").getBlueprint();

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
    public void InfantryMineDeploysOnlyAtExteriorSiteWithYourMiningDroid() {
        var scn = GetScenario();
        //test1: not at the interior site with the droid
        //test2: not at an exterior site without it
        var mine = scn.GetDSCard("card");
        var droid = scn.GetDSCard("droid");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, droid);
        scn.MoveCardsToDSHand(mine);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(mine)); //test1, test2
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(site, droid);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(mine);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(site, mine));
    }

    /** Luke (defense value 4) deploys to the site with the mine; Dark Side draws this destiny. */
    private void LukeDeploysToMine(VirtualTableScenario scn, int destiny) {
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(site, scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        scn.PrepareDSDestiny(destiny);
        scn.LSDeployCardAndPassResponses(luke, site);
    }

    @Test
    public void InfantryMineMakesDeployingCharacterLostWhenDestinyPlusTwoExceedsDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        LukeDeploysToMine(scn, 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"), scn.GetDSCard("card"));
    }

    @Test
    public void InfantryMineIsLostWithoutEffectWhenDestinyPlusTwoEqualsDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        LukeDeploysToMine(scn, 2);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void InfantryMineExplodesWhenCharacterMovesAcrossSameSite() {
        var scn = GetScenario();
        //test1: the Mouse droid (landspeed 3) crosses the middle one of three neighbouring sites
        var mine = scn.GetDSCard("card");
        var mouse = scn.GetDSCard("mouse");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");
        var plains = scn.GetDSCard("plains");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(plains);
        assertTrue(scn.IsAdjacentTo(perimeter, ridge));
        assertTrue(scn.IsAdjacentTo(ridge, plains));
        scn.AttachCardsTo(ridge, mine);
        scn.MoveCardsToLocation(perimeter, mouse);
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareDSDestiny(5);
        scn.DSMoveCard(mouse, plains);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, mouse, mine); //test1
    }

    @Test
    public void InfantryMineIgnoresCharacterMovingAboardVehicle() {
        var scn = GetScenario();
        var mine = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.AttachCardsTo(ridge, mine);
        scn.MoveCardsToLocation(perimeter, speeder);
        scn.BoardAsPilot(speeder, luke);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(speeder, ridge);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(speeder, luke));
        assertTrue(scn.IsAttachedTo(ridge, mine));
    }
}
