package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("freon", "12_5");
                    put("luke", "1_19");
                    put("strong", "1_116");
                    put("corridor", "7_114");
                    put("loje", "6_27");
                }},
                new HashMap<>() {{
                    put("mosep", "2_97");
                    put("trevagg", "1_176");
                    put("vader", "1_168");
                    put("conflict", "5_139");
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
    public void FreonDrevanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("freon").getBlueprint();

        assertEquals("Freon Drevan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.XEXTO, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void FreonDrevanCancelsGameTextOfOpponentsAccountantsAndTaxCollectorsAtSameOrAdjacentSite() {
        var scn = GetScenario();
        var freon = scn.GetLSCard("freon");
        var corridor = scn.GetLSCard("corridor");
        var loje = scn.GetLSCard("loje");
        var mosep = scn.GetDSCard("mosep");
        var trevagg = scn.GetDSCard("trevagg");
        var vader = scn.GetDSCard("vader");
        //test1: accountant at the same site
        //test2: tax collector at an adjacent site
        //test3: neither your own accountant nor another character
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), freon, mosep, vader, loje);
        scn.MoveCardsToLocation(corridor, trevagg);
        assertTrue(scn.IsAdjacentTo(scn.GetLSStartingLocation(), corridor));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), mosep)); //test1
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), trevagg)); //test2
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), loje)); //test3
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), vader));
    }

    @Test
    public void FreonDrevanDoesNotCancelGameTextOfTaxCollectorAtNonAdjacentSite() {
        var scn = GetScenario();
        var freon = scn.GetLSCard("freon");
        var trevagg = scn.GetDSCard("trevagg");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), freon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trevagg);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), trevagg));
    }

    /** Light Side draws battle destiny with Freon at the given site; stops at Dark Side's response to the drawn destiny. */
    private void DrawDestiny(VirtualTableScenario scn, PhysicalCardImpl freonsSite) {
        var freon = scn.GetLSCard("freon");
        var luke = scn.GetLSCard("luke");
        var loje = scn.GetLSCard("loje");
        var vader = scn.GetDSCard("vader");
        var conflict = scn.GetDSCard("conflict");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, loje, vader);
        scn.MoveCardsToLocation(freonsSite, freon);
        scn.MoveCardsToDSHand(conflict);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    }

    @Test
    public void FreonDrevanYourBattleDestinyDrawsMayNotBeCanceledWhileInBattleAtSite() {
        var scn = GetScenario();
        var conflict = scn.GetDSCard("conflict");

        DrawDestiny(scn, scn.GetLSStartingLocation());
        assertTrue(scn.DSDecisionAvailable("DESTINY_DRAWN"));
        assertFalse(scn.DSCardPlayAvailable(conflict));
    }

    @Test
    public void FreonDrevanYourBattleDestinyDrawsMayBeCanceledWhileNotInBattle() {
        var scn = GetScenario();
        var conflict = scn.GetDSCard("conflict");

        DrawDestiny(scn, scn.GetDSStartingLocation());
        assertTrue(scn.DSCardPlayAvailable(conflict));
    }

    /** Total of the battle destinies (each 1) Light Side draws when it may draw three. */
    private int TotalDestiny(VirtualTableScenario scn, PhysicalCardImpl freonsSite) {
        var freon = scn.GetLSCard("freon");
        var luke = scn.GetLSCard("luke");
        var strong = scn.GetLSCard("strong");
        var loje = scn.GetLSCard("loje");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, loje, vader);
        scn.MoveCardsToLocation(freonsSite, freon);
        scn.MoveCardsToLSHand(strong);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.LSPlayCard(strong);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(1);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassAllResponses();
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void FreonDrevanLimitsYouToTwoBattleDestinyWhileInBattleAtSite() {
        var scn = GetScenario();
        assertEquals(2, TotalDestiny(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void FreonDrevanDoesNotLimitYourBattleDestinyWhileNotInBattle() {
        var scn = GetScenario();
        assertEquals(3, TotalDestiny(scn, scn.GetDSStartingLocation()));
    }
}
