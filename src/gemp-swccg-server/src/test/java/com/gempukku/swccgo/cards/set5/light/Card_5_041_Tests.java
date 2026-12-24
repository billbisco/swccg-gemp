package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("courage", "5_41");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("jedi", "9_24");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("strikes", "12_153");
                    put("maul", "11_54");
                    put("stormtrooper", "1_194");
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
    public void CourageOfASkywalkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("courage").getBlueprint();

        assertEquals("Courage Of A Skywalker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Battle(VirtualTableScenario scn, PhysicalCardImpl... characters) {
        var courage = scn.GetLSCard("courage");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), characters);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSHand(courage);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
    }

    private float ImmunityLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void CourageOfASkywalkerAddsAbilityToPowerAndRemovesImmunityForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only a Skywalker
        //test2: power + ability, no immunity, no ability for battle destiny
        //test3: until end of turn
        var courage = scn.GetLSCard("courage");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");

        Battle(scn, luke, han);
        scn.LSPlayCard(courage);
        assertTrue(scn.LSHasCardChoiceAvailable(luke)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(han, vader));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(7, scn.GetPower(luke)); //test2
        assertEquals(0, ImmunityLessThan(scn, luke), scn.epsilon);
        assertEquals(0, scn.GetBattleDestinyAbility(luke));
        assertInZone(Zone.TOP_OF_LOST_PILE, courage);
    }

    @Test
    public void CourageOfASkywalkerNeedsSkywalkerInBattle() {
        var scn = GetScenario();
        var courage = scn.GetLSCard("courage");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");

        Battle(scn, han);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(courage));
    }

    @Test
    public void CourageOfASkywalkerAddsOneDestinyToYourTotalDuringDuel() {
        var scn = GetScenario();
        //test1: 3 + 3 + 3 against 4 + 4
        var courage = scn.GetLSCard("courage");
        var jedi = scn.GetLSCard("jedi");
        var strikes = scn.GetDSCard("strikes");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul, jedi);
        scn.MoveCardsToDSHand(strikes);
        scn.MoveCardsToLSHand(courage);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(4);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.DSPlayCard(strikes, "Initiate duel");
        scn.DSChooseCard(jedi);
        scn.PassCardPlayResponses();
        scn.PassResponses("DUEL_INITIATED");
        scn.DSPass();
        scn.LSPlayCard(courage, "Add one duel destiny");
        for (int i = 0; i < 5; i++) {
            scn.PassAllResponses();
        }
        assertInZone(Zone.TOP_OF_LOST_PILE, maul); //test1
        assertAtLocation(scn.GetDSStartingLocation(), jedi);
    }
}
