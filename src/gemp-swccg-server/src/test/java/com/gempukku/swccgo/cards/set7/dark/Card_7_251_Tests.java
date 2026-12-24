package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_251_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("heavy", "7_251");
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("cannon", "2_158");
                    put("atst", "8_172");
                    put("dual", "8_178");
                    put("rifle", "1_314");
                    put("vader", "1_168");
                    put("market", "12_176");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HeavyFireZoneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("heavy").getBlueprint();

        assertEquals("Heavy Fire Zone", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void InitiateBattle(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        var heavy = scn.GetDSCard("heavy");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tie, xwing);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), tie2);
        scn.MoveCardsToDSHand(heavy);
        scn.DrainDSForcePileTo(0);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
    }

    @Test
    public void HeavyFireZoneDeploysStarshipWeaponFromHandForFreeWhenBattleJustInitiated() {
        var scn = GetScenario();
        //test1: only on your participating starship
        //test2: without using Force
        var heavy = scn.GetDSCard("heavy");
        var tie = scn.GetDSCard("tie");
        var cannon = scn.GetDSCard("cannon");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        scn.MoveCardsToDSHand(cannon, rifle);
        InitiateBattle(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(heavy, "from hand");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tie, cannon)); //test1
        assertEquals(force, scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.TOP_OF_USED_PILE, heavy);
    }

    @Test
    public void HeavyFireZoneDeploysStarshipWeaponFromReserveDeckForFree() {
        var scn = GetScenario();
        var heavy = scn.GetDSCard("heavy");
        var tie = scn.GetDSCard("tie");
        var cannon = scn.GetDSCard("cannon");
        var dual = scn.GetDSCard("dual");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        scn.MoveCardsToBottomOfDSReserveDeck(cannon, rifle, dual);
        InitiateBattle(scn);
        assertFalse(scn.DSCardPlayAvailable(heavy, "from hand"));
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(heavy, "from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(cannon);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tie, cannon));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void HeavyFireZoneDeploysVehicleWeaponFromHand() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var heavy = scn.GetDSCard("heavy");
        var atst = scn.GetDSCard("atst");
        var dual = scn.GetDSCard("dual");
        var vader = scn.GetDSCard("vader");

        var site = scn.GetDSCard("market");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, atst, luke);
        scn.BoardAsPilot(atst, vader);
        scn.MoveCardsToDSHand(heavy, dual);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSPlayCard(heavy, "from hand");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(atst, dual));
    }

    @Test
    public void HeavyFireZoneCannotBePlayedAfterBattleHasBegun() {
        var scn = GetScenario();
        var heavy = scn.GetDSCard("heavy");
        var cannon = scn.GetDSCard("cannon");

        scn.StartGame();
        scn.MoveCardsToDSHand(cannon);
        InitiateBattle(scn);
        assertTrue(scn.DSCardPlayAvailable(heavy));
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(heavy));
    }

    @Test
    public void HeavyFireZoneNeedsYourParticipatingVehicleOrStarship() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var heavy = scn.GetDSCard("heavy");
        var tie = scn.GetDSCard("tie");
        var cannon = scn.GetDSCard("cannon");
        var vader = scn.GetDSCard("vader");

        var site = scn.GetDSCard("market");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, vader, luke);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tie);
        scn.MoveCardsToDSHand(heavy, cannon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertTrue(scn.DSDecisionAvailable("BATTLE_INITIATED"));
        assertFalse(scn.DSCardPlayAvailable(heavy));
    }
}
