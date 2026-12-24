package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dutch", "1_8");
                    put("gold1", "1_141");
                    put("falcon", "1_143");
                    put("pops", "1_23");
                    put("leader", "1_29");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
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
    public void DutchStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dutch").getBlueprint();

        assertEquals("Dutch", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
            add(Keyword.LEADER);
        }});
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    private float Maneuver(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getManeuver(scn.gameState(), card);
    }

    private int battleDestinyPiloting(VirtualTableScenario scn, String ship, int maneuverBonus) {
        var dutch = scn.GetLSCard("dutch");
        var kessel = scn.GetLSCard("kessel");
        var tie = scn.GetDSCard("tie");
        var starship = scn.GetLSCard(ship);

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, starship, tie);
        scn.BoardAsPilot(starship, dutch);
        assertEquals(starship.getBlueprint().getPower() + 2, scn.GetPower(starship), scn.epsilon);
        assertEquals(starship.getBlueprint().getManeuver() + maneuverBonus, Maneuver(scn, starship), scn.epsilon);
        scn.StartBattleAndSkipToWeaponsSegment(kessel);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void DutchAddsManeuverAndDrawsBattleDestinyOnlyWhenPilotingGold1() {
        var scn = GetScenario();
        assertEquals(1, battleDestinyPiloting(scn, "gold1", 1));
        assertEquals(0, battleDestinyPiloting(GetScenario(), "falcon", 0));
    }

    @Test
    public void DutchAddsOneToForfeitOfOtherGoldSquadronPilotsAtSameLocation() {
        var scn = GetScenario();
        var dutch = scn.GetLSCard("dutch");
        var pops = scn.GetLSCard("pops");
        var leader = scn.GetLSCard("leader");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dutch);
        scn.MoveCardsToLocation(site, pops, leader);
        float forfeit = Forfeit(scn, pops);
        scn.MoveCardsToLocation(site, dutch);
        assertEquals(forfeit + 1, Forfeit(scn, pops), scn.epsilon);
        assertEquals(5, Forfeit(scn, leader), scn.epsilon);
        assertEquals(5, Forfeit(scn, dutch), scn.epsilon);
    }
}
