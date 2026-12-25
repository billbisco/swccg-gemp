package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Feltipern Trevagg (printed) */
public class Card_1_176o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("eg4", "3_8"); // EG-4 (Eegee-Four)
                }},
                new HashMap<>() {{
                    put("card", "1_176o"); // ?
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FeltipernTrevaggPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Feltipern Trevagg", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.GOTAL, card.getSpecies());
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
    }
    /** Light Side initiates battle at Trevagg's site, which has 1 Light and 1 Dark Force icon; returns the Force used. */
    private int GetBattleCost(boolean withDroid) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        if (withDroid) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("eg4"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        int force = scn.GetLSForcePileCount();
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void FeltipernTrevaggPrintedMakesBattleHereCostTotalForceIconsUnlessDroidPresent() {
        var scn = GetScenario();
        scn.StartGame();
        int icons = scn.GetLSIconsOnLocation(scn.GetLSStartingLocation()) + scn.GetDSIconsOnLocation(scn.GetLSStartingLocation());
        assertEquals(icons, GetBattleCost(false));
        assertEquals(1, GetBattleCost(true));
    }
}
