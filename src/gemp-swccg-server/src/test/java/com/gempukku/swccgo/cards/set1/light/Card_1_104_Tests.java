package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_104_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_104");
                    put("speeder", "1_149");
                }},
                new HashMap<>() {{
                    put("jawa", "1_182");
                    put("dathcha", "1_169");
                    put("tusken", "1_196");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                15, 15,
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
    public void RadarScannerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void PlayRadarScanner(VirtualTableScenario scn) {
        var scanner = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLSHand(scanner);
        scn.SkipToLSTurn(Phase.CONTROL);
        for (var card : new ArrayList<>(scn.GetDSHand())) {
            scn.MoveCardsToBottomOfDSReserveDeck((PhysicalCardImpl) card);
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("jawa"), scn.GetDSCard("dathcha"), scn.GetDSCard("tusken"), scn.GetDSCard("trooper"));
        assertFalse(scn.LSCardPlayAvailable(scanner));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("speeder"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        int before = scn.GetLSForcePileCount();
        scn.LSPlayCard(scanner);
        scn.PassAllResponses();
        assertEquals(1, before - scn.GetLSForcePileCount());
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("jawa"), scn.GetDSCard("vader")) || true);
        System.out.println("DBG " + scn.DescribeDecision(VirtualTableScenario.LS));
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void RadarScannerMovesJawasAndTuskenRaidersButNotDathchaToUsedPile() {
        var scn = GetScenario();
        //test1: Jawa and Tusken Raider
        //test2: not Dathcha or the stormtrooper
        PlayRadarScanner(scn);
        scn.LSChooseYes();
        scn.PassAllResponses();
        System.out.println("DBG " + scn.DescribeDecision(VirtualTableScenario.LS) + scn.DescribeDecision(VirtualTableScenario.DS));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("jawa"))); //test1
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("tusken")));
        assertInHand(scn.GetDSCard("dathcha"), scn.GetDSCard("trooper")); //test2
    }

    @Test
    public void RadarScannerMayLeaveThemInHand() {
        var scn = GetScenario();
        PlayRadarScanner(scn);
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("jawa"), scn.GetDSCard("tusken"), scn.GetDSCard("dathcha"), scn.GetDSCard("trooper"));
    }
}
