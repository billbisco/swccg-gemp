package com.gempukku.swccgo.cards.set601.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_089_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("juno", "601_89");
                    put("galen", "601_81");
                    put("blaster", "12_188");
                    put("back", "7_268");
                    put("other", "1_194");
                    put("destroyer", "1_302");
                    put("tatooine", "1_289");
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
    public void JunoEclipseBlackLeaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("juno").getBlueprint();

        assertEquals("Juno Eclipse, Black Leader", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertTrue(card.isLegacy());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    @Test
    public void JunoEclipseBlackLeaderDeploysForOneLessToStarshipsAndAddsThreeToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var juno = scn.GetDSCard("juno");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        scn.MoveCardsToDSHand(juno);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(juno);
        scn.DSChooseCard(destroyer);
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertEquals(11, scn.GetPower(destroyer));
    }

    @Test
    public void JunoEclipseBlackLeaderAddsOneBattleDestinyWhileWithGalenAtASite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var juno = scn.GetDSCard("juno");
        var galen = scn.GetDSCard("galen");
        var blaster = scn.GetDSCard("blaster");
        var other = scn.GetDSCard("other");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, juno, other, trooper);
        assertTrue(scn.game().getModifiersQuerying().isMatchingPair(scn.gameState(), juno, blaster));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), juno), scn.epsilon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.MoveCardsToLocation(dsSite, galen);
        assertEquals(2, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void JunoEclipseBlackLeaderRetrievesACardWithBackInTitleForTwoForce() {
        var scn = GetScenario();
        var juno = scn.GetDSCard("juno");
        var back = scn.GetDSCard("back");
        var other = scn.GetDSCard("other");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, juno);
        scn.MoveCardsToTopOfDSLostPile(back, other);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(juno, "Retrieve");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(back);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertEquals(1, scn.GetDSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, other);
    }
}
