package com.gempukku.swccgo.cards.set3.light;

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

public class Card_3_025o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wes", "3_25o");
                    put("corvette", "1_140");
                    put("quads", "1_159");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void WesJansonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wes").getBlueprint();

        assertEquals("Wes Janson", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUNNER);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    /** The weapon destiny total is the drawn number, 1 more from Quad Laser Cannon against a starfighter, and what Wes adds. */
    private boolean HitsTieWithDestiny(int destiny, boolean asPassenger, boolean withWedge) {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, corvette, tie);
        scn.AttachCardsTo(corvette, scn.GetLSCard("quads"));
        if (asPassenger)
            scn.BoardAsPassenger(corvette, scn.GetLSCard("wes"));
        if (withWedge)
            scn.BoardAsPassenger(corvette, scn.GetLSCard("wedge"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("quads"), "Fire");
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        return tie.isHit();
    }

    @Test
    public void WesJansonAddsOneToWeaponDestinyOfAStarshipHeIsAPassengerOnOrThreeWithWedge() {
        //test1: no Wes; test2: Wes adds 1; test3: Wes adds only 1; test4: Wes adds 3 with Wedge
        assertFalse(HitsTieWithDestiny(2, false, true)); //test1
        assertTrue(HitsTieWithDestiny(2, true, false)); //test2
        assertFalse(HitsTieWithDestiny(1, true, false)); //test3
        assertTrue(HitsTieWithDestiny(0, true, true)); //test4
    }
}
