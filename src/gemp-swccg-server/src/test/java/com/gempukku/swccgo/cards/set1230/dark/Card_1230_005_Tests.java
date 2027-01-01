package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("fozec", "1230_5");
                    put("agent", "1263_6");
                    put("stormtrooper", "1_194");
                    put("ship", "1_301");
                    put("dantooine", "1_282");
                    put("dark", "8_161");
                    put("ancient", "8_158");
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
    public void FozecStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fozec").getBlueprint();

        assertEquals("Fozec", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void startBattle(VirtualTableScenario scn, PhysicalCardImpl companion) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("fozec"), companion, scn.GetLSCard("han"));
        scn.MoveCardsToTopOfOwnLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
    }

    private int opponentsDrain(VirtualTableScenario scn, PhysicalCardImpl site) {
        return Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.LS));
    }


    @Test
    public void FozecAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var fozec = scn.GetDSCard("fozec");
        var ship = scn.GetDSCard("ship");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, ship);
        int withoutFozec = scn.GetPower(ship);
        scn.BoardAsPilot(ship, fozec);
        assertEquals(withoutFozec + 2, scn.GetPower(ship));
    }

    @Test
    public void FozecReducesOpponentsForceDrainsAtRelatedLocationsOnlyWhileUndercover() {
        var scn = GetScenario();
        var fozec = scn.GetDSCard("fozec");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(ancient, han);
        int related = opponentsDrain(scn, ancient);
        int unrelated = opponentsDrain(scn, scn.GetDSStartingLocation());

        scn.MoveCardsToLocation(dark, fozec);
        assertEquals(related, opponentsDrain(scn, ancient)); //not Undercover
        scn.MakeCardGoUndercover(fozec);
        assertEquals(related - 1, opponentsDrain(scn, ancient));
        assertEquals(unrelated, opponentsDrain(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void FozecWithAnIsbAgentRetrievesTwoForceWhenOpponentDrawsMoreThanTwo() {
        var scn = GetScenario();
        var fozec = scn.GetDSCard("fozec");
        var agent = scn.GetDSCard("agent");
        startBattle(scn, agent);
        int lost = scn.GetDSLostPileCount();
        scn.PrepareLSDestiny(3);
        scn.DSUseCardAction(fozec, "Cause opponent to draw destiny");
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(lost - 2, scn.GetDSLostPileCount());

        //once during battle
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(fozec));
    }

    @Test
    public void FozecMayDeclineToRetrieveForce() {
        var scn = GetScenario();
        var fozec = scn.GetDSCard("fozec");
        var agent = scn.GetDSCard("agent");
        startBattle(scn, agent);
        int lost = scn.GetDSLostPileCount();
        scn.PrepareLSDestiny(3);
        scn.DSUseCardAction(fozec, "Cause opponent to draw destiny");
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void FozecRetrievesNoForceWhenOpponentDrawsTwo() {
        var scn = GetScenario();
        var fozec = scn.GetDSCard("fozec");
        var agent = scn.GetDSCard("agent");
        startBattle(scn, agent);
        int lost = scn.GetDSLostPileCount();
        scn.PrepareLSDestiny(2);
        scn.DSUseCardAction(fozec, "Cause opponent to draw destiny");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void FozecWithoutAnIsbAgentCausesNoDestinyDraw() {
        var scn = GetScenario();
        var fozec = scn.GetDSCard("fozec");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        startBattle(scn, stormtrooper);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(fozec));
    }
}
