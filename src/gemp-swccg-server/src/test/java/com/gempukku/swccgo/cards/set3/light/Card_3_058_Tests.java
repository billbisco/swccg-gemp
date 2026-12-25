package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_3_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corridor", "3_58");
                    put("ridge", "3_62");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("darkRidge", "3_149");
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
    public void HothEchoCorridorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("corridor").getBlueprint();

        assertEquals("Hoth: Echo Corridor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.UNDERGROUND);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side's North Ridge covers Light Side's; the given character is at the Echo Corridor. */
    private VirtualTableScenario Ready(boolean controls) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("darkRidge"));
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("luke"));
        if (!controls)
            scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetDSCard("vader"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void HothEchoCorridorRaisesConvertedHothSiteToTopForFourForceIfYouControl() {
        var scn = Ready(true);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("corridor"), "Raise");
        scn.LSChooseCard(scn.GetDSCard("darkRidge"));
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, scn.GetLSCard("ridge").getZone());
        assertEquals(Zone.CONVERTED_LOCATIONS, scn.GetDSCard("darkRidge").getZone());
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void HothEchoCorridorRequiresControl() {
        var scn = Ready(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("corridor")));
    }
}
