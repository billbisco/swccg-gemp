package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_167_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("threepio", "1_5");
                    put("artoo", "2_14");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("commanderPraji", "1_167");
                    put("devastator", "1_301");
                    put("avenger", "4_166");
                    put("system", "1_289");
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
    public void CommanderPrajiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("commanderPraji").getBlueprint();

        assertEquals("Commander Praji", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.PRAJI);
        }});
    }

    @Test
    public void CommanderPrajiAddsTwoToPowerAndOneToHyperspeedOfDevastatorHePilots() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var devastator = scn.GetDSCard("devastator");
        var commanderPraji = scn.GetDSCard("commanderPraji");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, devastator);
        int power = scn.GetPower(devastator);
        scn.BoardAsPilot(devastator, commanderPraji);
        assertEquals(power + 2, scn.GetPower(devastator));
        assertEquals(3 + 1, scn.GetHyperspeed(devastator));
    }

    @Test
    public void CommanderPrajiAddsOnlyToPowerOfAnotherStarshipHePilots() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var avenger = scn.GetDSCard("avenger");
        var commanderPraji = scn.GetDSCard("commanderPraji");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, avenger);
        int power = scn.GetPower(avenger);
        int hyperspeed = scn.GetHyperspeed(avenger);
        scn.BoardAsPilot(avenger, commanderPraji);
        assertEquals(power + 2, scn.GetPower(avenger));
        assertEquals(hyperspeed, scn.GetHyperspeed(avenger));
    }

    @Test
    public void CommanderPrajiCancelsGameTextOfC3POAndR2D2OnlyWherePresent() {
        //test1: C-3PO at another site
        //test2: both where present
        //test3: nobody else
        var scn = GetScenario();
        var commanderPraji = scn.GetDSCard("commanderPraji");
        var artoo = scn.GetLSCard("artoo");
        var trooper = scn.GetLSCard("trooper");
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), commanderPraji, artoo, trooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), threepio);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(threepio.isGameTextCanceled()); //test1
        assertTrue(artoo.isGameTextCanceled()); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), threepio);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(threepio.isGameTextCanceled()); //test2
        assertFalse(trooper.isGameTextCanceled()); //test3
    }
}
