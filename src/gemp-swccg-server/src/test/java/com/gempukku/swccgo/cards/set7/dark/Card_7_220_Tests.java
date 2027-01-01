package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Alert My Star Destroyer! */
public class Card_7_220_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("alert", "7_220"); // Alert My Star Destroyer!
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("destroyer2", "1_302"); // Imperial-Class Star Destroyer
                    put("admiral", "9_97"); // Admiral Chiraneau
                    put("pilot", "1_180"); // Imperial Pilot
                    put("moff", "1_179"); // Grand Moff Tarkin
                    put("maul", "11_54"); // Darth Maul
                    put("flagship", "4_122"); // Flagship
                    put("tatooine", "1_289"); // Tatooine
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AlertMyStarDestroyerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("alert").getBlueprint();

        assertEquals("Alert My Star Destroyer!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Immune to any attrition, not only to attrition less than some number. */
    private boolean isImmuneToAllAttrition(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card) == Float.MAX_VALUE;
    }

    /** The character shuttles from Docking Bay 94 to an Imperial-Class Star Destroyer at Tatooine in Dark's move phase. */
    private VirtualTableScenario GetShuttleScenario(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard(character));
        scn.MoveCardsToDSHand(scn.GetDSCard("alert"), scn.GetDSCard("flagship"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard(character), "Shuttle");
        scn.DSChooseCard(scn.GetDSCard("destroyer"));
        scn.DSChoose("Pilot");
        return scn;
    }

    @Test
    public void AlertMyStarDestroyerDeploysOnAdmiralMoffOrDarkJediJustShuttled() {
        for (String name : new String[]{"admiral", "moff", "maul"}) {
            var scn = GetShuttleScenario(name);
            var alert = scn.GetDSCard("alert");
            while (!(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(alert)))
                scn.PlayerPass(scn.GetDecidingPlayer());
            scn.DSPlayCard(alert);
            scn.DSChooseCard(scn.GetDSCard(name));
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(scn.GetDSCard(name), alert));
            assertTrue(isImmuneToAllAttrition(scn, scn.GetDSCard("destroyer")));
        }
    }

    @Test
    public void AlertMyStarDestroyerDoesNotDeployOnOtherCharacters() {
        var scn = GetShuttleScenario("pilot");
        while (!scn.AwaitingLSMovePhaseActions()) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("alert")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.IsAboard(scn.GetDSCard("destroyer"), scn.GetDSCard("pilot")));
        assertInHand(scn.GetDSCard("alert"));
    }

    @Test
    public void AlertMyStarDestroyerAffectsOnlyThatStarshipAndIsLostWhenCharacterLeavesIt() {
        var scn = GetShuttleScenario("admiral");
        var alert = scn.GetDSCard("alert");
        var admiral = scn.GetDSCard("admiral");
        var destroyer = scn.GetDSCard("destroyer");
        var destroyer2 = scn.GetDSCard("destroyer2");
        while (!(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(alert)))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(alert);
        scn.DSChooseCard(admiral);
        scn.PassAllResponses();
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), destroyer2);
        assertTrue(isImmuneToAllAttrition(scn, destroyer));
        assertFalse(isImmuneToAllAttrition(scn, destroyer2));

        // Flagship prints a deploy cost of 2
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(admiral, alert));
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("flagship"));
        assertTrue(scn.DSHasCardChoicesAvailable(destroyer, destroyer2));
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(destroyer, scn.GetDSCard("flagship")));
        assertEquals(force, scn.GetDSForcePileCount());

        scn.MoveCardsToLocation(scn.GetDSCard("bay"), admiral);
        scn.SkipToPhase(Phase.BATTLE);
        assertInZone(Zone.TOP_OF_LOST_PILE, alert);
        assertFalse(isImmuneToAllAttrition(scn, destroyer));
    }
}
