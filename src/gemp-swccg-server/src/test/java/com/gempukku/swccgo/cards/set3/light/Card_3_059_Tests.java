package com.gempukku.swccgo.cards.set3.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_3_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bay", "3_59");
                    put("other", "12_74");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("imperial", "1_194");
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
    public void EchoDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bay").getBlueprint();

        assertEquals("Hoth: Echo Docking Bay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("bay")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    /** Force used by a docking bay transit of the given character, which starts at the first docking bay. */
    private int GetTransitCost(String player, String from, String to) {
        var scn = GetScenario();
        boolean light = player.equals(scn.LS);
        var mover = light ? scn.GetLSCard("trooper") : scn.GetDSCard("imperial");
        var fromBay = scn.GetLSCard(from);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("other"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(fromBay, mover);
        scn.SkipToNextTurn(player);
        scn.ActivateForceCheat(player, 12);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetForcePile(player).size();
        if (light) {
            scn.LSUseCardAction(fromBay, "ransit");
            scn.LSChooseCard(scn.GetLSCard(to));
            scn.LSChooseCard(mover);
        } else {
            scn.DSUseCardAction(fromBay, "ransit");
            scn.DSChooseCard(scn.GetLSCard(to));
            scn.DSChooseCard(mover);
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard(to), mover);
        return force - scn.GetForcePile(player).size();
    }

    @Test
    public void EchoDockingBayTransitCostsFollowEachSidesText() {
        //test1: Light Side from here 1; test2: Dark Side from here 3; test3: Dark Side to here, the other bay's 2 plus 4; test4: Light Side pays only the other bay's 1
        assertEquals(1, GetTransitCost(VirtualTableScenario.LS, "bay", "other")); //test1
        assertEquals(3, GetTransitCost(VirtualTableScenario.DS, "bay", "other")); //test2
        assertEquals(6, GetTransitCost(VirtualTableScenario.DS, "other", "bay")); //test3
        assertEquals(1, GetTransitCost(VirtualTableScenario.LS, "other", "bay")); //test4
    }
}
