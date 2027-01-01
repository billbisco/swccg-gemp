package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Cloud City: Chasm Walkway */
public class Card_5_167_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vane", "5_30"); // Weather Vane
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("han", "1_11"); // Han Solo
                    put("rifle", "1_153"); // Blaster Rifle
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("trooper", "1_194"); // Stormtrooper
                    put("binders", "5_106"); // Binders
                    put("card", "5_167"); // Cloud City: Chasm Walkway
                }},
                20, 20,
                StartingSetup.LSStartingLocation("1_138"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloudCityChasmWalkwayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Cloud City: Chasm Walkway", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    /** Vader fires his lightsaber at Luke at the Chasm Walkway (the draws hit). */
    private VirtualTableScenario Fire(boolean withWeatherVane, String target) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSCard("card");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        if (withWeatherVane)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("vane"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void CloudCityChasmWalkwayRelocatesACharacterAboutToBeHitToTheWeatherVane() {
        var scn = Fire(true, "luke");
        assertFalse(scn.GetLSCard("luke").isHit());
        assertTrue(scn.IsStackedOn(scn.GetLSCard("vane"), scn.GetLSCard("luke")));
        assertFalse(scn.IsStackedOn(scn.GetLSCard("vane"), scn.GetLSCard("leia")));
    }

    @Test
    public void CloudCityChasmWalkwayCharacterIsHitWithoutAWeatherVane() {
        var scn = Fire(false, "luke");
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    /** Advanced Rulebook, Weather Vane: captives of an escort that is about to be relocated there are released. */
    @Test
    public void AnEscortReleasesItsCaptivesBeforeItIsRelocatedToTheWeatherVane() {
        for (int captives = 1; captives <= 2; captives++) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSCard("card");
            var trooper = scn.GetDSCard("trooper");
            var vane = scn.GetLSCard("vane");
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLSSideOfTable(vane);
            scn.MoveCardsToLocation(site, trooper, scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("han"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
            scn.AttachCardsTo(trooper, scn.GetDSCard("binders"));
            scn.gameState().seizeCharacter(scn.game(), scn.GetLSCard("leia"), trooper);
            if (captives == 2)
                scn.gameState().seizeCharacter(scn.game(), scn.GetLSCard("han"), trooper);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(4);
            scn.LSInitiateBattle(site);
            scn.PassAllResponses();
            scn.PrepareLSDestiny(7);
            scn.LSUseCardAction(scn.GetLSCard("rifle"));
            scn.LSChooseCard(trooper);
            scn.PassAllResponses();
            for (int answers = 0; answers < 4 && !scn.IsStackedOn(vane, trooper); answers++) {
                if (scn.LSDecisionAvailable("Choose character to release"))
                    scn.LSChooseCard(scn.GetLSCard("leia"));
                else
                    scn.LSChoose("Rally");
                scn.PassAllResponses();
            }
            assertTrue(scn.IsStackedOn(vane, trooper));
            assertFalse(scn.GetLSCard("leia").isCaptive());
            assertFalse(scn.GetLSCard("han").isCaptive());
            assertNull(scn.GetLSCard("leia").getAttachedTo());
        }
    }
}
