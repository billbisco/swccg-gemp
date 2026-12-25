package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_1_159o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cannon", "1_159o");
                    put("corvette", "1_140");
                    put("falcon", "1_143");
                    put("xwing", "1_146");
                    put("han", "1_11");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("victory", "2_155");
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
    public void QuadLaserCannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cannon").getBlueprint();

        assertEquals("Quad Laser Cannon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_CAPITALS);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void QuadLaserCannonPrintedUsesTwoForceToDeployOnCorellianCorvetteOrFalcon() {
        var scn = GetScenario();
        var cannon = scn.GetLSCard("cannon");
        var corvette = scn.GetLSCard("corvette");
        var falcon = scn.GetLSCard("falcon");
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, corvette, falcon, xwing);
        scn.MoveCardsToLSHand(cannon);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(cannon);
        assertTrue(scn.LSHasCardChoicesAvailable(corvette, falcon));
        assertTrue(scn.LSHasCardChoiceNotAvailable(xwing));
        scn.LSChooseCard(corvette);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(corvette, cannon));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    private boolean hits(VirtualTableScenario scn, String ship, int destiny) {
        var cannon = scn.GetLSCard("cannon");
        var corvette = scn.GetLSCard("corvette");
        var kessel = scn.GetLSCard("kessel");
        var target = scn.GetDSCard(ship);

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, corvette, target);
        scn.AttachCardsTo(corvette, cannon);
        scn.LSActivateForceCheat(2);
        scn.StartBattleAndSkipToWeaponsSegment(kessel);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(cannon, "Fire");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return target.isHit();
    }

    @Test
    public void QuadLaserCannonPrintedAddsOneAgainstStarfighterOnly() {
        var scn = GetScenario();
        //TIE Fighter: maneuver 3; Victory-Class Star Destroyer: armor 5
        assertFalse(hits(scn, "tie", 2));
        assertTrue(hits(GetScenario(), "tie", 3));
        assertFalse(hits(GetScenario(), "victory", 5));
        assertTrue(hits(GetScenario(), "victory", 6));
    }
}
