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

public class Card_7_318_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("crawler", "7_318");
                    put("jawa", "1_182");
                    put("jawa2", "12_108");
                    put("wittin", "6_135");
                    put("vader", "1_168");
                    put("bossk", "4_92");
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
    public void WittinsSandcrawlerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("crawler").getBlueprint();

        assertEquals("Wittin's Sandcrawler", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(1, card.getPilotCapacity());
        assertEquals(7, card.getPassengerCapacity());
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SANDCRAWLER);
            add(Keyword.ENCLOSED);
        }});
    }

    private float ImmunityLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void WittinsSandcrawlerDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var crawler = scn.GetDSCard("crawler");

        scn.StartGame();
        scn.MoveCardsToDSHand(crawler);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(crawler);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void WittinsSandcrawlerAndYourJawasAtSameSiteAreImmuneToAttritionLessThanThreeWhileYourJawaIsAboard() {
        var scn = GetScenario();
        //test1: a Jawa at the site but not aboard
        //test2: a Jawa aboard: the vehicle, that Jawa and the other Jawa; not another character
        var crawler = scn.GetDSCard("crawler");
        var jawa = scn.GetDSCard("jawa");
        var jawa2 = scn.GetDSCard("jawa2");
        var vader = scn.GetDSCard("vader");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), crawler, jawa, jawa2, bossk);
        scn.BoardAsPilot(crawler, vader);
        assertEquals(0, ImmunityLessThan(scn, crawler), scn.epsilon); //test1
        assertEquals(0, ImmunityLessThan(scn, jawa), scn.epsilon);
        scn.BoardAsPassenger(crawler, jawa);
        assertEquals(3, ImmunityLessThan(scn, crawler), scn.epsilon); //test2
        assertEquals(3, ImmunityLessThan(scn, jawa), scn.epsilon);
        assertEquals(3, ImmunityLessThan(scn, jawa2), scn.epsilon);
        assertEquals(0, ImmunityLessThan(scn, bossk), scn.epsilon);
    }

    @Test
    public void WittinsSandcrawlerDoesNotProtectJawaAtAnotherSite() {
        var scn = GetScenario();
        var crawler = scn.GetDSCard("crawler");
        var jawa = scn.GetDSCard("jawa");
        var jawa2 = scn.GetDSCard("jawa2");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), crawler, jawa);
        scn.BoardAsPilot(crawler, vader);
        scn.BoardAsPassenger(crawler, jawa);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jawa2);
        assertEquals(3, ImmunityLessThan(scn, crawler), scn.epsilon);
        assertEquals(0, ImmunityLessThan(scn, jawa2), scn.epsilon);
    }

    @Test
    public void WittinsSandcrawlerPowerIsPlusTwoWhileWittinAtSameSite() {
        var scn = GetScenario();
        var crawler = scn.GetDSCard("crawler");
        var wittin = scn.GetDSCard("wittin");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), crawler);
        scn.BoardAsPilot(crawler, vader);
        int power = scn.GetPower(crawler);
        assertEquals(3, power);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wittin);
        assertEquals(power, scn.GetPower(crawler));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wittin);
        assertEquals(power + 2, scn.GetPower(crawler));
    }
}
