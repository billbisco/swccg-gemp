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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("belt", "1_40");
                    put("luke", "1_19");
                    put("jawa", "1_12");
                    put("droid", "1_18");
                }},
                new HashMap<>() {{
                    put("bossk", "4_92");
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
    public void TatooineUtilityBeltStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("belt").getBlueprint();

        assertEquals("Tatooine Utility Belt", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    @Test
    public void TatooineUtilityBeltAddsTwoToPowerAndForfeitWhileOnTatooine() {
        var scn = GetScenario();
        var belt = scn.GetLSCard("belt");
        var luke = scn.GetLSCard("luke");
        var jawa = scn.GetLSCard("jawa");
        var droid = scn.GetLSCard("droid");
        var tatooine = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(tatooine, luke, jawa, droid);
        scn.MoveCardsToLSHand(belt);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(belt);
        assertTrue(scn.LSHasCardChoiceAvailable(luke));
        assertTrue(scn.LSHasCardChoiceNotAvailable(droid));
        scn.LSChooseCard(jawa);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(3, scn.GetPower(jawa));
        assertEquals(3, Forfeit(scn, jawa), scn.epsilon);

        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jawa);
        assertEquals(1, scn.GetPower(jawa));
        assertEquals(1, Forfeit(scn, jawa), scn.epsilon);
    }
}
