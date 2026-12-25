package com.gempukku.swccgo.cards.set14.light;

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
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.BlowAwayEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Blockade Flagship: Docking Bay */
public class Card_14_048_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_48");
                    put("trooper", "1_28");
                    put("bay94", "1_129");
                }},
                new HashMap<>() {{
                    put("dockingbay", "14_111");
                    put("trooper", "1_194");
                    put("flagship", "14_114");
                    put("naboo", "12_169");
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
    public void BlockadeFlagshipDockingBayLightStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Blockade Flagship: Docking Bay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.STARSHIP_SITE);
            add(Icon.MOBILE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    @Test
    public void BlockadeFlagshipDockingBayLightMayNotBeConverted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("flagship"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("dockingbay"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("dockingbay")));
    }

    @Test
    public void BlockadeFlagshipDockingBayLightDarkSideDockingBayTransitFromHereRequiresOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("flagship"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("bay94"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetLSCard("card"), "Docking bay transit");
        scn.DSChooseCard(scn.GetLSCard("bay94"));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("bay94"), scn.GetDSCard("trooper"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void BlockadeFlagshipDockingBayLightDarkSideLosesFourForceIfJustBlownAway() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("flagship"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(scn.GetDSCard("flagship"), new BlowAwayEffect(new TopLevelGameTextAction(scn.GetDSCard("flagship"), scn.DS, scn.GetDSCard("flagship").getCardId()), scn.GetDSCard("flagship")));
        scn.PassAllResponses();
        int lost = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 4, scn.GetDSLostPileCount());
    }
}
