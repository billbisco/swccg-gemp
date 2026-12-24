package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_115_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gallery", "7_115");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("saber", "1_155");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("platform", "5_169");
                    put("blaster2", "1_317");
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
    public void CloudCityWestGalleryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gallery").getBlueprint();

        assertEquals("Cloud City: West Gallery", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    @Test
    public void CloudCityWestGalleryForceIconsAreCorrect() {
        var scn = GetScenario();
        var gallery = scn.GetLSCard("gallery");

        scn.StartGame();
        scn.MoveLocationToTable(gallery);
        assertEquals(2, scn.GetLSIconsOnLocation(gallery));
        assertEquals(1, scn.GetDSIconsOnLocation(gallery));
    }

    /** Battle at the exterior East Platform between a Rebel Trooper and a stormtrooper; Luke and Vader are at the given site, the weapon is on its owner. */
    private void Battle(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl bearer, PhysicalCardImpl weapon) {
        var gallery = scn.GetLSCard("gallery");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var platform = scn.GetDSCard("platform");
        scn.StartGame();
        scn.MoveLocationToTable(gallery);
        scn.MoveLocationToTable(platform);
        scn.MoveCardsToLocation(platform, trooper, stormtrooper);
        scn.MoveCardsToLocation(site, luke, vader);
        scn.AttachCardsTo(bearer, weapon);
        scn.DSStartBattleAndSkipToWeaponsSegment(platform);
    }

    @Test
    public void CloudCityWestGalleryLightSideBlastersPresentMayFireAtTargetsAtNearestRelatedExteriorSite() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        //test1: a target in the battle there, not Vader, who is not in it
        //test2: the target is hit
        Battle(scn, scn.GetLSCard("gallery"), scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.DSPass();
        scn.LSUseCardAction(blaster);
        assertTrue(scn.LSHasCardChoiceAvailable(stormtrooper));
        assertTrue(scn.LSHasCardChoiceNotAvailable(vader)); //test1
        scn.PrepareLSDestiny(5);
        scn.LSChooseCard(stormtrooper);
        scn.PassAllResponses();
        assertTrue(stormtrooper.isHit()); //test2
    }

    @Test
    public void CloudCityWestGalleryLightSideOnlyBlastersPresentAtWestGalleryMayFireAtExteriorSite() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var saber = scn.GetLSCard("saber");
        //test1: a lightsaber at West Gallery
        //test2: a blaster at another site
        Battle(scn, scn.GetLSCard("gallery"), scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(saber)); //test1
        var other = GetScenario();
        Battle(other, other.GetDSStartingLocation(), other.GetLSCard("luke"), other.GetLSCard("blaster"));
        other.DSPass();
        assertFalse(other.LSCardActionAvailable(other.GetLSCard("blaster"))); //test2
    }

    @Test
    public void CloudCityWestGalleryDarkSideBlastersMayNotFireAtExteriorSite() {
        var scn = GetScenario();
        var blaster2 = scn.GetDSCard("blaster2");

        Battle(scn, scn.GetLSCard("gallery"), scn.GetDSCard("vader"), scn.GetDSCard("blaster2"));
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(blaster2));
    }

    @Test
    public void CloudCityWestGalleryDarkSideForceDrainIsMinusOneHere() {
        var scn = GetScenario();
        var gallery = scn.GetLSCard("gallery");
        var vader = scn.GetDSCard("vader");
        //test1: 2 - 1
        scn.StartGame();
        scn.MoveLocationToTable(gallery);
        scn.MoveCardsToLocation(gallery, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(gallery);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(2 - 1, scn.GetForceDrainTotal()); //test1
    }
}
