package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_9_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sullust", "9_60");
                    put("moncal", "9_59");
                    put("kessel", "1_126");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("ds2", "9_142");
                    put("endor", "8_157");
                    put("tie", "1_303");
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

    /** Force the X-wing uses to move between the two systems. */
    private int MoveCost(PhysicalCardImpl from, PhysicalCardImpl to, VirtualTableScenario scn) {
        var sullust = scn.GetLSCard("sullust");
        var moncal = scn.GetLSCard("moncal");
        var kessel = scn.GetLSCard("kessel");
        var xwing = scn.GetLSCard("xwing");
        var endor = scn.GetDSCard("endor");
        scn.StartGame();
        for (var system : new PhysicalCardImpl[] {sullust, moncal, kessel, endor, scn.GetDSCard("ds2")})
            scn.MoveLocationToTable(system);
        scn.GetDSCard("ds2").setSystemOrbited("Endor");
        scn.MoveCardsToLocation(from, xwing);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(xwing, to);
        scn.PassAllResponses();
        assertAtLocation(to, xwing);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void SullustDarkSideStarshipsDeployForOneMoreHere() {
        var scn = GetScenario();
        for (var name : new String[] {"sullust", "kessel"}) {
            scn = GetScenario();
            var tie = scn.GetDSCard("tie");
            var system = scn.GetLSCard(name);
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("sullust"));
            scn.MoveLocationToTable(scn.GetLSCard("kessel"));
            scn.MoveCardsToDSHand(tie);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCard(tie);
            scn.DSChooseCard(system);
            scn.PassAllResponses();
            assertEquals(name.equals("sullust") ? 3 : 2, force - scn.GetDSForcePileCount());
        }
    }

    @Test
    public void SullustLightSideMovesStarshipForOneLessToOrFromMonCalamariAndSystemDeathStarIIOrbits() {
        var scn = GetScenario();
        //test1: from here to Mon Calamari and back
        //test2: to Endor, which Death Star II orbits
        //test3: to another system
        assertEquals(0, MoveCost(scn.GetLSCard("sullust"), scn.GetLSCard("moncal"), scn)); //test1
        scn = GetScenario();
        assertEquals(0, MoveCost(scn.GetLSCard("moncal"), scn.GetLSCard("sullust"), scn)); //test1
        scn = GetScenario();
        assertEquals(1, MoveCost(scn.GetLSCard("sullust"), scn.GetDSCard("endor"), scn)); //test2: Endor itself adds 1
        scn = GetScenario();
        assertEquals(1, MoveCost(scn.GetLSCard("sullust"), scn.GetLSCard("kessel"), scn)); //test3
    }

    @Test
    public void SullustStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sullust").getBlueprint();

        assertEquals("Sullust", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("sullust")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("sullust")));
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(7, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }
}
