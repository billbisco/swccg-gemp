package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Old Times */
public class Card_7_095_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("biggs", "1_3"); // Biggs Darklighter
                    put("attackRun", "2_42"); // Attack Run
                    put("warRoom", "1_139"); // Yavin 4: Massassi War Room
                    put("trench", "2_62"); // Death Star: Trench
                    put("deathStar", "7_117"); // Death Star
                    put("gold", "1_141"); // Gold 1
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("card", "7_95"); // Old Times
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("cell", "1_286"); // Death Star: Level 4 Military Corridor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OldTimesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Old Times", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Luke and Biggs (or Luke alone) against Vader; Light Side holds the Interrupt. */
    private VirtualTableScenario Battle(boolean tatooine, boolean lightInitiates, boolean biggs) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cell"));
        var site = tatooine ? scn.GetDSStartingLocation() : scn.GetDSCard("cell");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (biggs)
            scn.MoveCardsToLocation(site, scn.GetLSCard("biggs"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(3);
        if (lightInitiates) {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
        } else {
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
        }
        scn.PassAllResponses();
        if (!lightInitiates)
            scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void OldTimesAddsABattleDestinyWhenLukeAndBiggsDefendOrBattleAtTatooine() {
        // Defending elsewhere, and initiating at Tatooine
        for (boolean initiating : new boolean[] {false, true}) {
            var scn = Battle(initiating, initiating, true);
            int destinies = scn.GetLSBattleDestinyCount();
            scn.LSPlayCard(scn.GetLSCard("card"));
            scn.PassAllResponses();
            assertEquals(destinies + 1, scn.GetLSBattleDestinyCount());
        }
    }

    @Test
    public void OldTimesIsNotPlayableWithoutBiggsOrWhenInitiatingElsewhere() {
        var alone = Battle(true, false, false);
        assertFalse(alone.LSCardPlayAvailable(alone.GetLSCard("card")));
        var initiating = Battle(false, true, true);
        assertFalse(initiating.LSCardPlayAvailable(initiating.GetLSCard("card")));
    }

    /**
     * Gold 1 with Luke and Biggs makes an Attack Run: 4 + 4, plus Luke's ability of 4 and one Yavin 4 site, is 13; a destiny of 4
     * more is enough.
     */
    private boolean AttackRun(boolean play) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("warRoom"));
        scn.MoveLocationToTable(scn.GetLSCard("deathStar"));
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetLSCard("attackRun"));
        var gold = scn.GetLSCard("gold");
        scn.MoveCardsToLocation(scn.GetLSCard("deathStar"), gold);
        scn.BoardAsPilot(gold, scn.GetLSCard("luke"), scn.GetLSCard("biggs"));
        scn.AttachCardsTo(gold, scn.GetLSCard("torpedoes"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.MOVE);
        for (int i = 0; i < 3; ++i)
            scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("attackRun"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose provide cover action");
        if (play) {
            scn.LSPlayCard(scn.GetLSCard("card"));
            scn.PassAllResponses();
        }
        while (scn.GetCurrentDecision().getText().contains("Choose provide cover action"))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.PassAllResponses();
        return scn.game().getModifiersQuerying().isBlownAway(scn.gameState(), Filters.title(Title.Death_Star, true));
    }

    @Test
    public void OldTimesAddsADestinyToTheAttackRunTotal() {
        assertFalse(AttackRun(false));
        assertTrue(AttackRun(true));
    }
}
