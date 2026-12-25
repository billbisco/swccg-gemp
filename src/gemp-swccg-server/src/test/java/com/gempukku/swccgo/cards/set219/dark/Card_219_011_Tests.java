package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Lothal: Advanced Projects Laboratory */
public class Card_219_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "219_11");
                    put("pryce", "219_7");
                    put("thrawn", "10_40");
                    put("vader", "1_168");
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
    public void LothalAdvancedProjectsLaboratoryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lothal: Advanced Projects Laboratory", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LothalAdvancedProjectsLaboratoryDeploysPryceOrThrawnHereFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("pryce"), scn.GetDSCard("thrawn"), scn.GetDSCard("vader"));
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("pryce"), scn.GetDSCard("thrawn"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("pryce"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("card"), scn.GetDSCard("pryce"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void LothalAdvancedProjectsLaboratoryDarkSideMayNotCancelOrReduceLightSideForceDrainsHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.game().getGameState(), scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.DS, scn.LS));
        assertTrue(scn.game().getModifiersQuerying().cantReduceForceDrainAtLocation(scn.game().getGameState(), scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.DS, scn.LS));
        assertFalse(scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.game().getGameState(), scn.GetDSCard("card"), scn.GetLSCard("luke"), scn.LS, scn.DS));
        assertFalse(scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.game().getGameState(), scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.DS, scn.LS));
    }
}
