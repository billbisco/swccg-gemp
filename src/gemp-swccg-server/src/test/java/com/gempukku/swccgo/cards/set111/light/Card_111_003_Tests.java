package com.gempukku.swccgo.cards.set111.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_111_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("garrison", "111_3");
                    put("rogue3", "3_68");
                    put("wedge", "7_12");
                    put("zev", "3_27");
                    put("luke", "1_19");
                    put("lone", "104_2");
                    put("hothLuke", "3_3");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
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
    public void EchoBaseGarrisonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("garrison").getBlueprint();

        assertEquals("Echo Base Garrison", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EchoBaseGarrisonMakesRogueT47sImmuneToAttrition() {
        var scn = GetScenario();
        var garrison = scn.GetLSCard("garrison");
        var rogue3 = scn.GetLSCard("rogue3");
        var wedge = scn.GetLSCard("wedge");
        var zev = scn.GetLSCard("zev");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: no matching pilot; test2: Commander Wedge Antilles matches Rogue 3; test3: other cards
        scn.MoveCardsToLSSideOfTable(garrison);
        scn.MoveCardsToLocation(dsSite, rogue3);
        scn.BoardAsPilot(rogue3, zev);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), rogue3), scn.epsilon); //test1
        scn.MoveCardsToLocation(lsSite, zev);
        scn.BoardAsPilot(rogue3, wedge);
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), rogue3), scn.epsilon); //test2
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), zev), scn.epsilon); //test3
    }

    @Test
    public void EchoBaseGarrisonTakesOneListedCardIntoHandDuringEachOfYourTurns() {
        var scn = GetScenario();
        var garrison = scn.GetLSCard("garrison");
        var wedge = scn.GetLSCard("wedge");
        var zev = scn.GetLSCard("zev");
        var luke = scn.GetLSCard("luke");
        var lone = scn.GetLSCard("lone");
        var hothLuke = scn.GetLSCard("hothLuke");

        scn.StartGame();
        //test1: Luke without a Hoth icon and Rebel Troopers may not be taken
        scn.MoveCardsToLSSideOfTable(garrison);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(garrison));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(luke, zev, wedge, lone, hothLuke);
        scn.LSUseCardAction(garrison, "Take card");
        assertEquals(4, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(zev);
        scn.PassAllResponses();
        assertInHand(zev);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(garrison));
    }
}
