package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Kuat Drive Yards (V) (Legacy Block 4, 1240_33 / 601_193): the Virtual Block 4 sheet text, the latest version. */
public class Card_601_193_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("kdy", "601_193");
                    put("devastator", "1_301");
                    put("destroyer", "1_302");
                    put("mantell", "3_151");
                    put("hoth", "3_143");
                    put("ralltiir", "2_148");
                    put("cantina", "1_290");
                    put("order", "9_96");
                }},
                20,
                20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KuatDriveYardsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("kdy").getBlueprint();
        
        assertEquals("Kuat Drive Yards", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void KuatDriveYardsVHasTheLatestText() {
        var card = GetScenario().GetDSCard("kdy").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertNull(card.getLegacyVersion());
        assertEquals("Deploy on table. Unique (•) Imperial-class Star Destroyers draw one battle destiny if not able to otherwise and are immune to attrition < 4. During your deploy phase, may use 2 Force to [download] a battleground system. We're In Attack Position Now is canceled. (Immune to Alter.)", card.getGameText());
    }

    private float ImmunityToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private int BattleDestinyOf(String ship, boolean withKuatDriveYards) {
        var scn = GetScenario();
        var kdy = scn.GetDSCard("kdy");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard(ship), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(kdy);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, ImmunityToAttritionLessThan(scn, scn.GetDSCard(ship)), scn.epsilon);
        if (withKuatDriveYards) {
            scn.DSPlayCardAndPassResponses(kdy);
            assertInZone(Zone.SIDE_OF_TABLE, kdy);
            assertEquals(ship.equals("devastator") ? 4 : 0, ImmunityToAttritionLessThan(scn, scn.GetDSCard(ship)), scn.epsilon);
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareDSDestiny(4);
        scn.SkipToDamageSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void KuatDriveYardsVGivesUniqueStarDestroyersABattleDestinyAndImmunityToAttritionLessThan4() {
        //test1: Devastator (ability 2) draws no battle destiny without this Effect
        //test2: with it, it draws one and is immune to attrition < 4
        //test3: a non-unique Star Destroyer gets neither
        assertEquals(0, BattleDestinyOf("devastator", false)); //test1
        assertEquals(4, BattleDestinyOf("devastator", true)); //test2
        assertEquals(0, BattleDestinyOf("destroyer", true)); //test3
    }

    @Test
    public void KuatDriveYardsVUses2ForceToDeployABattlegroundSystemOncePerDeployPhase() {
        //test1: a system with Dark Side Force only and a battleground site may not be chosen
        //test2: 2 Force used
        //test3: once per deploy phase, and only during yours
        var scn = GetScenario();
        var kdy = scn.GetDSCard("kdy");
        var hoth = scn.GetDSCard("hoth");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(kdy);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(kdy)); //test3
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(kdy, "Deploy battleground system");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(hoth, scn.GetDSCard("mantell")));
        assertEquals(2, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(hoth);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, hoth);
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test2
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(kdy)); //test3
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(kdy)); //test3
    }

    @Test
    public void KuatDriveYardsVCancelsWereInAttackPositionNow() {
        //test1: being deployed it is canceled
        //test2: on table already, it is canceled when this Effect deploys
        var scn = GetScenario();
        var order = scn.GetDSCard("order");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("kdy"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("devastator")); //an Admiral's Order needs a battleground system you occupy
        scn.MoveCardsToDSHand(order);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(order);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, order); //test1

        scn = GetScenario();
        order = scn.GetDSCard("order");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(order);
        scn.MoveCardsToDSHand(scn.GetDSCard("kdy"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.SIDE_OF_TABLE, order);
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("kdy"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, order); //test2
    }
}
