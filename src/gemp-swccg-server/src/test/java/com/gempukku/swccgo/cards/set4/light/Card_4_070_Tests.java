package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_070_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scum", "4_70");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("dengar", "4_100");
                    put("bossk", "200_75");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("resLuk", "4_146");
                    put("nikto", "6_115");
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
    public void WeDontNeedTheirScumStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("scum").getBlueprint();

        assertEquals("We Don't Need Their Scum", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario BattleLukeAgainst(String... opponents) {
        var scn = GetScenario();
        var scum = scn.GetLSCard("scum");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke);
        for (String name : opponents)
            scn.MoveCardsToLocation(dsSite, scn.GetDSCard(name));
        scn.MoveCardsToLSHand(scum);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsSite);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(0);
        scn.PrepareDSDestiny(5);
        scn.SkipBattleDestinyDraws(true);
        return scn;
    }

    @Test
    public void WeDontNeedTheirScumSubtractsTwoDestinyFromAttritionAndTotalPowerWithTwoBountyHunters() {
        //test1: attrition 5 - 3; test2: total power reduced by 3 as well
        var scn = BattleLukeAgainst("dengar", "bossk");
        var scum = scn.GetLSCard("scum");
        int power = scn.GetDSTotalPower() - scn.GetLSTotalPower();
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(scum, "Reduce");
        scn.PassAllResponses();
        assertEquals(2, scn.GetUnpaidLSAttrition()); //test1
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertEquals(power - 3, scn.GetUnpaidLSBattleDamage()); //test2
    }

    @Test
    public void WeDontNeedTheirScumMayBePlayedWithImperialAndBountyHunter() {
        var scn = BattleLukeAgainst("dengar", "trooper", "nikto");
        var scum = scn.GetLSCard("scum");
        assertTrue(scn.LSCardPlayAvailable(scum));
    }

    @Test
    public void WeDontNeedTheirScumMayNotBePlayedWithOnlyOneBountyHunterAndNoImperial() {
        var scn = BattleLukeAgainst("dengar", "nikto");
        var scum = scn.GetLSCard("scum");
        scn.LSExpectDecision("INITIAL_ATTRITION_CALCULATED");
        assertFalse(scn.LSCardPlayAvailable(scum));
    }

    @Test
    public void WeDontNeedTheirScumCancelsResLukRaauf() {
        var scn = GetScenario();
        var scum = scn.GetLSCard("scum");
        var luke = scn.GetLSCard("luke");
        var dengar = scn.GetDSCard("dengar");
        var resLuk = scn.GetDSCard("resLuk");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke, dengar);
        scn.MoveCardsToDSHand(resLuk);
        scn.MoveCardsToLSHand(scum);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.LSPass();
        int destinies = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(resLuk);
        scn.LSPlayCard(scum, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, resLuk);
        assertTrue(scn.GetLSUsedPile().contains(scum));
        assertEquals(destinies, scn.GetDSBattleDestinyCount());
    }
}
