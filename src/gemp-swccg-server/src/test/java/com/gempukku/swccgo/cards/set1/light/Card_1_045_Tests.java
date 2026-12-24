package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("memorial", "1_45");
                    put("artoo", "6_3");
                    put("blaster", "1_152");
                    put("rebel", "1_28");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                }},
                40, 40,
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
    public void CrashSiteMemorialStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("memorial").getBlueprint();

        assertEquals("Crash Site Memorial", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
    }

    private void loseInBattle(VirtualTableScenario scn, PhysicalCardImpl card) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("memorial"));
        scn.MoveCardsToLocation(site, card, scn.GetLSCard("han"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(card);
        scn.DSPass();
    }


    @Test
    public void CrashSiteMemorialMayStackYourJustLostDroid() {
        var scn = GetScenario();
        var memorial = scn.GetLSCard("memorial");
        var artoo = scn.GetLSCard("artoo");
        loseInBattle(scn, artoo);
        scn.LSUseCardAction(memorial, "Stack Artoo");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(memorial, artoo));
    }

    @Test
    public void CrashSiteMemorialMayLeaveYourJustLostDroidInLostPile() {
        var scn = GetScenario();
        var memorial = scn.GetLSCard("memorial");
        var artoo = scn.GetLSCard("artoo");
        loseInBattle(scn, artoo);
        assertTrue(scn.LSCardActionAvailable(memorial, "Stack Artoo"));
        scn.LSPass();
        assertInZone(Zone.LOST_PILE, artoo);
    }

    @Test
    public void CrashSiteMemorialDoesNotStackAJustLostRebel() {
        var scn = GetScenario();
        var memorial = scn.GetLSCard("memorial");
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(memorial);
        scn.MoveCardsToLocation(site, rebel, vader, tarkin);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromCardInPlay(rebel);
        assertInZone(Zone.LOST_PILE, rebel);
        assertFalse(scn.IsStackedOn(memorial, rebel));
    }

    @Test
    public void CrashSiteMemorialExchangesOneCardFromHandWithOneStackedHereOncePerDeployPhase() {
        var scn = GetScenario();
        var memorial = scn.GetLSCard("memorial");
        var blaster = scn.GetLSCard("blaster");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(memorial);
        scn.StackCardsOn(memorial, blaster);
        scn.MoveCardsToLSHand(rebel);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(memorial, "Exchange card from hand");
        System.out.println("M "+scn.DescribeDecision(scn.LS)+scn.DescribeDecision(scn.DS));
        scn.PassAllResponses();
        assertInHand(blaster);
        assertTrue(scn.IsStackedOn(memorial, rebel));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(memorial));
    }
}
