package com.gempukku.swccgo.cards.set7.dark;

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

public class Card_7_282_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("bay", "7_282");
                    put("other", "12_166");
                    put("imperial", "1_194");
                    put("imperial2", "1_194");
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
    public void ExecutorDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bay").getBlueprint();

        assertEquals("Executor: Docking Bay", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("bay")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.STARSHIP_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    /** Force used by a docking bay transit of the given character, which starts at the first docking bay. */
    private int GetTransitCost(String player, String character, String from, String to) {
        var scn = GetScenario();
        boolean light = player.equals(scn.LS);
        var mover = light ? scn.GetLSCard(character) : scn.GetDSCard(character);
        var fromBay = scn.GetDSCard(from);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("other"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(fromBay, mover);
        scn.SkipToNextTurn(player);
        scn.ActivateForceCheat(player, 12);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetForcePile(player).size();
        if (light) {
            scn.LSUseCardAction(fromBay, "ransit");
            scn.LSChooseCard(scn.GetDSCard(to));
            scn.LSChooseCard(mover);
        } else {
            scn.DSUseCardAction(fromBay, "ransit");
            scn.DSChooseCard(scn.GetDSCard(to));
            scn.DSChooseCard(mover);
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(to), mover);
        return force - scn.GetForcePile(player).size();
    }

    @Test
    public void ExecutorDockingBayTransitCostsFollowEachSidesText() {
        //test1: Dark Side free from here; test2: Light Side 7 from here; test3: Light Side +9 to here; test4: Dark Side pays only the other bay's 1
        assertEquals(0, GetTransitCost(VirtualTableScenario.DS, "imperial", "bay", "other")); //test1
        assertEquals(7, GetTransitCost(VirtualTableScenario.LS, "trooper", "bay", "other")); //test2
        assertEquals(11, GetTransitCost(VirtualTableScenario.LS, "trooper", "other", "bay")); //test3
        assertEquals(1, GetTransitCost(VirtualTableScenario.DS, "imperial", "other", "bay")); //test4
    }

    @Test
    public void ExecutorDockingBayKeepsOpponentFromMovingHereOnlyWhileDarkSideOccupies() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var bay = scn.GetDSCard("bay");
        var other = scn.GetDSCard("other");
        var imperial = scn.GetDSCard("imperial");

        scn.StartGame();
        scn.MoveLocationToTable(other);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(other, trooper);
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSCardActionAvailable(other, "ransit"));
        scn.MoveCardsToLocation(bay, imperial);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(other, "ransit"));
    }
}
