package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_152_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("crawler", "7_152");
                    put("jawa", "1_12");
                    put("jawa2", "1_12");
                    put("jawa3", "1_12");
                    put("kalit", "6_22");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("dsjawa", "1_182");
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
    public void KalitsSandcrawlerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("crawler").getBlueprint();

        assertEquals("Kalit's Sandcrawler", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SANDCRAWLER);
            add(Keyword.ENCLOSED);
        }});
        assertEquals(1, card.getPilotCapacity());
        assertEquals(7, card.getPassengerCapacity());
    }

    @Test
    public void KalitsSandcrawlerDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var crawler = scn.GetLSCard("crawler");

        scn.StartGame();
        scn.MoveCardsToLSHand(crawler);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(crawler);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    /** Immunity to attrition less than this value. */
    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void KalitsSandcrawlerAndYourJawasAtSameSiteAreImmuneToAttritionLessThanThreeWhileYourJawaIsAboard() {
        var scn = GetScenario();
        var crawler = scn.GetLSCard("crawler");
        var jawa = scn.GetLSCard("jawa");
        var jawa2 = scn.GetLSCard("jawa2");
        var jawa3 = scn.GetLSCard("jawa3");
        var luke = scn.GetLSCard("luke");
        var dsjawa = scn.GetDSCard("dsjawa");
        //test1: the vehicle, the Jawa aboard, the Jawa at the same site
        //test2: not Luke, the opponent's Jawa or a Jawa at another site
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), crawler, jawa2, luke, dsjawa);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jawa3);
        scn.BoardAsPilot(crawler, jawa);
        assertEquals(3, Immunity(scn, crawler), scn.epsilon); //test1
        assertEquals(3, Immunity(scn, jawa), scn.epsilon);
        assertEquals(3, Immunity(scn, jawa2), scn.epsilon);
        assertEquals(3, Immunity(scn, luke), scn.epsilon); //test2: his own immunity
        assertEquals(0, Immunity(scn, dsjawa), scn.epsilon);
        assertEquals(0, Immunity(scn, jawa3), scn.epsilon);
    }

    @Test
    public void KalitsSandcrawlerImmunityIsLessThanFiveWithKalitAtSameSite() {
        var scn = GetScenario();
        var crawler = scn.GetLSCard("crawler");
        var jawa = scn.GetLSCard("jawa");
        var jawa2 = scn.GetLSCard("jawa2");
        var kalit = scn.GetLSCard("kalit");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), crawler, jawa2, kalit);
        scn.BoardAsPilot(crawler, jawa);
        assertEquals(5, Immunity(scn, crawler), scn.epsilon);
        assertEquals(5, Immunity(scn, jawa2), scn.epsilon);
    }

    @Test
    public void KalitsSandcrawlerGivesNoImmunityWithoutYourJawaAboard() {
        var scn = GetScenario();
        var crawler = scn.GetLSCard("crawler");
        var jawa2 = scn.GetLSCard("jawa2");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), crawler, jawa2, luke);
        scn.BoardAsPilot(crawler, luke);
        assertEquals(0, Immunity(scn, crawler), scn.epsilon);
        assertEquals(0, Immunity(scn, jawa2), scn.epsilon);
    }
}
