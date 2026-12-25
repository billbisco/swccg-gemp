package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_204_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "204_3");
                    put("rebel", "1_28");
                    put("second", "1_28");
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("tk", "1_194");
                    put("fett", "5_91");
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
    public void CaptainHeraSyndullaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Captain Hera Syndulla", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.TWILEK, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
            add(Keyword.CAPTAIN);
        }});
    }

    @Test
    public void CaptainHeraSyndullaAddsBattleDestinyWithImperialOrTwoRebels() {
        for (String with : new String[]{"imperial", "rebels", "rebel"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), with.equals("imperial") ? scn.GetDSCard("tk") : scn.GetDSCard("fett"));
            if (!with.equals("imperial"))
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));
            if (with.equals("rebels"))
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("second"));
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            int others = with.equals("imperial") ? 0 : 1;
            assertEquals((with.equals("rebel") ? 0 : 1) + others, scn.GetLSBattleDestinyCount());
        }
    }

    @Test
    public void CaptainHeraSyndullaAddsThreeToPowerOfStarshipShePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(scn.GetLSCard("xwing").getBlueprint().getPower() + 3, scn.GetPower(scn.GetLSCard("xwing")), scn.epsilon);
    }

    @Test
    public void CaptainHeraSyndullaMayCancelAndRedrawDestinyLessThanNumberOfRebelsHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("rebel"), scn.GetLSCard("second"), scn.GetDSCard("fett"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(2);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.LSChooseYes();
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().contains("ptional response") && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSAnyActionsAvailable()); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
