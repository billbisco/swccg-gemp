package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Tatooine: Hutt Canyon */
public class Card_6_086_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("canyon", "6_86");
                    put("jawa", "1_12"); // Jawa
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("raider", "1_196"); // Tusken Raider
                    put("vader", "1_164"); // Admiral Motti
                    put("storm", "1_194"); // Stormtrooper
                    put("djawa", "1_182"); // Jawa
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
    public void TatooineHuttCanyonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("canyon").getBlueprint();
        
        assertEquals("Tatooine: Hutt Canyon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANYON);
        }});
    }

    /** Both players could draw a battle destiny at the canyon but for its game text. */
    private VirtualTableScenario Battles(String... companions) {
        var scn = GetScenario();
        var canyon = scn.GetLSCard("canyon");
        var jawa = scn.GetLSCard("jawa");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var storm = scn.GetDSCard("storm");
        scn.StartGame();
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToLocation(canyon, luke, vader, storm);
        for (String companion : companions) {
            scn.MoveCardsToLocation(canyon, companion.equals("jawa") ? jawa : scn.GetDSCard(companion));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(canyon);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
        return scn;
    }

    @Test
    public void TatooineHuttCanyonEachPlayersRaiderOrJawaKeepsOpponentFromDrawingBattleDestinyHere() {
        var scn = GetScenario();
        //test1: neither
        //test2: Light Side's Jawa stops Dark Side
        //test3: Dark Side's Tusken Raider stops Light Side
        //test4: Dark Side's Jawa does nothing
        var neither = Battles();
        assertEquals(3, neither.GetDSTotalDestiny()); //test1
        assertEquals(3, neither.GetLSTotalDestiny());
        var withJawa = Battles("jawa");
        assertEquals(0, withJawa.GetDSTotalDestiny()); //test2
        assertEquals(3, withJawa.GetLSTotalDestiny());
        var withRaider = Battles("raider");
        assertEquals(3, withRaider.GetDSTotalDestiny()); //test3
        assertEquals(0, withRaider.GetLSTotalDestiny());
        var withDarkJawa = Battles("djawa");
        assertEquals(3, withDarkJawa.GetDSTotalDestiny()); //test4
        assertEquals(3, withDarkJawa.GetLSTotalDestiny());
    }
}
