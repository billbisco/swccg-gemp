package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_177_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("operative", "7_177");
                    put("planet", "102_7");
                    put("city", "7_288");
                    put("street", "7_291");
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("commander", "1_167");
                    put("general", "1_178");
                    put("moff", "1_179");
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
    public void EriaduOperativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("operative").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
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

    /** The Eriadu system and Spaceport City on Eriadu are on table. */
    private void SetUpEriadu(VirtualTableScenario scn) {
        var planet = scn.GetDSCard("planet");
        var city = scn.GetDSCard("city");
        scn.StartGame();
        scn.MoveLocationToTable(planet);
        PlaceOnPlanet(scn, city);
    }

    private void PlaceOnPlanet(VirtualTableScenario scn, PhysicalCardImpl site) {
        var placement = scn.gameState().getLocationPlacement(scn.game(), site, null, null).stream()
                .filter(x -> Title.Eriadu.equals(x.getParentSystem())).findFirst().orElseThrow();
        scn.MoveLocationToTable(site, placement);
        assertEquals(Title.Eriadu, site.getPartOfSystem());
    }

    @Test
    public void EriaduOperativeIsPowerPlusOneAtEriaduSiteOrPlusTwoWithYourCommanderGeneralOrMoffOnEriadu() {
        var scn = GetScenario();
        //test1: printed power elsewhere, even next to your general
        //test2: +1 at an Eriadu site; Vader does not make it +2
        //test3: +2 (not +3) with a commander, general or moff on Eriadu
        //test4: forfeit is not changed
        var operative = scn.GetDSCard("operative");
        var city = scn.GetDSCard("city");
        var street = scn.GetDSCard("street");
        var commander = scn.GetDSCard("commander");
        var general = scn.GetDSCard("general");
        var moff = scn.GetDSCard("moff");
        var vader = scn.GetDSCard("vader");
        SetUpEriadu(scn);
        PlaceOnPlanet(scn, street);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), operative, commander, general, moff);
        assertEquals(1, scn.GetPower(operative)); //test1
        scn.MoveCardsToLocation(city, operative);
        scn.MoveCardsToLocation(street, vader);
        assertEquals(1 + 1, scn.GetPower(operative)); //test2
        scn.MoveCardsToLocation(street, commander);
        assertEquals(1 + 2, scn.GetPower(operative)); //test3
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), commander);
        scn.MoveCardsToLocation(street, general);
        assertEquals(1 + 2, scn.GetPower(operative));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), general);
        scn.MoveCardsToLocation(street, moff);
        assertEquals(1 + 2, scn.GetPower(operative));
        assertEquals(2, scn.GetForfeit(operative)); //test4
    }

    private int YourForceDrainAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void EriaduOperativeAddsOneToYourForceDrainsAtHisEriaduSite() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var city = scn.GetDSCard("city");
        var vader = scn.GetDSCard("vader");
        SetUpEriadu(scn);
        scn.MoveCardsToLocation(city, operative, vader);
        assertEquals(1 + 1, YourForceDrainAt(scn, city));
    }

    @Test
    public void EriaduOperativeDoesNotAddToForceDrainsAtOtherEriaduSites() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var city = scn.GetDSCard("city");
        var street = scn.GetDSCard("street");
        var vader = scn.GetDSCard("vader");
        SetUpEriadu(scn);
        PlaceOnPlanet(scn, street);
        scn.MoveCardsToLocation(city, operative);
        scn.MoveCardsToLocation(street, vader);
        assertEquals(1, YourForceDrainAt(scn, street));
    }

    @Test
    public void EriaduOperativeDoesNotAddToForceDrainsAtSitesElsewhere() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var vader = scn.GetDSCard("vader");
        SetUpEriadu(scn);
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, operative, vader);
        assertEquals(1, YourForceDrainAt(scn, site));
    }

    @Test
    public void EriaduOperativeDeploysOneSiteToEriaduFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        //test1: not before the deploy phase
        //test2: only a site may be chosen
        //test3: it becomes a Eriadu site
        //test4: once this deploy phase
        var operative = scn.GetDSCard("operative");
        var city = scn.GetDSCard("city");
        var street = scn.GetDSCard("street");
        var tie = scn.GetDSCard("tie");
        SetUpEriadu(scn);
        scn.MoveCardsToLocation(city, operative);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(operative)); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(street, tie);
        scn.DSUseCardAction(operative);
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount()); //test2
        scn.DSChooseCard(street);
        scn.PassAllResponses();
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, street);
        assertEquals(Title.Eriadu, street.getPartOfSystem()); //test3
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(operative)); //test4
    }

    @Test
    public void EriaduOperativeDeploysNoSiteWhenNotAtAEriaduSite() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        SetUpEriadu(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), operative);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(operative));
    }
}
