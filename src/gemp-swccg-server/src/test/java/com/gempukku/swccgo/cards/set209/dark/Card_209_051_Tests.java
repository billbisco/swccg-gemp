package com.gempukku.swccgo.cards.set209.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("sewer", "209_51");
                    put("alien", "6_126");
                    put("vigo", "10_53");
                    put("other", "1_194");
                    put("trandoshan", "6_126");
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
    public void XizorsPalaceSewerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sewer").getBlueprint();

        assertEquals("Xizor's Palace: Sewer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("sewer")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("sewer")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_9);
            add(Icon.LIGHT_FORCE);
            add(Icon.UNDERGROUND);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.XIZORS_PALACE_SITE);
        }});
    }

    @Test
    public void XizorsPalaceSewerDarkSideExchangesAnAlienInHandWithABlackSunAgentInLostPileOncePerGame() {
        var scn = GetScenario();
        var sewer = scn.GetDSCard("sewer");
        var alien = scn.GetDSCard("alien");
        var vigo = scn.GetDSCard("vigo");
        var other = scn.GetDSCard("other");
        var trandoshan = scn.GetDSCard("trandoshan");

        scn.StartGame();
        scn.MoveLocationToTable(sewer);
        scn.MoveCardsToDSHand(alien, other);
        scn.MoveCardsToTopOfDSLostPile(vigo, trandoshan);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(sewer, "Exchange");
        scn.PassAllResponses();
        scn.DSChooseCard(vigo);
        scn.PassAllResponses();
        assertInHand(vigo);
        assertTrue(scn.GetDSLostPile().contains(alien));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(sewer));
    }

    @Test
    public void XizorsPalaceSewerLightSideControllingRetrievesACorellianOncePerGame() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var han = scn.GetLSCard("han");
        var sewer = scn.GetDSCard("sewer");

        scn.StartGame();
        scn.MoveLocationToTable(sewer);
        scn.MoveCardsToLocation(sewer, trooper);
        scn.MoveCardsToTopOfLSLostPile(han);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(sewer, "Retrieve a Corellian");
        scn.PassAllResponses();
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(sewer, "Retrieve"));
    }
}
