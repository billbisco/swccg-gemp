package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_601_252_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red8", "601_252");
                    put("afa", "200_35");
                    put("shield", "13_8");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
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
    public void Red8StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("red8").getBlueprint();

        assertEquals("Red 8", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertTrue(card.isLegacy());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    @Test
    public void Red8DeploysAsReactWithoutADefensiveShield() {
        var scn = GetScenario();
        var red8 = scn.GetLSCard("red8");
        var afa = scn.GetLSCard("afa");
        var shield = scn.GetLSCard("shield");
        var tie = scn.GetDSCard("tie");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(afa);
        scn.StackCardsOn(afa, true, shield);
        scn.MoveCardsToLocation(dsSite, tie);
        scn.MoveCardsToLSHand(red8);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(dsSite);
        scn.LSPlayCard(red8);
        scn.PassAllResponses();
        scn.LSChooseCard(dsSite);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(red8));
        scn.PassAllResponses();
        assertAtLocation(dsSite, red8);
        assertTrue(scn.IsStackedOn(afa, shield));
    }

    @Test
    public void Red8MayPlayADefensiveShieldFromUnderStartingEffectWhenDeployed() {
        var scn = GetScenario();
        var red8 = scn.GetLSCard("red8");
        var afa = scn.GetLSCard("afa");
        var shield = scn.GetLSCard("shield");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(afa);
        scn.StackCardsOn(afa, true, shield);
        scn.MoveCardsToLSHand(red8);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(red8);
        scn.LSChooseCard(dsSite);
        scn.PassResponses("Use");
        scn.DSPass();
        scn.LSUseCardAction(red8, "Play a Defensive Shield");
        scn.LSChooseCard(shield);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }
}
