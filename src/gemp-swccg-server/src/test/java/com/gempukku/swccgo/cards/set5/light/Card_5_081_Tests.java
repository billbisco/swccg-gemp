package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_081_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("incinerator", "5_81");
                    put("luke", "1_19");
                    put("droid", "2_14");
                    put("other", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("ugnaught", "5_105");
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
    public void CloudCityIncineratorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("incinerator").getBlueprint();

        assertEquals("Cloud City: Incinerator", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    @Test
    public void CloudCityIncineratorRetrievesOneDroidForThreeForceIfLightSideOccupies() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("incinerator"));
        scn.MoveCardsToLocation(scn.GetLSCard("incinerator"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("droid"), scn.GetLSCard("other"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("incinerator"), "Retrieve");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("droid"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSLostPile().contains(scn.GetLSCard("droid")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("other")));
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void CloudCityIncineratorRequiresLightSideToOccupy() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("incinerator"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("droid"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("incinerator")));
    }

    @Test
    public void CloudCityIncineratorDarkSideForceDrainIsMinusOneWithoutUgnaught() {
        for (boolean ugnaught : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("incinerator"));
            scn.MoveCardsToLocation(scn.GetLSCard("incinerator"), scn.GetDSCard("vader"));
            if (ugnaught)
                scn.MoveCardsToLocation(scn.GetLSCard("incinerator"), scn.GetDSCard("ugnaught"));
            assertEquals(ugnaught ? 1 : 0, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("incinerator"), scn.DS), scn.epsilon);
        }
    }
}
