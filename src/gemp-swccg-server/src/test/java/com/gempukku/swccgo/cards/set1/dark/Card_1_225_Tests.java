package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1_225_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("molator", "1_225");
                    put("tarkin", "1_179");
                    put("stormtrooper", "1_194");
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
    public void MolatorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("molator").getBlueprint();

        assertEquals("Molator", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEJARIK);
            add(Keyword.HOLOGRAM);
        }});
    }

    /** Dark Side battles with ability 4 present and uses the given amount of Force for Molator. */
    private VirtualTableScenario GetBattle(int force) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("molator"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSCard("stormtrooper"), scn.GetLSCard("trooper"));
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        if (force > 0) {
            int power = scn.GetDSTotalPower();
            int pile = scn.GetDSForcePileCount();
            scn.DSUseCardAction(scn.GetDSCard("molator"));
            assertEquals("4", scn.DSGetFirstADParam("max"));
            scn.DSDecided(force);
            scn.PassAllResponses();
            assertEquals(power + force, scn.GetDSTotalPower());
            assertEquals(pile - force, scn.GetDSForcePileCount());
        }
        scn.SkipToPowerSegment();
        return scn;
    }

    @Test
    public void MolatorAddsOneToTotalPowerForEachForceUsedAndThatAbilityDrawsNoDestiny() {
        var scn = GetBattle(1);
        assertFalse(scn.DSDecisionAvailable("battle destiny?"));
    }

    @Test
    public void MolatorMayBeDeclinedToKeepBattleDestiny() {
        var scn = GetBattle(0);
        assertTrue(scn.DSDecisionAvailable("battle destiny?"));
    }
}
