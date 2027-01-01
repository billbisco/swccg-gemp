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

public class Card_7_274_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bossk", "4_92");
                    put("gallery", "7_274");
                    put("casino", "7_269");
                    put("stormtrooper", "1_194");
                    put("blaster", "1_317");
                    put("saber", "1_314");
                    put("vader", "1_168");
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
        var card = scn.GetDSCard("gallery").getBlueprint();

        assertEquals("Cloud City: West Gallery", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("gallery")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("gallery")));
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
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

    private void BattleAtExteriorSiteWithShooterAtGallery(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl shooter) {
        var luke = scn.GetLSCard("luke");
        var bossk = scn.GetDSCard("bossk");
        var gallery = scn.GetDSCard("gallery");
        var casino = scn.GetDSCard("casino");
        scn.StartGame();
        scn.MoveLocationToTable(gallery);
        scn.MoveLocationToTable(casino);
        scn.MoveCardsToLocation(gallery, shooter);
        scn.MoveCardsToLocation(casino, bossk, luke);
        scn.AttachCardsTo(shooter, weapon);
        scn.DSActivateForceCheat(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(casino);
    }

    @Test
    public void CloudCityWestGalleryLightSideForceDrainIsMinusOneHere() {
        var scn = GetScenario();
        //test1: Light Side: 2 - 1
        //test2: Dark Side: not reduced
        var luke = scn.GetLSCard("luke");
        var gallery = scn.GetDSCard("gallery");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveLocationToTable(gallery);
        scn.MoveCardsToLocation(gallery, stormtrooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(gallery);
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal()); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper);
        scn.MoveCardsToLocation(gallery, luke);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), gallery, scn.LS), scn.epsilon); //test1
    }

    @Test
    public void CloudCityWestGalleryYourBlasterPresentMayTargetAtNearestRelatedExteriorSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var blaster = scn.GetDSCard("blaster");

        BattleAtExteriorSiteWithShooterAtGallery(scn, blaster, stormtrooper);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
    }

    @Test
    public void CloudCityWestGalleryOtherWeaponMayNotTargetAtNearestRelatedExteriorSite() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        var vader = scn.GetDSCard("vader");

        BattleAtExteriorSiteWithShooterAtGallery(scn, saber, vader);
        assertFalse(scn.DSCardActionAvailable(saber));
    }
}
