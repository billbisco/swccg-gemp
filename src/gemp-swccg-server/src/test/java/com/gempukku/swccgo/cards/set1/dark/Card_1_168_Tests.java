package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_168_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("custom", "1_306");
                    put("destroyer", "1_302");
                    put("tarkin", "1_179");
                    put("tagge", "1_178");
                    put("card", "1_168");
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
    public void DarthVaderStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();
        assertEquals("Darth Vader", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
        }});
        assertTrue(card.hasPersona(Persona.VADER));
    }


    private int totalDestinyWithVaderAt(boolean inBattle) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(inBattle ? site : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSCard("tagge"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void DarthVaderAdds1ToBattleDestinyDrawOnlyWhenInBattle() {
        var scn = GetScenario();
        assertEquals(4, totalDestinyWithVaderAt(true));
        assertEquals(3, totalDestinyWithVaderAt(false));
    }

    @Test
    public void DarthVaderAdds3ToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("card"));
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    @Test
    public void DarthVaderAdds4ToPowerAnd3ToManeuverOfVadersCustomTie() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetDSCard("custom"));
        scn.BoardAsPilot(scn.GetDSCard("custom"), scn.GetDSCard("card"));
        assertEquals(6, scn.GetPower(scn.GetDSCard("custom")));
        assertEquals(6, scn.GetManeuver(scn.GetDSCard("custom")));
    }

    @Test
    public void DarthVaderIsImmuneToAttritionLessThan5() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
    }
}
