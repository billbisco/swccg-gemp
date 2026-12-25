package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** BB-9E */
public class Card_217_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spy", "206_4"); // Jyn Erso
                    put("spy2", "1_20"); // Momaw Nadon
                    put("nabrun", "1_97"); // Nabrun Leids
                    put("luke", "1_19"); // Luke Skywalker
                    put("cantina", "1_128"); // Cantina
                }},
                new HashMap<>() {{
                    put("card", "217_2"); // BB-9E
                    put("phasma", "204_38"); // Phasma
                    put("trooper2", "1_194"); // Stormtrooper
                    put("bolt", "1_205"); // Restraining Bolt
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BB9EStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("BB-9E", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4.5, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.EPISODE_VII);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private float GetDrain(String companion) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard(companion));
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), VirtualTableScenario.DS);
    }

    @Test
    public void BB9EAddsOneToForceDrainWithFirstOrderLeaderAtBattlegroundSite() {
        assertEquals(GetDrain("trooper2") + 1, GetDrain("phasma"), 0.001);
    }

    @Test
    public void BB9EMayBePlacedInUsedPileDuringYourMovePhaseToBreakCoverOfAllUndercoverSpiesHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("spy"), scn.GetLSCard("spy2"));
        scn.GetLSCard("spy").setUndercover(true);
        scn.GetLSCard("spy2").setUndercover(true);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Place in Used Pile");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard("spy"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
        assertFalse(scn.GetLSCard("spy").isUndercover());
        assertFalse(scn.GetLSCard("spy2").isUndercover());
    }

    @Test
    public void BB9EIsImmuneToRestrainingBolt() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("trooper2"));
        assertFalse(Filters.canBeTargetedBy(scn.GetDSCard("bolt")).accepts(scn.game(), scn.GetDSCard("card")));
    }

    private boolean MayTransport(boolean here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("nabrun"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.LSCardPlayAvailable(scn.GetLSCard("nabrun"));
    }

    @Test
    public void BB9ENabrunLeidsMayNotTransportFromHere() {
        assertTrue(MayTransport(false));
        assertFalse(MayTransport(true));
    }
}
