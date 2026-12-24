package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Ord Mantell Operative */
public class Card_7_193_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("ordMantellOperative", "7_193");
                    put("mantell", "3_151"); // Ord Mantell
                    put("street", "7_291"); // Spaceport Street
                    put("city", "7_288"); // Spaceport City
                    put("fett", "5_91"); // Boba Fett
                    put("tatooine", "1_289"); // Tatooine
                    put("cantina", "1_290"); // Cantina
                    put("storm", "1_194"); // Stormtrooper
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
    public void OrdMantellOperativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ordMantellOperative").getBlueprint();
        
        assertEquals("Ord Mantell Operative", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.AQUALISH, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.OPERATIVE);
        }});
    }

    /** Spaceport Street is on Ord Mantell. */
    private void SetUpOrdMantell(VirtualTableScenario scn) {
        var mantell = scn.GetDSCard("mantell");
        var street = scn.GetDSCard("street");
        scn.MoveLocationToTable(mantell);
        scn.MoveCardsToDSHand(street);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployLocation(street);
        scn.DSChooseCard(mantell);
        scn.PassAllResponses();
    }

    @Test
    public void OrdMantellOperativePowerPlusOneAtAnOrdMantellSiteOrPlusTwoWithYourBountyHunterOnOrdMantell() {
        var scn = GetScenario();
        var ordMantellOperative = scn.GetDSCard("ordMantellOperative");
        var street = scn.GetDSCard("street");
        var fett = scn.GetDSCard("fett");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        SetUpOrdMantell(scn);
        scn.MoveCardsToLocation(dstart, ordMantellOperative);
        assertEquals(1, scn.GetPower(ordMantellOperative));
        scn.MoveCardsToLocation(street, ordMantellOperative);
        assertEquals(1 + 1, scn.GetPower(ordMantellOperative));
        scn.MoveCardsToLocation(street, fett);
        assertEquals(1 + 2, scn.GetPower(ordMantellOperative));
        scn.MoveCardsToLocation(dstart, fett);
        assertEquals(1 + 1, scn.GetPower(ordMantellOperative));
    }

    @Test
    public void OrdMantellOperativeAddsOneToYourForceDrainsAtSameOrdMantellSite() {
        var scn = GetScenario();
        var ordMantellOperative = scn.GetDSCard("ordMantellOperative");
        var street = scn.GetDSCard("street");
        var storm = scn.GetDSCard("storm");
        scn.StartGame();
        SetUpOrdMantell(scn);
        scn.MoveCardsToLocation(street, ordMantellOperative, storm);
        scn.SkipToDSTurn(Phase.CONTROL);
        int icons = scn.GetLSIconsOnLocation(street);
        scn.DSForceDrainAt(street);
        scn.PassForceDrainStartResponses();
        assertEquals(icons + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void OrdMantellOperativeDeploysOneSiteToOrdMantellFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        //test1: not at another site
        var ordMantellOperative = scn.GetDSCard("ordMantellOperative");
        var street = scn.GetDSCard("street");
        var city = scn.GetDSCard("city");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        SetUpOrdMantell(scn);
        scn.MoveCardsToLocation(dstart, ordMantellOperative);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(ordMantellOperative)); //test1
        scn.MoveCardsToLocation(street, ordMantellOperative);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(ordMantellOperative, "Deploy site");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(city));
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(city);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, city);
        assertTrue(scn.IsRelatedTo(street, city));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(ordMantellOperative));
    }
}
