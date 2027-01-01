package com.gempukku.swccgo.cards.set601.dark;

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

public class Card_601_210_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("onyx", "601_210");
                    put("kad", "601_1");
                    put("shield", "13_84");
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
    public void Onyx2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("onyx").getBlueprint();

        assertEquals("Onyx 2", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
            add(Icon.DEATH_STAR_II);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ONYX_SQUADRON);
        }});
    }

    @Test
    public void Onyx2DeploysAsReactWithoutADefensiveShield() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var onyx = scn.GetDSCard("onyx");
        var kad = scn.GetDSCard("kad");
        var shield = scn.GetDSCard("shield");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(kad);
        scn.StackCardsOn(kad, true, shield);
        scn.MoveCardsToLocation(lsSite, xwing);
        scn.MoveCardsToDSHand(onyx);
        scn.DSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(lsSite);
        scn.DSPlayCard(onyx);
        scn.PassAllResponses();
        scn.DSChooseCard(lsSite);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(onyx));
        scn.PassAllResponses();
        assertAtLocation(lsSite, onyx);
        assertTrue(scn.IsStackedOn(kad, shield));
    }

    @Test
    public void Onyx2MayPlayADefensiveShieldFromUnderStartingEffectWhenDeployed() {
        var scn = GetScenario();
        var onyx = scn.GetDSCard("onyx");
        var kad = scn.GetDSCard("kad");
        var shield = scn.GetDSCard("shield");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(kad);
        scn.StackCardsOn(kad, true, shield);
        scn.MoveCardsToDSHand(onyx);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(onyx);
        scn.DSChooseCard(dsSite);
        scn.PassResponses("Use");
        scn.LSPass();
        scn.DSUseCardAction(onyx, "Play a Defensive Shield");
        scn.DSChooseCard(shield);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }
}
