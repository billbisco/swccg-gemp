package com.gempukku.swccgo.cards.set7.dark;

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

public class Card_7_270_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vader", "1_19");
                }},
                new HashMap<>() {{
                    put("plaza", "7_270");
                    put("chamber", "5_166");
                    put("site", "1_194");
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
    public void CloudCityDowntownPlazaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("plaza").getBlueprint();

        assertEquals("Cloud City: Downtown Plaza", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    private VirtualTableScenario Ready(boolean opponentControls) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plaza"));
        if (opponentControls)
            scn.MoveCardsToLocation(scn.GetDSCard("plaza"), scn.GetLSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("chamber"), scn.GetDSCard("site"));
        return scn;
    }

    @Test
    public void CloudCityDowntownPlazaRetrievesOneCloudCityLocationForOneForceOncePerControlPhase() {
        var scn = Ready(false);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("plaza"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("chamber"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSLostPile().contains(scn.GetDSCard("chamber")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("site")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("plaza")));
    }

    @Test
    public void CloudCityDowntownPlazaGameTextIsCanceledIfOpponentControls() {
        var scn = Ready(true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("plaza")));
    }
}
