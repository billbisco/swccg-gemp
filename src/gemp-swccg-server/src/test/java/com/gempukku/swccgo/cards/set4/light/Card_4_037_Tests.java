package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scramble", "4_37");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("dengar", "4_100");
                    put("motti", "1_167");
                    put("guard", "1_194");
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
    public void ScrambleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("scramble").getBlueprint();

        assertEquals("Scramble", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ScrambleDeploysOnOpponentsSideOfTable() {
        var scn = GetScenario();
        var dengar = scn.GetDSCard("dengar");
        var scramble = scn.GetLSCard("scramble");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dengar);
        scn.MoveCardsToLSHand(scramble);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scramble);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scramble);
        assertEquals(VirtualTableScenario.DS, scramble.getZoneOwner());
    }

    @Test
    public void ScrambleKeepsOpponentsPilotsExceptVaderFromUsingAbilityToDrawBattleDestiny() {
        //test1: Dengar and Praji (ability 2 each) no longer count, a stormtrooper does
        //test2: Vader does
        //test3: your own pilot does
        var scn = GetScenario();
        var dengar = scn.GetDSCard("dengar");
        var motti = scn.GetDSCard("motti");
        var guard = scn.GetDSCard("guard");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var scramble = scn.GetLSCard("scramble");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dengar, motti, guard, vader, luke);
        assertEquals(2, scn.GetBattleDestinyAbility(dengar));
        scn.MoveCardsToDSSideOfTable(scramble);
        assertEquals(0, scn.GetBattleDestinyAbility(dengar)); //test1
        assertEquals(0, scn.GetBattleDestinyAbility(motti)); //test1
        assertEquals(1, scn.GetBattleDestinyAbility(guard)); //test1
        assertEquals(6, scn.GetBattleDestinyAbility(vader)); //test2
        assertEquals(4, scn.GetBattleDestinyAbility(luke)); //test3
    }

    @Test
    public void ScrambleIsCanceledWhenOpponentHasNoPilotsAtSites() {
        var scn = GetScenario();
        var dengar = scn.GetDSCard("dengar");
        var guard = scn.GetDSCard("guard");
        var scramble = scn.GetLSCard("scramble");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dengar, guard);
        scn.MoveCardsToDSSideOfTable(scramble);
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.SIDE_OF_TABLE, scramble);
        scn.MoveCardsToTopOfDSLostPile(dengar);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scramble);
    }
}
