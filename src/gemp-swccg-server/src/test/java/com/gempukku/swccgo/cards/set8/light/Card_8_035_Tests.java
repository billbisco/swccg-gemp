package com.gempukku.swccgo.cards.set8.light;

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
import static org.junit.Assert.assertTrue;

/** Battle Plan */
public class Card_8_035_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_35"); // Battle Plan
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("system", "1_282"); // Dantooine
                    put("tie", "1_304"); // TIE Fighter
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
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BattlePlanLetsOwnerInitiateBattleForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle for free");
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void BattlePlanDoesNotLetOpponentInitiateBattleForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void BattlePlanMakesOpponentUseThreeForceToForceDrain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertTrue(scn.IsActiveForceDrain());
    }

    @Test
    public void BattlePlanMakesOwnerUseThreeForceToForceDrain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void BattlePlanLetsPlayerOccupyingBattlegroundSiteAndSystemForceDrainForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        assertEquals(force, scn.GetDSForcePileCount());
        assertTrue(scn.IsActiveForceDrain());
    }
}
