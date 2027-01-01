package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_6_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chadraFan", "6_9");
                    put("kabe", "1_14");
                    put("chamber", "6_81");
                }},
                new HashMap<>() {{
                    put("blaster", "1_317");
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
    public void ChadraFanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chadraFan").getBlueprint();

        assertEquals("Chadra-Fan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THIEF);
        }});
    }

    @Test
    public void ChadraFanIsPowerAndForfeitPlusTwoWhileKabeAtAudienceChamber() {
        var scn = GetScenario();
        var chadraFan = scn.GetLSCard("chadraFan");
        var kabe = scn.GetLSCard("kabe");
        var chamber = scn.GetLSCard("chamber");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(dsSite, chadraFan, kabe);
        assertEquals(1, scn.GetPower(chadraFan));
        assertEquals(2, scn.GetForfeit(chadraFan));
        scn.MoveCardsToLocation(chamber, kabe);
        assertEquals(3, scn.GetPower(chadraFan));
        assertEquals(4, scn.GetForfeit(chadraFan));
    }

    private VirtualTableScenario GetGlance(String card) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chadraFan"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("chadraFan"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ChadraFanMayStealAGlancedCharacterWeaponIntoHand() {
        var scn = GetGlance("blaster");
        var blaster = scn.GetDSCard("blaster");
        scn.LSDismissRevealedCards();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertInZone(Zone.HAND, blaster);
        assertEquals(scn.LS, blaster.getZoneOwner());
        assertEquals(0, scn.GetDSHandCount());
    }

    @Test
    public void ChadraFanMayDeclineToStealAGlancedCharacterWeapon() {
        var scn = GetGlance("blaster");
        scn.LSDismissRevealedCards();
        scn.LSChooseNo();
        assertEquals(scn.DS, scn.GetDSCard("blaster").getZoneOwner());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("chadraFan")));
    }

    @Test
    public void ChadraFanLeavesOtherGlancedCardsInOpponentsHand() {
        var scn = GetGlance("trooper");
        scn.LSDismissRevealedCards();
        assertEquals(scn.DS, scn.GetDSCard("trooper").getZoneOwner());
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }
}
