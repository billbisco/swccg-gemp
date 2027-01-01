package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_121_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("rebel", "1_28");
                    put("chewie", "2_3");
                    put("threepio", "1_5");
                }},
                new HashMap<>() {{
                    put("debris", "3_121");
                    put("atst", "8_171");
                    put("trooper", "1_194");
                    put("dengar", "4_100");
                    put("speeder", "1_310");
                    put("vader", "1_168");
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
    public void DebrisZoneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("debris").getBlueprint();

        assertEquals("Debris Zone", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void LoseInBattle(VirtualTableScenario scn, PhysicalCardImpl vehicle, int destiny) {
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSCard("rebel");
        var chewie = scn.GetLSCard("chewie");
        var threepio = scn.GetLSCard("threepio");
        var debris = scn.GetDSCard("debris");
        var trooper = scn.GetDSCard("trooper");
        var dengar = scn.GetDSCard("dengar");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vehicle, trooper, dengar, luke, leia, han, chewie, threepio);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rebel);
        scn.MoveCardsToDSHand(debris);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.PrepareDSDestiny(destiny);
        scn.DSChooseCard(vehicle);
    }

    @Test
    public void DebrisZoneLosesAllCardsWithThatDestinyNumberAtThatSite() {
        var scn = GetScenario();
        //test1: every card of destiny 1 there, whoever owns it
        //test2: cards of another destiny number and cards elsewhere stay
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSCard("rebel");
        var chewie = scn.GetLSCard("chewie");
        var threepio = scn.GetLSCard("threepio");
        var debris = scn.GetDSCard("debris");
        var atst = scn.GetDSCard("atst");
        var trooper = scn.GetDSCard("trooper");
        var dengar = scn.GetDSCard("dengar");

        LoseInBattle(scn, atst, 1);
        scn.LSPass();
        scn.DSPlayCard(debris);
        scn.PassAllResponses();
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.LSChooseCard(chewie);
        scn.PassAllResponses();
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().containsAll(java.util.List.of(luke, leia, han, chewie))); //test1
        assertTrue(scn.GetDSLostPile().containsAll(java.util.List.of(atst, trooper, dengar)));
        assertAtLocation(scn.GetLSStartingLocation(), threepio); //test2
        assertAtLocation(scn.GetDSStartingLocation(), rebel);
    }

    @Test
    public void DebrisZoneCannotBePlayedWhenAnotherVehicleIsLost() {
        var scn = GetScenario();
        var debris = scn.GetDSCard("debris");
        var speeder = scn.GetDSCard("speeder");

        LoseInBattle(scn, speeder, 1);
        scn.LSPass();
        assertFalse(scn.DSAnyActionsAvailable() && scn.DSCardPlayAvailable(debris));
    }
}
