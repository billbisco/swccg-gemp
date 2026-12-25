package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("boShek", "1_4");
                    put("ywing", "1_147");
                    put("ywing2", "1_147");
                    put("trooper", "1_13");
                    put("kessel", "1_126");
                    put("kesselRun", "1_52");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BoShekStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("boShek").getBlueprint();

        assertEquals("BoShek", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BoShekAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var boShek = scn.GetLSCard("boShek");
        var ywing = scn.GetLSCard("ywing");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, ywing);
        int power = scn.GetPower(ywing);
        scn.BoardAsPilot(ywing, boShek);
        assertEquals(power + 3, scn.GetPower(ywing));
    }

    @Test
    public void BoShekMayMakeAKesselRunInPlaceOfASmuggler() {
        var scn = GetScenario();
        var boShek = scn.GetLSCard("boShek");
        var ywing = scn.GetLSCard("ywing");
        var ywing2 = scn.GetLSCard("ywing2");
        var trooper = scn.GetLSCard("trooper");
        var kessel = scn.GetLSCard("kessel");
        var kesselRun = scn.GetLSCard("kesselRun");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(lsSite, ywing, ywing2);
        scn.BoardAsPilot(ywing, boShek);
        scn.BoardAsPilot(ywing2, trooper);
        scn.MoveCardsToLSHand(kesselRun);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(kesselRun);
        scn.LSChooseCard(kessel);
        assertTrue(scn.LSHasCardChoiceAvailable(boShek));
        assertTrue(scn.LSHasCardChoiceNotAvailable(trooper));
        scn.LSChooseCard(boShek);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(kessel, kesselRun));
    }

    @Test
    public void BoShekIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        var boShek = scn.GetLSCard("boShek");
        var ywing = scn.GetLSCard("ywing");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, ywing);
        scn.BoardAsPilot(ywing, boShek);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), boShek), scn.epsilon);
    }
}
