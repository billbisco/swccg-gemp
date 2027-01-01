package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_6_089o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("weapon", "6_89o");
                    put("bearer", "1_30");
                }},
                new HashMap<>() {{
                    put("armored", "105_4");
                    put("unarmored", "105_4");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void MosEisleyBlasterLightPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("weapon").getBlueprint();

        assertEquals("Mos Eisley Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    /** The weapon is fired at the target; the destiny drawn is given. */
    private VirtualTableScenario Fire(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bearer"), scn.GetDSCard(target));
        scn.AttachCardsTo(scn.GetLSCard("bearer"), scn.GetLSCard("weapon"));
        scn.EnsureLSForcePile(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("weapon"));
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertEquals(force - 0, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void MosEisleyBlasterLightPrintedReducesForfeitByTwoWhenTotalIsGreaterThanAbilityWhateverTheArmor() {
        var scn = Fire("armored", 1);
        assertTrue(scn.GetDefense(scn.GetDSCard("armored")) > scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetDSCard("armored")));
        assertEquals(scn.GetDSCard("armored").getBlueprint().getForfeit() - 2, scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetDSCard("armored")), scn.epsilon);
    }

    @Test
    public void MosEisleyBlasterLightPrintedMissesWhenTotalEqualsAbility() {
        var scn = Fire("unarmored", 0);
        assertEquals(scn.GetDSCard("unarmored").getBlueprint().getForfeit(), scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetDSCard("unarmored")), scn.epsilon);
    }
}
