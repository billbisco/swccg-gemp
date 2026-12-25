package com.gempukku.swccgo.cards.set9.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bay", "9_57");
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
    public void HomeOneDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bay").getBlueprint();

        assertEquals("Home One: Docking Bay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("bay")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.STARSHIP_SITE);
            add(Icon.MOBILE);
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
    public void HomeOneDockingBayTransitCostsFollowEachSidesText() {
        //test1: Light Side free from here; test2: Dark Side 7 from here; test3: Dark Side +9 to here; test4: Light Side pays only the other bay's 1
        assertEquals(0, GetTransitCost(VirtualTableScenario.LS, "bay", "other")); //test1
        assertEquals(7, GetTransitCost(VirtualTableScenario.DS, "bay", "other")); //test2
        assertEquals(11, GetTransitCost(VirtualTableScenario.DS, "other", "bay")); //test3
        assertEquals(1, GetTransitCost(VirtualTableScenario.LS, "other", "bay")); //test4
    }

    @Test
    public void HomeOneDockingBayKeepsOpponentFromMovingHereOnlyWhileLightSideOccupies() {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");
        var other = scn.GetLSCard("other");
        var trooper = scn.GetLSCard("trooper");
        var imperial = scn.GetDSCard("imperial");

        scn.StartGame();
        scn.MoveLocationToTable(other);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(other, imperial);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSCardActionAvailable(other, "ransit"));
        scn.MoveCardsToLocation(bay, trooper);
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(other, "ransit"));
    }
}
