package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_085_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("baby", "1_85");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("advanced", "1_303");
                    put("cannon", "1_313");
                    put("kessel", "1_288");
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
    public void HearMeBabyHoldTogetherStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("baby").getBlueprint();

        assertEquals("Hear Me Baby, Hold Together", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private boolean xwingIsHit(VirtualTableScenario scn, boolean playInterrupt) {
        var baby = scn.GetLSCard("baby");
        var xwing = scn.GetLSCard("xwing");
        var advanced = scn.GetDSCard("advanced");
        var cannon = scn.GetDSCard("cannon");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, advanced, xwing);
        scn.AttachCardsTo(advanced, cannon);
        scn.MoveCardsToLSHand(baby);
        scn.DSActivateForceCheat(2);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, kessel);
        //destiny 5 + 1 exceeds the X-wing's maneuver of 4; 2 less does not
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(xwing);
        scn.PassForceUseResponses();
        if (playInterrupt) {
            scn.LSPlayCard(baby);
        }
        scn.PassAllResponses();
        if (playInterrupt) {
            assertInZone(Zone.USED_PILE, baby);
        }
        return xwing.isHit();
    }

    @Test
    public void HearMeBabyHoldTogetherSubtractsTwoFromStarshipWeaponDestinyTargetingYourStarship() {
        var scn = GetScenario();
        assertFalse(xwingIsHit(scn, true));
        assertTrue(xwingIsHit(GetScenario(), false));
    }
}
