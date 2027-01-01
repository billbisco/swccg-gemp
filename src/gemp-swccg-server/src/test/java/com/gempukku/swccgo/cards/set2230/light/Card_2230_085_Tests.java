package com.gempukku.swccgo.cards.set2230.light;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Commando Training (V) (Virtual Block 3 sheet, Dec 2009), a version of 1230_85. */
public class Card_2230_085_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("training", "2230_85");
                    put("captainHan", "5_1");
                    put("solo", "8_15");
                    put("yavinTrooper", "7_51");
                    put("jedi", "9_24");
                    put("threepio", "8_31");
                    put("ben", "7_4");
                    put("vb4", "1240_90");
                    put("other", "1_62");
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
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CommandoTrainingStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("training").getBlueprint();
        assertEquals("Commando Training", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void deployPhaseWith(VirtualTableScenario scn, boolean withTraining, String handKey) {
        scn.StartGame();
        if (withTraining) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("training"));
        }
        if (handKey != null) {
            scn.MoveCardsToLSHand(scn.GetLSCard(handKey));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        for (int i = 1; i <= 8; i++) {
            scn.MoveCardsToTopOfLSForcePile(scn.GetLSFiller(i));
        }
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private boolean captainHanMayDeployToMarketplace(VirtualTableScenario scn, boolean withTraining) {
        deployPhaseWith(scn, withTraining, "captainHan");
        scn.LSDeployCard(scn.GetLSCard("captainHan"));
        return scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation());
    }

    @Test
    public void CommandoTrainingRebelsIgnoreLocationDeploymentRestrictionsInTheirGameText() {
        var scn = GetScenario();
        assertTrue(captainHanMayDeployToMarketplace(scn, true));
    }

    @Test
    public void CommandoTrainingTheRestrictionAppliesWithoutIt() {
        var scn = GetScenario();
        assertFalse(captainHanMayDeployToMarketplace(scn, false));
    }

    @Test
    public void CommandoTrainingRebelsIgnorePowerMinusOneInTheirGameText() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("yavinTrooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.SkipToLSTurn();
        int power = scn.GetPower(trooper);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("training"));
        assertEquals(power + 1, scn.GetPower(trooper));
    }

    private int forceUsedToDeployTo(VirtualTableScenario scn, boolean withTraining, String key) {
        deployPhaseWith(scn, withTraining, key);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(key));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void CommandoTrainingRebelsApplyTheirEndorDeploymentModifiersAnywhere() {
        var scn = GetScenario();
        assertEquals(6 - 2, forceUsedToDeployTo(scn, true, "solo"));
    }

    @Test
    public void CommandoTrainingEndorModifiersOnlyApplyOnEndorWithoutIt() {
        var scn = GetScenario();
        assertEquals(6, forceUsedToDeployTo(scn, false, "solo"));
    }

    @Test
    public void CommandoTrainingAppliesToYourSeeThreepio() {
        var scn = GetScenario();
        assertEquals(4 - 2, forceUsedToDeployTo(scn, true, "threepio"));
    }

    @Test
    public void CommandoTrainingDoesNotApplyToADeathStarTwoJedi() {
        var scn = GetScenario();
        assertEquals(8, forceUsedToDeployTo(scn, true, "jedi"));
    }

    @Test
    public void CommandoTrainingBenKenobiIsDeployPlusOne() {
        var scn = GetScenario();
        var ben = scn.GetLSCard("ben");
        scn.StartGame();
        scn.SkipToLSTurn();
        int cost = scn.GetDeployCost(ben);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("training"));
        assertEquals(cost + 1, scn.GetDeployCost(ben));
    }

    @Test
    public void CommandoTrainingDeploysAVirtualBlockFourEffectOncePerGame() {
        var scn = GetScenario();
        var training = scn.GetLSCard("training");
        var vb4 = scn.GetLSCard("vb4");
        deployPhaseWith(scn, true, null);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("other"), vb4);
        scn.LSUseCardAction(training, "Virtual Block 4");
        scn.PassAllResponses();
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("other")));
        scn.LSChooseCard(vb4);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, vb4);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(training, "Virtual Block 4"));
    }

    /** The card search shows the whole Reserve Deck; is this card one that may be chosen? */
    private boolean selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; i++) {
            if (shown[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("version", "2230_85");
                    put("current", "1230_85");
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
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CommandoTrainingIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetLSCard("current").getBlueprint(), scn.GetLSCard("version").getBlueprint(),
                "Deploy on table. Ben Kenobi is deploy +1. Your C-3PO, Lando, and Rebels (except [Death Star II] Jedi) ignore location deployment restrictions (and 'power -1' in their game text) and apply their Endor deployment modifiers at any location. Once per game, may deploy a [Virtual Block 4] Effect from Reserve Deck; reshuffle. (Immune to Alter.)",
                "1230_85", "", LocalDate.of(2009, 12, 7), LocalDate.of(2010, 6, 28));
    }

    @Test
    public void CommandoTrainingAndItsCurrentPrintingAreTheSameUniqueCard() {
        var scn = GetVersionScenario();
        var version = scn.GetLSCard("version");
        var current = scn.GetLSCard("current");
        scn.StartGame();
        assertFalse(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
        scn.MoveCardsToLSSideOfTable(version);
        assertTrue(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
    }
}
