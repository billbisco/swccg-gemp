package com.gempukku.swccgo.cards.set9.dark;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Major Mianda */
public class Card_9_114_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("card", "9_114");
                    put("scythe", "9_169");
                    put("cannon", "2_158");
                    put("lambda", "8_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MajorMiandaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Major Mianda", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
        }});
    }

    @Test
    public void MajorMiandaAddsThreeToPowerOfTIEOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetDSCard("scythe"), scn.GetDSCard("lambda"));
        scn.BoardAsPilot(scn.GetDSCard("scythe"), scn.GetDSCard("card"));
        assertEquals(1 + 3, scn.GetPower(scn.GetDSCard("scythe")));
        scn.BoardAsPilot(scn.GetDSCard("lambda"), scn.GetDSCard("card"));
        assertEquals(2, scn.GetPower(scn.GetDSCard("lambda")));
    }
    /** Major Mianda's TIE/ln fires at an X-wing (defense value 4) with this destiny; says whether it was hit. */
    private boolean IsHit(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetDSCard("scythe"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("scythe"), scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("scythe"), scn.GetDSCard("cannon"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("yavin"));
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        return scn.GetLSCard("xwing").isHit();
    }

    @Test
    public void MajorMiandaAddsTwoToTotalWeaponDestinyOfTIElnHePilots() {
        assertTrue(IsHit(3));
        assertFalse(IsHit(2));
    }
}
