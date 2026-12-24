package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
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

/** Attack Run */
public class Card_2_042_Tests {
    private static final int REBEL_TECHS = 15;

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("attackRun", "2_42");
                    put("warRoom", "1_139");
                    put("trench", "2_62");
                    put("deathStar", "7_117");
                    put("red1", "1_144");
                    put("leader", "1_29");
                    put("torpedoes", "1_158");
                    for (int i = 1; i <= REBEL_TECHS; i++) put("tech" + i, "2_19");
                }},
                new HashMap<>(),
                10, 10,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AttackRunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("attackRun").getBlueprint();

        assertEquals("Attack Run", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EPIC_EVENT);
        }});
    }

    /**
     * Red Leader (ability 2) makes an Attack Run with one Yavin 4 site on table, so 3 is added to the total destiny, and 1 more
     * for each Rebel Tech at the war room.
     */
    private boolean AttackRunBlowsAwayDeathStar(int rebelTechs, int destiny1, int destiny2, boolean emptyReserveDeck) {
        var scn = GetScenario();
        var warRoom = scn.GetLSCard("warRoom");
        var deathStar = scn.GetLSCard("deathStar");
        var trench = scn.GetLSCard("trench");
        var red1 = scn.GetLSCard("red1");
        var attackRun = scn.GetLSCard("attackRun");
        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, attackRun);
        for (int i = 1; i <= rebelTechs; i++) scn.MoveCardsToLocation(warRoom, scn.GetLSCard("tech" + i));
        scn.MoveCardsToLocation(deathStar, red1);
        scn.BoardAsPilot(red1, scn.GetLSCard("leader"));
        scn.AttachCardsTo(red1, scn.GetLSCard("torpedoes"));
        scn.SkipToLSTurn(Phase.MOVE);
        if (emptyReserveDeck) {
            scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        }
        else {
            scn.PrepareLSDestiny(destiny1);
            scn.PrepareLSDestiny(destiny2);
        }
        scn.LSUseCardAction(attackRun);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose provide cover action");
        scn.PassResponses("Choose provide cover action");
        scn.PassAllResponses();
        return scn.game().getModifiersQuerying().isBlownAway(scn.gameState(), Filters.title(Title.Death_Star, true));
    }

    @Test
    public void AttackRunBlowsAwayDeathStarIfTotalIsMoreThanFifteen() {
        //test1: 7 + 6 + 3
        //test2: 6 + 6 + 3
        assertTrue(AttackRunBlowsAwayDeathStar(0, 7, 6, false)); //test1
        assertFalse(AttackRunBlowsAwayDeathStar(0, 6, 6, false)); //test2
    }

    @Test
    public void AttackRunFailsIfNoDestinyCanBeDrawnWhateverIsAdded() {
        //test1: destiny 1 + 1 would be enough with this many Rebel Techs
        //test2: without a destiny the attempt fails, although 3 + 15 is more than 15
        assertTrue(AttackRunBlowsAwayDeathStar(REBEL_TECHS, 1, 1, false)); //test1
        assertFalse(AttackRunBlowsAwayDeathStar(REBEL_TECHS, 0, 0, true)); //test2
    }
}
