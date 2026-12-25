package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_213_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("yoda", "207_10");
                    put("ezra", "210_14");
                    put("biggs", "1_3");
                    put("leader", "1_29");
                }},
                new HashMap<>() {{
                    put("fifth", "213_6");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void FifthBrotherStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fifth").getBlueprint();

        assertEquals("Fifth Brother", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_13);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INQUISITOR);
        }});
    }

    @Test
    public void FifthBrotherPowerPlusThreeAndDefenseValueMinusTwoWithJediPadawanOrHatredCard() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var yoda = scn.GetLSCard("yoda");
        var ezra = scn.GetLSCard("ezra");
        var fifth = scn.GetDSCard("fifth");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        //test1: with neither; test2: Padawan; test3: Jedi; test4: 'Hatred' card here
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, fifth, luke);
        int defense = scn.GetDefense(fifth);
        assertEquals(4, scn.GetPower(fifth)); //test1
        scn.MoveCardsToLocation(dsSite, ezra);
        assertEquals(7, scn.GetPower(fifth)); //test2
        assertEquals(defense - 2, scn.GetDefense(fifth)); //test2
        scn.MoveCardsToLocation(lsSite, ezra);
        assertEquals(4, scn.GetPower(fifth)); //test1
        scn.MoveCardsToLocation(dsSite, yoda);
        assertEquals(7, scn.GetPower(fifth)); //test3
        scn.MoveCardsToLocation(lsSite, yoda);
        scn.StackCardsFaceDownOn(luke, trooper);
        trooper.setHatredCard(true);
        assertEquals(7, scn.GetPower(fifth)); //test4
        assertEquals(defense - 2, scn.GetDefense(fifth)); //test4
    }

    @Test
    public void FifthBrotherCharactersHereMayNotHaveForfeitIncreased() {
        var scn = GetScenario();
        var biggs = scn.GetLSCard("biggs");
        var leader = scn.GetLSCard("leader");
        var fifth = scn.GetDSCard("fifth");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        //test1: elsewhere Red Leader adds 1 to Biggs; test2: not here
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, fifth);
        scn.MoveCardsToLocation(lsSite, leader, biggs);
        assertEquals(5 + 1, scn.GetForfeit(biggs)); //test1
        scn.MoveCardsToLocation(dsSite, leader, biggs);
        assertEquals(5, scn.GetForfeit(biggs)); //test2
    }
}
