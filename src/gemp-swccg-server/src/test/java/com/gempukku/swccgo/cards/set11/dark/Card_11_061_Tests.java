package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("sense", "1_109");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("rachalt", "11_61");
                    put("rifle", "1_312");
                    put("scout", "8_171");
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
    public void RachaltHystStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rachalt").getBlueprint();

        assertEquals("Rachalt Hyst", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SNIVVIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void RachaltHystAddsTwoToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        var rachalt = scn.GetDSCard("rachalt");
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, scout);
        int power = scout.getBlueprint().getPower().intValue();
        scn.BoardAsPilot(scout, rachalt);
        assertEquals(power + 2, scn.GetPower(scout));
    }

    /** Dark Side battles Luke and Obi-Wan at the Marketplace; Light Side has drawn the card for battle destiny. */
    private void DrawForBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl drawn, PhysicalCardImpl rachaltsLocation) {
        var luke = scn.GetLSCard("luke");
        var obi = scn.GetLSCard("obi");
        var rachalt = scn.GetDSCard("rachalt");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(rachaltsLocation, rachalt);
        scn.MoveCardsToLocation(dsLocation, luke, obi, scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.EnsureDSForcePile(4);
        scn.SkipToPowerSegment();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.MoveCardsToTopOfLSReserveDeck(drawn);
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    }

    @Test
    public void RachaltHystMayUseTwoForceToMakeInterruptDrawnForDestinyLost() {
        var scn = GetScenario();
        var sense = scn.GetLSCard("sense");
        var rachalt = scn.GetDSCard("rachalt");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        DrawForBattleDestiny(scn, sense, dsLocation);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(rachalt, "Make destiny card lost");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, sense);
    }

    @Test
    public void RachaltHystMayDeclineToMakeInterruptLost() {
        var scn = GetScenario();
        var sense = scn.GetLSCard("sense");
        var rachalt = scn.GetDSCard("rachalt");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        DrawForBattleDestiny(scn, sense, dsLocation);
        assertTrue(scn.DSCardActionAvailable(rachalt, "Make destiny card lost"));
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, sense);
    }

    @Test
    public void RachaltHystMayNotMakeOtherDestinyCardLost() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var rachalt = scn.GetDSCard("rachalt");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        DrawForBattleDestiny(scn, wedge, dsLocation);
        assertFalse(scn.DSCardActionAvailable(rachalt));
    }

    @Test
    public void RachaltHystMayNotMakeInterruptLostInBattleWithoutHer() {
        var scn = GetScenario();
        var sense = scn.GetLSCard("sense");
        var rachalt = scn.GetDSCard("rachalt");

        scn.StartGame();
        var lsLocation = scn.GetLSStartingLocation();
        DrawForBattleDestiny(scn, sense, lsLocation);
        assertFalse(scn.DSCardActionAvailable(rachalt));
    }

    @Test
    public void RachaltHystAddsOneToForceDrainWhileArmedWithWeaponAtSite() {
        var scn = GetScenario();
        var rachalt = scn.GetDSCard("rachalt");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, rachalt);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), dsLocation, scn.DS), scn.epsilon);
        scn.AttachCardsTo(rachalt, rifle);
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), dsLocation, scn.DS), scn.epsilon);
    }
}
