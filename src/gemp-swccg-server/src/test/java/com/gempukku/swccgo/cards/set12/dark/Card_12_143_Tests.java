package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Wipe Them Out, All Of Them */
public class Card_12_143_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alien", "6_9"); // Chadra-Fan
                    put("kabe", "1_14"); // Kabe
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("gift", "1_82"); // Gift Of The Mentor
                }},
                new HashMap<>() {{
                    put("card", "12_143"); // Wipe Them Out, All Of Them
                    put("vader", "1_168"); // Darth Vader
                    put("system", "1_282"); // Dantooine
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WipeThemOutAllOfThemStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Wipe Them Out, All Of Them", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side adds two battle destiny to its one in a battle at the location, and this returns how many it draws. */
    private int GetOpponentsBattleDestinyDraws(VirtualTableScenario scn, PhysicalCardImpl other) {
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("obi"), other, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("gift"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.LSPlayCard(scn.GetLSCard("gift"), "Add two battle destiny");
        scn.PassAllResponses();
        return scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, true);
    }

    @Test
    public void WipeThemOutAllOfThemLimitsOpponentToTwoBattleDestinyWithNonUniqueAlienInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(2, GetOpponentsBattleDestinyDraws(scn, scn.GetLSCard("alien")));
    }

    @Test
    public void WipeThemOutAllOfThemDoesNotLimitOpponentsBattleDestinyWithUniqueAlienInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(3, GetOpponentsBattleDestinyDraws(scn, scn.GetLSCard("kabe")));
    }

    @Test
    public void WipeThemOutAllOfThemLimitsOpponentToTwoBattleDestinyWithNonUniqueStarfighterInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("system"));
        assertEquals(2, scn.GetLSBattleDestinyLimit());
    }

    @Test
    public void WipeThemOutAllOfThemLetsOwnerActivateOneForceOnceDuringOpponentsTurnWhileOccupyingBattlegroundSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void WipeThemOutAllOfThemMayNotActivateForceDuringOwnersTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void WipeThemOutAllOfThemMayNotActivateForceWithoutOccupyingBattlegroundSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
