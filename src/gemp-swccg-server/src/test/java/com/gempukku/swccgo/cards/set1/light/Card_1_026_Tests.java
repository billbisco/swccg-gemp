package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guard", "1_26");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("mos", "1_295");
                }},
                40, 40,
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
    public void RebelGuardStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("guard").getBlueprint();

        assertEquals("Rebel Guard", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUARD);
        }});
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
    }

    @Test
    public void RebelGuardIsPowerPlusFourWhenDefendingABattle() {
        var scn = GetScenario();
        var guard = scn.GetLSCard("guard");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, guard, trooper);
        assertEquals(0, scn.GetPower(guard));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(4, scn.GetPower(guard));
    }

    @Test
    public void RebelGuardHasNoBonusWhenYouInitiateTheBattle() {
        var scn = GetScenario();
        var guard = scn.GetLSCard("guard");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, guard, luke, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(0, scn.GetPower(guard));
    }

    @Test
    public void RebelGuardCannotMove() {
        var scn = GetScenario();
        var guard = scn.GetLSCard("guard");
        var rebel = scn.GetLSCard("rebel");
        var mos = scn.GetDSCard("mos");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), guard, rebel);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(rebel));
        assertFalse(scn.LSMoveAvailable(guard));
    }
}
