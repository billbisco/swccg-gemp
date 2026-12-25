package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.SuspendCardUntilEndOfTurnEffect;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextOnSideOfLocationModifier;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The clauses that set the cards of the second Virtual Legacy batch of 24 December 2026 apart, played out. */
public class LegacyBatchDec24SecondGameplayTests {
    private static VirtualTableScenario scenario(HashMap<String, String> light, HashMap<String, String> dark) {
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    private void tarkinsBountyTakes(String bountyId, String shortageId, String otherShortageId) {
        var scn = scenario(new HashMap<>(), new HashMap<>() {{
            put("bounty", bountyId);
            put("shortage", shortageId);
            put("other", otherShortageId);
            put("decipher", "2_116");
        }});
        var bounty = scn.GetDSCard("bounty");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bounty);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(bounty, "Astromech Shortage");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("shortage"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("shortage"));
    }

    @Test
    public void TarkinsBountyVPreviewTakesTheVirtualSet3AstromechShortage() {
        tarkinsBountyTakes("2261_4040", "1103_27", "1210_31");
    }

    @Test
    public void TarkinsBountyVReleasedTakesTheVirtualBlock1AstromechShortage() {
        tarkinsBountyTakes("601_28", "1210_31", "1103_27");
    }

    private boolean[] smugglersAtCantina(String cantinaId) {
        var scn = scenario(new HashMap<>() {{
            put("cantina", cantinaId);
            put("block8", "1281_28");
            put("block6", "1261_68");
            put("tatooine", "1_127");
        }}, new HashMap<>());
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("block8"), scn.GetLSCard("block6"));
        assertTrue(scn.HasKeyword(scn.GetLSCard("block6"), Keyword.SCOUNDREL));
        assertFalse(scn.HasKeyword(scn.GetLSCard("block8"), Keyword.SMUGGLER));
        assertFalse(scn.HasKeyword(scn.GetLSCard("block6"), Keyword.SMUGGLER));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        return new boolean[]{scn.HasKeyword(scn.GetLSCard("block8"), Keyword.SMUGGLER), scn.HasKeyword(scn.GetLSCard("block6"), Keyword.SMUGGLER)};
    }

    @Test
    public void TatooineCantinaVPreviewMakesOnlyVirtualBlock8ScoundrelsSmugglers() {
        assertTrue(smugglersAtCantina("2283_25")[0]);
        assertFalse(smugglersAtCantina("2283_25")[1]);
    }

    @Test
    public void TatooineCantinaVReleasedMakesEveryScoundrelASmuggler() {
        assertTrue(smugglersAtCantina("1283_25")[0]);
        assertTrue(smugglersAtCantina("1283_25")[1]);
    }

    private boolean consoleIsImmuneTo(String consoleId, String title) {
        var scn = scenario(new HashMap<>(), new HashMap<>() {{
            put("console", consoleId);
            put("chamber", "5_166");
        }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("console"));
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("console"), title);
    }

    @Test
    public void CarboniteChamberConsoleVPreviewIsImmuneToSabotageOnly() {
        assertTrue(consoleIsImmuneTo("2283_9", Title.Sabotage));
        assertFalse(consoleIsImmuneTo("2283_9", "Uutkik"));
        assertTrue(consoleIsImmuneTo("1283_9", "Uutkik"));
    }

    private boolean flapsCanBeSuspended(String flapsId) {
        var scn = scenario(new HashMap<>() {{
            put("flaps", flapsId);
        }}, new HashMap<>());
        var flaps = scn.GetLSCard("flaps");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(flaps);
        scn.SkipToDSTurn(Phase.CONTROL);
        var action = new TopLevelGameTextAction(scn.GetDSStartingLocation(), scn.DS, scn.GetDSStartingLocation().getCardId());
        action.appendEffect(new SuspendCardUntilEndOfTurnEffect(action, flaps));
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
        scn.PassAllResponses();
        return flaps.isSuspended();
    }

    @Test
    public void ManeuveringFlapsAndNickOfTimePreviewMayBeSuspended() {
        assertTrue(flapsCanBeSuspended("2261_3082"));
        assertFalse(flapsCanBeSuspended("1261_82"));
    }

    /** Dark's total power after Luke hits a Stormtrooper with a lightsaber; Light declines Advantage if asked. */
    private float darkPowerAfterDecliningAdvantage(String advantageId) {
        var scn = scenario(new HashMap<>() {{
            put("advantage", advantageId);
            put("luke", "1_19");
            put("saber", "1_155");
        }}, new HashMap<>() {{
            put("stormtrooper", "1_194");
            put("vader", "1_168");
        }});
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(site, scn.GetLSCard("advantage"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        float before = scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), site, scn.DS, false, false);
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassForceUseResponses();
        scn.PassWeaponFireWithDestinyDraw(2);
        assertEquals(advantageId.equals("1220_111"), scn.GetLSAvailableActions().toString().contains("Make opponent's total power"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("stormtrooper").isHit());
        return scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), site, scn.DS, false, false) - before;
    }

    @Test
    public void AdvantageVCardImageReducesPowerWithoutBeingAsked() {
        assertEquals(-2, darkPowerAfterDecliningAdvantage("2220_1111"), 0.001f);
    }

    @Test
    public void AdvantageVCurrentTextMayBeDeclined() {
        assertEquals(0, darkPowerAfterDecliningAdvantage("1220_111"), 0.001f);
    }

    /** The Laser Gate sentence is printed in the Light Side text, so it goes when that text is canceled and stays when only the Dark Side text is. */
    @Test
    public void ConferenceRoomVLaserGateImmunityFollowsTheLightSideText() {
        for (boolean cancelLightSide : new boolean[]{true, false}) {
            var scn = scenario(new HashMap<>(), new HashMap<>() {{
                put("room", "1240_51");
                put("gate", "1240_18");
            }});
            var room = scn.GetDSCard("room");
            var gate = scn.GetDSCard("gate");
            scn.StartGame();
            scn.MoveLocationToTable(room);
            scn.MoveCardsToLocation(room, gate);
            assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), gate, Title.Sabotage));
            scn.ApplyAdHocModifier(new CancelsGameTextOnSideOfLocationModifier(scn.GetDSStartingLocation(), room, cancelLightSide ? scn.LS : scn.DS));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(!cancelLightSide, scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), gate, Title.Sabotage));
        }
    }

    @Test
    public void BattleOrderVSlipCostsThreeForceToDrainUntilBattlePlanIsOnTable() {
        var scn = scenario(new HashMap<>() {{
            put("plan", "1200_28");
        }}, new HashMap<>() {{
            put("order", "1200_20");
            put("trooper", "1_194");
        }});
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        assertEquals(0, scn.game().getModifiersQuerying().getInitiateForceDrainCost(scn.gameState(), site, scn.DS), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        assertEquals(3, scn.game().getModifiersQuerying().getInitiateForceDrainCost(scn.gameState(), site, scn.DS), scn.epsilon);
        // Battle Order steps aside for Battle Plan: one cost of 3, not two
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("plan"));
        assertEquals(3, scn.game().getModifiersQuerying().getInitiateForceDrainCost(scn.gameState(), site, scn.DS), scn.epsilon);
    }
}
