package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Yoda */
public class Card_207_010_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "207_10"); // Yoda
                    put("warrior", "4_77"); // Great Warrior
                    put("training", "4_88"); // Dagobah: Training Area
                    put("dagobah", "4_84"); // Dagobah
                    put("luke", "1_19"); // Luke Skywalker
                    put("destiny", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YodaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Yoda", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.JEDI_MASTER);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void YodaMayDeployToDagobahAndIsImmuneToAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dagobah"));
        scn.MoveLocationToTable(scn.GetLSCard("training"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("training"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("training"), scn.GetLSCard("card"));
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("card")));
    }

    private void AttachGreatWarrior(VirtualTableScenario scn) {
        var warrior = scn.GetLSCard("warrior");
        scn.AttachCardsTo(scn.GetLSCard("training"), warrior);
        warrior.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, scn.GetLSCard("card"), Filters.sameCardId(scn.GetLSCard("card")));
        warrior.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, scn.GetLSCard("luke"), Filters.sameCardId(scn.GetLSCard("luke")));
    }

    private VirtualTableScenario GetBattle(boolean warriorOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("training"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        if (warriorOnTable)
            AttachGreatWarrior(scn);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(0);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("destiny"));
        scn.PassWeaponsSegmentActions();
        return scn;
    }

    @Test
    public void YodaMayTakeJustDrawnDestinyIntoHandToRedrawIfGreatWarriorOnTable() {
        var scn = GetBattle(true);
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.LSChooseYes();
        while (!(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"))))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take destiny card into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("destiny"));
        scn = GetBattle(false);
        scn.SkipBattleDestinyDraws(true);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("destiny"));
    }
}
