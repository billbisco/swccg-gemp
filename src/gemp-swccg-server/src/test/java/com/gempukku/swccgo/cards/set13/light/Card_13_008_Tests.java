package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertTrue;

/** Battle Plan */
public class Card_13_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_8"); // Battle Plan
                    put("rebel", "1_28"); // Rebel Trooper
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BattlePlanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Battle Plan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Force used for a player's Force drain at the Dark Side starting location with Battle Plan on table. */
    private int GetForceUsedToDrain(boolean dark, boolean withSystem) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, dark ? scn.GetDSCard("trooper") : scn.GetLSCard("rebel"));
        if (withSystem)
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), dark ? scn.GetDSCard("destroyer") : scn.GetLSCard("xwing"));
        scn.EnsureDSForcePile(4);
        scn.EnsureLSForcePile(4);
        if (dark) {
            scn.SkipToPhase(Phase.CONTROL);
            int force = scn.GetDSForcePileCount();
            scn.DSForceDrainAt(site);
            scn.PassAllResponses();
            return force - scn.GetDSForcePileCount();
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSForceDrainAt(site);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void BattlePlanMakesEitherPlayerUseThreeForceToForceDrainUnlessOccupyingBattlegroundSiteAndSystem() {
        assertEquals(3, GetForceUsedToDrain(true, false));
        assertEquals(3, GetForceUsedToDrain(false, false));
        assertEquals(0, GetForceUsedToDrain(true, true));
        assertEquals(0, GetForceUsedToDrain(false, true));
    }

    @Test

    public void BattlePlanForceDrainMayNotBeInitiatedWithFewerThanThreeForce() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.DSActivateForceCheat(2);
        scn.DSPass();
        scn.DSChooseYes();
        scn.PassAllResponses();
        scn.PassResponses("activate");
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertEquals(2, scn.GetDSForcePileCount());
        assertFalse(scn.DSForceDrainAvailable(scn.GetDSStartingLocation()));
        scn.MoveOutOfPlay(scn.GetLSCard("card"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(scn.GetDSStartingLocation()));
    }
}
