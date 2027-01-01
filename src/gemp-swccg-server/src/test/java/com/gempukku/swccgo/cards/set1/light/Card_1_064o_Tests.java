package com.gempukku.swccgo.cards.set1.light;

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

/** Sai'torr Kal Fas */
public class Card_1_064o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_64o");
                    put("momaw", "1_20");
                    put("luke", "1_19");
                    put("droid", "1_5");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void SaitorrKalFasPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Sai'torr Kal Fas", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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

    /** Sai'torr Kal Fas as printed may deploy on any character, yours or opponent's; deploys it with this option. */
    private VirtualTableScenario GetDeploying(boolean onWarrior) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("momaw"), scn.GetLSCard("luke"), scn.GetLSCard("droid"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("card"), onWarrior ? "Deploy on warrior" : "Deploy on non-warrior");
        return scn;
    }

    @Test
    public void SaitorrKalFasPrintedGivesNonWarriorWarriorSkill() {
        var scn = GetDeploying(false);
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("droid"), scn.GetLSCard("luke"), scn.GetDSCard("vader")));
        scn.LSChooseCard(scn.GetLSCard("momaw"));
        scn.PassAllResponses();
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("momaw"), Icon.WARRIOR));
        assertEquals(scn.GetLSCard("momaw").getBlueprint().getPower(), scn.GetPower(scn.GetLSCard("momaw")), scn.epsilon);
    }

    @Test
    public void SaitorrKalFasPrintedMakesAnyWarriorPowerPlusOneIncludingOpponents() {
        var scn = GetDeploying(true);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("vader"), scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(6 + 1, scn.GetPower(scn.GetDSCard("vader")));
    }
}
