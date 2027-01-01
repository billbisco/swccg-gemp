package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Baron Soontir Fel */
public class Card_9_099_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("card", "9_99"); // Baron Soontir Fel
                    put("saber1", "9_162"); // Saber 1
                    put("black2", "1_299"); // Black 2
                    put("interceptor1", "9_175"); // TIE Interceptor
                    put("interceptor2", "9_175"); // TIE Interceptor
                    put("tieFighter", "1_304"); // TIE Fighter
                    put("devastator", "1_301"); // Devastator
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Baron Soontir Fel", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.SABER_SQUADRON);
        }});
        assertEquals(Species.CORELLIAN, card.getSpecies());
    }

    private VirtualTableScenario GetPilotingScenario(String starship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(starship), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard(starship), scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void FelAddsThreeToPowerOfAnythingHePilots() {
        var saber1 = GetPilotingScenario("saber1");
        assertEquals(3 + 3, saber1.GetPower(saber1.GetDSCard("saber1")));
        var black2 = GetPilotingScenario("black2");
        assertEquals(1 + 3, black2.GetPower(black2.GetDSCard("black2")));
    }

    @Test
    public void FelAddsTwoToManeuverOnlyOfSaber1() {
        var saber1 = GetPilotingScenario("saber1");
        assertEquals(4 + 2, saber1.GetManeuver(saber1.GetDSCard("saber1")));
        var black2 = GetPilotingScenario("black2");
        assertEquals(4, black2.GetManeuver(black2.GetDSCard("black2")));
    }

    private int GetBattleDestinyCount(String starship) {
        var scn = GetPilotingScenario(starship);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void FelAddsOneBattleDestinyOnlyWhenPilotingSaber1() {
        assertEquals(1, GetBattleDestinyCount("saber1"));
        assertEquals(0, GetBattleDestinyCount("black2"));
    }

    /** Total battle destiny after drawing a 4, with Fel in Black 2 there or elsewhere, and these starships (ability 1 each) also in the battle. */
    private int GetTotalBattleDestiny(boolean felInBattle, String... others) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(felInBattle ? system : scn.GetLSCard("tibrin"), scn.GetDSCard("black2"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("card"));
        for (var other : others)
            scn.MoveCardsToLocation(system, scn.GetDSCard(other));
        if (!felInBattle)
            scn.MoveCardsToLocation(system, scn.GetDSCard("devastator"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(4);
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void FelAddsOneToTotalBattleDestinyForEachOfYourPilotedTIEInterceptorsInSameBattle() {
        assertEquals(4 + 1, GetTotalBattleDestiny(true, "interceptor1"));
        assertEquals(4 + 2, GetTotalBattleDestiny(true, "interceptor1", "interceptor2"));
    }

    @Test
    public void FelDoesNotCountOtherTIEsForTotalBattleDestiny() {
        assertEquals(4, GetTotalBattleDestiny(true, "tieFighter"));
    }

    @Test
    public void FelDoesNotAddToTotalBattleDestinyInABattleElsewhere() {
        assertEquals(4, GetTotalBattleDestiny(false, "interceptor1", "interceptor2"));
    }
}
