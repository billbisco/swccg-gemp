package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Lieutenant Williams */
public class Card_12_012_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lieutenantWilliams", "12_12");
                    put("radiant", "12_92"); // Radiant VII
                    put("xwing", "1_146"); // X-wing
                    put("corvette", "1_140"); // Corellian Corvette
                    put("coruscant", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("motti", "1_164"); // Admiral Motti
                    put("ds", "1_174"); // DS-61-3
                    put("praji", "1_167"); // Commander Praji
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
    public void LieutenantWilliamsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lieutenantWilliams").getBlueprint();
        
        assertEquals("Lieutenant Williams", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void LieutenantWilliamsAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        //test1: another starship
        //test2: Radiant VII
        var lieutenantWilliams = scn.GetLSCard("lieutenantWilliams");
        var radiant = scn.GetLSCard("radiant");
        var corvette = scn.GetLSCard("corvette");
        var coruscant = scn.GetLSCard("coruscant");
        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToLocation(coruscant, corvette, radiant);
        int power = scn.GetPower(corvette);
        scn.BoardAsPilot(corvette, lieutenantWilliams);
        assertEquals(power + 2, scn.GetPower(corvette)); //test1
        scn.MoveCardsToLSHand(lieutenantWilliams);
        scn.BoardAsPilot(radiant, lieutenantWilliams);
        assertEquals(5 + 2, scn.GetPower(radiant)); //test2
    }

    /** Light Side battles a Star Destroyer with the starship Williams pilots; Dark Side draws a battle destiny of 5. Returns Dark Side's total battle destiny. */
    private int GetDarkSideTotalBattleDestiny(String starship, String companion, String... darkPilots) {
        var scn = GetScenario();
        var lieutenantWilliams = scn.GetLSCard("lieutenantWilliams");
        var coruscant = scn.GetLSCard("coruscant");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToLocation(coruscant, scn.GetLSCard(starship), destroyer);
        scn.BoardAsPilot(scn.GetLSCard(starship), lieutenantWilliams);
        for (String pilot : darkPilots)
        scn.BoardAsPilot(destroyer, scn.GetDSCard(pilot));
        if (companion != null)
        scn.MoveCardsToLocation(coruscant, scn.GetLSCard(companion));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(coruscant);
        scn.PassBattleStartResponses();
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.SkipToDamageSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void LieutenantWilliamsPilotingRadiantVIISubtractsThreeFromOpponentsTotalBattleDestiny() {
        var scn = GetScenario();
        assertEquals(5 - 3, GetDarkSideTotalBattleDestiny("radiant", null, "motti"));
    }

    @Test
    public void LieutenantWilliamsDoesNotReduceBattleDestinyWhilePilotingAnotherStarship() {
        var scn = GetScenario();
        assertEquals(5, GetDarkSideTotalBattleDestiny("corvette", null, "motti"));
    }

    @Test
    public void LieutenantWilliamsDoesNotReduceBattleDestinyWithAnotherOfYourStarshipsAtSameSystem() {
        var scn = GetScenario();
        assertEquals(5, GetDarkSideTotalBattleDestiny("radiant", "xwing", "motti"));
    }

    @Test
    public void LieutenantWilliamsDoesNotReduceBattleDestinyIfOpponentHasMoreThanSixAbilityPilotingHere() {
        var scn = GetScenario();
        assertEquals(5, GetDarkSideTotalBattleDestiny("radiant", null, "motti", "ds", "praji"));
    }
}
