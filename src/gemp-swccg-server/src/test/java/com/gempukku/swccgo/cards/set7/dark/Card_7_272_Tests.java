package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Cloud City: Port Town District */
public class Card_7_272_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corellian", "2_6"); // Corellian
                }},
                new HashMap<>() {{
                    put("defel", "2_87"); // Defel
                    put("veers", "3_87"); // General Veers
                    put("marketplace", "12_176"); // Tatooine: Marketplace
                }},
                20, 20,
                StartingSetup.LSStartingLocation("12_81"), StartingSetup.DSStartingLocation("7_272"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloudCityPortTownDistrictStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("starting-location").getBlueprint();

        assertEquals("Cloud City: Port Town District", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EXTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    @Test
    public void CloudCityPortTownDistrictHasTheseForceIcons() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSStartingLocation()));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSStartingLocation()));
    }

    @Test
    public void CloudCityPortTownDistrictForceDrainIsPlusOneForBothSides() {
        var dark = GetScenario();
        dark.StartGame();
        dark.MoveCardsToLocation(dark.GetDSStartingLocation(), dark.GetDSFiller(1));
        dark.SkipToDSTurn(Phase.CONTROL);
        dark.DSForceDrainAt(dark.GetDSStartingLocation());
        dark.PassForceDrainStartResponses();
        assertEquals(1 + 1, dark.GetForceDrainTotal());
        var light = GetScenario();
        light.StartGame();
        light.MoveCardsToLocation(light.GetDSStartingLocation(), light.GetLSFiller(1));
        light.SkipToLSTurn(Phase.CONTROL);
        light.LSForceDrainAt(light.GetDSStartingLocation());
        light.PassForceDrainStartResponses();
        assertEquals(1 + 1, light.GetForceDrainTotal());
    }

    @Test
    public void CloudCityPortTownDistrictYourAliensArePowerPlusOneHere() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("defel"), scn.GetDSCard("veers"), scn.GetLSCard("corellian"));
        assertEquals(3 + 1, scn.GetPower(scn.GetDSCard("defel")));
        assertEquals(3, scn.GetPower(scn.GetDSCard("veers")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("corellian")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("defel"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("defel")));
    }

    /** The Force Dark Side uses to deploy this character here or to Marketplace. */
    private int GetForceUsed(String character, boolean here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(character), here ? scn.GetDSStartingLocation() : scn.GetDSCard("marketplace"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CloudCityPortTownDistrictYourAliensAreDeployMinusOneHere() {
        assertEquals(3 - 1, GetForceUsed("defel", true));
        assertEquals(3, GetForceUsed("defel", false));
        assertEquals(3, GetForceUsed("veers", true));
    }

    @Test
    public void CloudCityPortTownDistrictDoesNotLowerDeployCostOfOpponentsAliens() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("corellian"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("corellian"), scn.GetDSStartingLocation());
        assertEquals(1, force - scn.GetLSForcePileCount());
    }
}
