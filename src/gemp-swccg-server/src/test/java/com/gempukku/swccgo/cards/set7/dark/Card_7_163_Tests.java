package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_163_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebeljawa", "1_12");
                }},
                new HashMap<>() {{
                    put("tooex", "7_163");
                    put("vader", "1_168");
                    put("bossk", "4_92");
                    put("droid", "14_80");
                    put("sunsdown", "10_50");
                    put("tatooine", "1_289");
                    put("guard", "12_100");
                    put("trooper", "1_194");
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
    public void TwoXSevenKPRTooexStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tooex").getBlueprint();

        assertEquals("2X-7KPR (Tooex)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.SECURITY); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float ImmunityLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void TwoXSevenKPRTooexAddsTwoToPowerAndGivesImmunityToYourImperialsAndAliensUnderNighttimeConditions() {
        var scn = GetScenario();
        //test1: your Imperials and aliens at the same site
        //test2: not your other characters, not the opponent's
        var rebeljawa = scn.GetLSCard("rebeljawa");
        var tooex = scn.GetDSCard("tooex");
        var bossk = scn.GetDSCard("bossk");
        var sunsdown = scn.GetDSCard("sunsdown");
        var tatooine = scn.GetDSCard("tatooine");
        var guard = scn.GetDSCard("guard");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.AttachCardsTo(tatooine, sunsdown);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tooex, trooper, bossk, guard, rebeljawa);
        assertEquals(3, scn.GetPower(trooper)); //test1
        assertEquals(6, scn.GetPower(bossk));
        assertEquals(3, ImmunityLessThan(scn, trooper), scn.epsilon);
        assertEquals(3, ImmunityLessThan(scn, bossk), scn.epsilon);
        assertEquals(2, scn.GetPower(guard)); //test2
        assertEquals(0, scn.GetPower(tooex));
        assertEquals(1, scn.GetPower(rebeljawa));
        assertEquals(0, ImmunityLessThan(scn, guard), scn.epsilon);
        assertEquals(0, ImmunityLessThan(scn, rebeljawa), scn.epsilon);
    }

    @Test
    public void TwoXSevenKPRTooexDoesNothingAtAnotherSite() {
        var scn = GetScenario();
        var tooex = scn.GetDSCard("tooex");
        var sunsdown = scn.GetDSCard("sunsdown");
        var tatooine = scn.GetDSCard("tatooine");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.AttachCardsTo(tatooine, sunsdown);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tooex);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        assertEquals(1, scn.GetPower(trooper));
        assertEquals(0, ImmunityLessThan(scn, trooper), scn.epsilon);
    }

    @Test
    public void TwoXSevenKPRTooexDoesNothingWithoutNighttimeConditions() {
        var scn = GetScenario();
        var tooex = scn.GetDSCard("tooex");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tooex, trooper);
        assertEquals(1, scn.GetPower(trooper));
        assertEquals(0, ImmunityLessThan(scn, trooper), scn.epsilon);
    }
}
