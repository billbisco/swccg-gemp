package com.gempukku.swccgo.cards.set1104.dark;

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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1104_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bay", "3_59");
                }},
                new HashMap<>() {{
                    put("onearm", "1104_42");
                    put("wampa", "3_93");
                    put("cave", "3_150");
                    put("ridge", "3_149");
                }},
                10, 10,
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
    public void OneArmStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("onearm").getBlueprint();

        assertEquals("One-Arm", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getFerocity(), scn.epsilon);
        assertEquals(4, card.getSpecialDefenseValue(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.WAMPA);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.CREATURE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void OneArmDeploysToWampaCaveAndMakesOtherWampasFerocityPlusTwo() {
        var scn = GetScenario();
        var onearm = scn.GetDSCard("onearm");
        var wampa = scn.GetDSCard("wampa");
        var cave = scn.GetDSCard("cave");

        scn.StartGame();
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToDSHand(onearm);
        scn.EnsureDSForcePile(6);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(onearm));
        scn.DSPlayCard(onearm);
        scn.DSChooseCard(cave);
        scn.PassAllResponses();
        assertAtLocation(cave, onearm);

        scn.MoveCardsToLocation(cave, wampa);
        assertEquals(5f, scn.game().getModifiersQuerying().getFerocity(scn.gameState(), wampa, 0f), scn.epsilon);
    }

    @Test
    public void OneArmDeploysOnlyToAMarkerSite() {
        var scn = GetScenario();
        var onearm = scn.GetDSCard("onearm");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveCardsToDSHand(onearm);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(onearm);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("bay")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("ridge"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("ridge"), onearm);
    }

    @Test
    public void OneArmMakesOtherWampasFerocityAndDefenseValuePlusTwoAndAllWampasSelective() {
        var scn = GetScenario();
        var onearm = scn.GetDSCard("onearm");
        var wampa = scn.GetDSCard("wampa");
        var modifiers = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("cave"));
        scn.MoveCardsToLocation(scn.GetDSCard("ridge"), wampa);
        assertEquals(3, scn.GetDefense(wampa));
        assertEquals(0, scn.GetIconCount(wampa, Icon.SELECTIVE_CREATURE));
        scn.MoveCardsToLocation(scn.GetDSCard("cave"), onearm);
        assertEquals(5, scn.GetDefense(wampa));
        assertEquals(5, modifiers.getFerocity(scn.gameState(), wampa, 0f), scn.epsilon);
        assertEquals(4, scn.GetDefense(onearm));
        assertEquals(1, scn.GetIconCount(wampa, Icon.SELECTIVE_CREATURE));
        assertEquals(1, scn.GetIconCount(onearm, Icon.SELECTIVE_CREATURE));
        assertEquals(0, scn.GetIconCount(wampa, Icon.PRESENCE));
    }

    @Test
    public void OneArmDeploysWampaCaveFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        var onearm = scn.GetDSCard("onearm");
        var cave = scn.GetDSCard("cave");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveCardsToLocation(scn.GetDSCard("ridge"), onearm);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(cave);
        scn.DSUseCardAction(onearm, "Deploy Wampa Cave");
        scn.PassAllResponses();
        scn.DSChooseCard(cave);
        scn.PassAllResponses();
        scn.DSChoose("Right");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, cave);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(onearm, "Deploy Wampa Cave"));
    }
}
