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

public class Card_1_176_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("artoo", "6_3");
                }},
                new HashMap<>() {{
                    put("trevagg", "1_176");
                    put("dark", "8_161");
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
    public void FeltipernTrevaggStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("trevagg").getBlueprint();

        assertEquals("Feltipern Trevagg", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.TAX_COLLECTOR);
        }});
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
    }

    private void readyForBattle(VirtualTableScenario scn, int force) {
        var dark = scn.GetDSCard("dark");
        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, scn.GetDSCard("trevagg"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.BATTLE);
    }


    @Test
    public void FeltipernTrevaggMakesBattlesHereCostOneForceForEachForceIconPresent() {
        var scn = GetScenario();
        var dark = scn.GetDSCard("dark");
        readyForBattle(scn, 3); //two Dark Side and one Light Side icon
        int force = scn.GetLSForcePileCount();
        scn.LSInitiateBattle(dark);
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void FeltipernTrevaggStopsABattleThePlayerCannotAfford() {
        var scn = GetScenario();
        var dark = scn.GetDSCard("dark");
        readyForBattle(scn, 2);
        assertFalse(scn.LSCanInitiateBattle(dark));
    }

    @Test
    public void FeltipernTrevaggDoesNothingWithADroidPresent() {
        var scn = GetScenario();
        var dark = scn.GetDSCard("dark");
        var artoo = scn.GetLSCard("artoo");
        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, scn.GetDSCard("trevagg"), scn.GetLSCard("luke"), artoo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.LSInitiateBattle(dark);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void FeltipernTrevaggTaxesYourOwnBattlesToo() {
        var scn = GetScenario();
        var dark = scn.GetDSCard("dark");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, scn.GetDSCard("trevagg"), scn.GetLSCard("luke"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSInitiateBattle(dark);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }
}
