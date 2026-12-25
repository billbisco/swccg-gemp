package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Ket Maliss */
public class Card_1_221o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "1_221o");
                    put("labria", "1_184");
                    put("tagge", "1_178");
                    put("droid", "1_188");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void KetMalissPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ket Maliss", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    /** Ket Maliss as printed may deploy on any character, yours or opponent's; deploys it with this option. */
    private VirtualTableScenario GetDeploying(boolean onWarrior) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("labria"), scn.GetDSCard("tagge"), scn.GetDSCard("droid"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("card"), onWarrior ? "Deploy on warrior" : "Deploy on non-warrior");
        return scn;
    }

    @Test
    public void KetMalissPrintedGivesNonWarriorWarriorSkill() {
        var scn = GetDeploying(false);
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("droid"), scn.GetLSCard("luke"), scn.GetDSCard("tagge")));
        scn.DSChooseCard(scn.GetDSCard("labria"));
        scn.PassAllResponses();
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("labria"), Icon.WARRIOR));
        assertEquals(1, scn.GetPower(scn.GetDSCard("labria")));
    }

    @Test
    public void KetMalissPrintedMakesAnyWarriorPowerPlusOneIncludingOpponents() {
        var scn = GetDeploying(true);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("tagge"), scn.GetLSCard("luke")));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(3 + 1, scn.GetPower(scn.GetLSCard("luke")));
    }
}
