package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Tatooine: Skywalker Hut */
public class Card_217_047_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "217_47");
                    put("quarters", "11_46");
                    put("shmi", "11_12");
                    put("threepio", "11_13");
                    put("oldthreepio", "1_5");
                    put("luke", "1_19");
                    put("cantina", "1_128");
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
                VirtualTableScenario.Open);
    }

    @Test
    public void TatooineSkywalkerHutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: Skywalker Hut", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TatooineSkywalkerHutDeploysShmiOrTatooineThreepioHereOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("shmi"), scn.GetLSCard("threepio"), scn.GetLSCard("oldthreepio"), scn.GetLSCard("luke"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("shmi"), scn.GetLSCard("threepio"), scn.GetLSCard("oldthreepio"), scn.GetLSCard("luke"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("shmi"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("card"), scn.GetLSCard("shmi"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void TatooineSkywalkerHutMayNotBeSeparatedFromSlaveQuarters() {
        //the hut goes next to the Slave Quarters, and no site goes between them
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("quarters"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("cantina"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (var site : new PhysicalCardImpl[]{scn.GetLSCard("card"), scn.GetLSCard("cantina")}) {
            scn.LSDeployCard(site);
            for (int i = 0; i < 6 && !site.getZone().isInPlay(); i++) {
                if (scn.GetCurrentDecision().getText().contains("On which side"))
                    scn.LSChoose("Left");
                else if (scn.GetCurrentDecision().getText().contains("Choose"))
                    scn.LSChooseCard(scn.LSHasCardChoiceAvailable(scn.GetLSCard("quarters")) ? scn.GetLSCard("quarters") : scn.GetLSCard("card"));
                else
                    scn.PassAllResponses();
            }
            scn.PassAllResponses();
            scn.DSPass();
        }
        assertEquals(1, Math.abs(scn.GetLSCard("quarters").getLocationZoneIndex() - scn.GetLSCard("card").getLocationZoneIndex()));
    }
}
