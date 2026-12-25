package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Droid Racks */
public class Card_208_039_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jedi", "9_24"); // Luke Skywalker, Jedi Knight
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "208_39"); // Droid Racks
                    put("droid", "12_104"); // Destroyer Droid
                    put("droid2", "12_104"); // Destroyer Droid
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DroidRacksStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Droid Racks", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void DroidRacksDeploysOnTableForFourForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void DroidRacksDestroyerDroidsPresentWithJediAreDefenseValuePlusTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"), scn.GetLSCard("luke"));
        int defense = scn.GetDefense(scn.GetDSCard("droid"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        assertEquals(defense, scn.GetDefense(scn.GetDSCard("droid")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jedi"));
        assertEquals(defense + 2, scn.GetDefense(scn.GetDSCard("droid")));
    }

    @Test
    public void DroidRacksYourJustLostDestroyerDroidMayBeStackedAndLaterPlacedInUsedPileForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"), scn.GetLSCard("jedi"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(scn.GetDSCard("droid"));
        while (!(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"))))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Stack");
        while (!scn.IsStackedOn(scn.GetDSCard("card"), scn.GetDSCard("droid")))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.StackCardsOn(scn.GetDSCard("card"), scn.GetDSCard("droid2"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Place destroyer droid");
        scn.DSChooseCard(scn.GetDSCard("droid2"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertEquals(3, scn.GetDSUsedPileCount());
    }
}
