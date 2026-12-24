package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("operative", "7_47");
                    put("planet", "6_87");
                    put("city", "7_125");
                    put("street", "7_127");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("ishitib", "6_19");
                    put("kitonak", "6_23");
                }},
                new HashMap<>() {{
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
    public void TibrinOperativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("operative").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.RODIAN, card.getSpecies());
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

    /** The Tibrin system and Spaceport City on Tibrin are on table. */
    private void SetUpTibrin(VirtualTableScenario scn) {
        var planet = scn.GetLSCard("planet");
        var city = scn.GetLSCard("city");
        scn.StartGame();
        scn.MoveLocationToTable(planet);
        PlaceOnPlanet(scn, city);
    }

    private void PlaceOnPlanet(VirtualTableScenario scn, PhysicalCardImpl site) {
        var placement = scn.gameState().getLocationPlacement(scn.game(), site, null, null).stream()
                .filter(x -> Title.Tibrin.equals(x.getParentSystem())).findFirst().orElseThrow();
        scn.MoveLocationToTable(site, placement);
        assertEquals(Title.Tibrin, site.getPartOfSystem());
    }

    @Test
    public void TibrinOperativeIsForfeitPlusOneAtTibrinSiteAndPowerPlusOneIfYourIshiTibIsOnTibrin() {
        var scn = GetScenario();
        //test1: printed values elsewhere, even next to your IshiTib
        //test2: forfeit +1 at the site, no power without IshiTib there
        //test3: power +1 with IshiTib at another site of the planet
        var operative = scn.GetLSCard("operative");
        var city = scn.GetLSCard("city");
        var street = scn.GetLSCard("street");
        var ishitib = scn.GetLSCard("ishitib");
        var kitonak = scn.GetLSCard("kitonak");
        SetUpTibrin(scn);
        PlaceOnPlanet(scn, street);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), operative, ishitib);
        assertEquals(3, scn.GetForfeit(operative)); //test1
        assertEquals(1, scn.GetPower(operative));
        scn.MoveCardsToLocation(city, operative);
        scn.MoveCardsToLocation(street, kitonak);
        assertEquals(3 + 1, scn.GetForfeit(operative)); //test2
        assertEquals(1, scn.GetPower(operative));
        scn.MoveCardsToLocation(street, ishitib);
        assertEquals(1 + 1, scn.GetPower(operative)); //test3
        assertEquals(3 + 1, scn.GetForfeit(operative));
    }

    private int YourForceDrainAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void TibrinOperativeAddsOneToYourForceDrainsAtHisTibrinSite() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");
        var city = scn.GetLSCard("city");
        var luke = scn.GetLSCard("luke");
        SetUpTibrin(scn);
        scn.MoveCardsToLocation(city, operative, luke);
        assertEquals(1 + 1, YourForceDrainAt(scn, city));
    }

    @Test
    public void TibrinOperativeDoesNotAddToForceDrainsAtOtherTibrinSites() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");
        var city = scn.GetLSCard("city");
        var street = scn.GetLSCard("street");
        var luke = scn.GetLSCard("luke");
        SetUpTibrin(scn);
        PlaceOnPlanet(scn, street);
        scn.MoveCardsToLocation(city, operative);
        scn.MoveCardsToLocation(street, luke);
        assertEquals(1, YourForceDrainAt(scn, street));
    }

    @Test
    public void TibrinOperativeDoesNotAddToForceDrainsAtSitesElsewhere() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");
        var luke = scn.GetLSCard("luke");
        SetUpTibrin(scn);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, operative, luke);
        assertEquals(1, YourForceDrainAt(scn, site));
    }

    @Test
    public void TibrinOperativeDeploysOneSiteToTibrinFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        //test1: not before the deploy phase
        //test2: only a site may be chosen
        //test3: it becomes a Tibrin site
        //test4: once this deploy phase
        var operative = scn.GetLSCard("operative");
        var city = scn.GetLSCard("city");
        var street = scn.GetLSCard("street");
        var xwing = scn.GetLSCard("xwing");
        SetUpTibrin(scn);
        scn.MoveCardsToLocation(city, operative);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(operative)); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(street, xwing);
        scn.LSUseCardAction(operative);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount()); //test2
        scn.LSChooseCard(street);
        scn.PassAllResponses();
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, street);
        assertEquals(Title.Tibrin, street.getPartOfSystem()); //test3
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(operative)); //test4
    }

    @Test
    public void TibrinOperativeDeploysNoSiteWhenNotAtATibrinSite() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");
        SetUpTibrin(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), operative);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(operative));
    }
}
