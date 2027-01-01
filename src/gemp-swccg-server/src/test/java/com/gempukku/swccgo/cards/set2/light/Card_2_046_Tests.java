package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_2_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("milk", "2_46");
                    put("kabe", "1_14");
                }},
                new HashMap<>() {{
                    put("juice", "1_220");
                    put("hypo", "2_112");
                    put("ito", "2_93");
                }}
        );
    }

    @Test
    public void BlueMilkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("milk").getBlueprint();

        assertEquals("Blue Milk", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BlueMilkLetsYouActivateOneForce() {
        var scn = GetScenario();
        var milk = scn.GetLSCard("milk");

        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(milk);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        int opponentsForce = scn.GetDSForcePileCount();
        scn.LSPlayCard(milk);
        scn.LSChoose("Light");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        assertEquals(opponentsForce, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, milk);
    }

    @Test
    public void BlueMilkLetsOpponentActivateOneForce() {
        var scn = GetScenario();
        var milk = scn.GetLSCard("milk");

        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(milk);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        int opponentsForce = scn.GetDSForcePileCount();
        scn.LSPlayCard(milk);
        scn.LSChoose("Dark");
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertEquals(opponentsForce + 1, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, milk);
    }

    @Test
    public void BlueMilkCancelsJuriJuiceAsLostInterrupt() {
        var scn = GetScenario();
        var milk = scn.GetLSCard("milk");
        var kabe = scn.GetLSCard("kabe");
        var juice = scn.GetDSCard("juice");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, kabe);
        scn.AttachCardsTo(kabe, juice);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(milk);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(milk, "Cancel Juri Juice");
        scn.LSChooseCard(juice);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, juice, milk);
    }

    @Test
    public void BlueMilkCancelsHypoAsLostInterrupt() {
        var scn = GetScenario();
        var milk = scn.GetLSCard("milk");
        var hypo = scn.GetDSCard("hypo");
        var ito = scn.GetDSCard("ito");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, ito);
        scn.AttachCardsTo(ito, hypo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(milk);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(milk, "Cancel Hypo");
        scn.LSChooseCard(hypo);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, hypo, milk);
    }
}
