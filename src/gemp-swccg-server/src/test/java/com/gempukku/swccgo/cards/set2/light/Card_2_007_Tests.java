package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_2_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("doikk", "2_7");
                    put("figrin", "1_9");
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("lirin", "2_94");
                    put("vader", "1_168");
                    put("bane", "6_95");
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
    public void DoikkNatsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("doikk").getBlueprint();

        assertEquals("Doikk Na'ts", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.BITH, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.DOIKK_NATS);
        }});
    }

    @Test
    public void DoikkNatsIncreasesAbilityRequiredToDrawBattleDestinyByOneForEachOtherMusician() {
        var scn = GetScenario();
        //Luke (4) + Doikk (1) + Figrin (1) = 6 = 4 + 2; Bane Malar (4) + Lirin (1) = 5 is not enough
        var doikk = scn.GetLSCard("doikk");
        var figrin = scn.GetLSCard("figrin");
        var luke = scn.GetLSCard("luke");
        var lirin = scn.GetDSCard("lirin");
        var bane = scn.GetDSCard("bane");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, doikk, figrin, luke, lirin, bane);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void DoikkNatsDoesNotIncreaseAbilityRequiredWithoutOtherMusician() {
        var scn = GetScenario();
        //the other musicians are at another site
        var doikk = scn.GetLSCard("doikk");
        var figrin = scn.GetLSCard("figrin");
        var luke = scn.GetLSCard("luke");
        var lirin = scn.GetDSCard("lirin");
        var bane = scn.GetDSCard("bane");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, doikk, luke, bane);
        scn.MoveCardsToLocation(lsLocation, figrin, lirin);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void DoikkNatsIncreaseAppliesToYouToo() {
        var scn = GetScenario();
        //Leia (3) + Doikk (1) = 4 is enough alone, but not with one other musician there
        var doikk = scn.GetLSCard("doikk");
        var leia = scn.GetLSCard("leia");
        var lirin = scn.GetDSCard("lirin");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, doikk, leia, lirin, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        assertEquals(0, scn.GetLSBattleDestinyCount());
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }
}
