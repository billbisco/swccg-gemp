package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lifeform", "12_39");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("lobel", "7_186");
                    put("bossk", "4_92");
                    put("tie", "1_304");
                    put("vader", "1_168");
                    put("alter", "1_234");
                    put("kessel", "1_288");
                    put("dining", "5_168");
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
    public void AnotherPatheticLifeformStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lifeform").getBlueprint();

        assertEquals("Another Pathetic Lifeform", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AnotherPatheticLifeformDeploysOnTable() {
        var scn = GetScenario();
        var lifeform = scn.GetLSCard("lifeform");

        scn.StartGame();
        scn.MoveCardsToLSHand(lifeform);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(lifeform);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, lifeform);
    }

    @Test
    public void AnotherPatheticLifeformActivatesOneForceOnceDuringEachOfOpponentsTurnsIfYouOccupyBattlegroundSite() {
        var scn = GetScenario();
        //test1: 1 Force, once this turn
        //test2: not in your turn
        //test3: again in opponent's next turn
        var lifeform = scn.GetLSCard("lifeform");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(lifeform);
        scn.MoveCardsToLocation(dsLocation, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(lifeform);
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount()); //test1
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(lifeform));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(lifeform)); //test2
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(lifeform)); //test3
    }

    @Test
    public void AnotherPatheticLifeformDoesNotActivateForceIfYouOccupyNoBattlegroundSite() {
        var scn = GetScenario();
        var lifeform = scn.GetLSCard("lifeform");
        var luke = scn.GetLSCard("luke");
        var dining = scn.GetDSCard("dining");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(lifeform);
        scn.MoveLocationToTable(dining);
        scn.MoveCardsToLocation(dining, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(lifeform));
    }

    /** Dark Side battles Luke at the Marketplace; returns its limit of battle destiny draws. */
    private int BattleDestinyLimit(VirtualTableScenario scn, PhysicalCardImpl... darkCards) {
        var lifeform = scn.GetLSCard("lifeform");
        var luke = scn.GetLSCard("luke");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(lifeform);
        scn.MoveCardsToLocation(dsLocation, luke);
        scn.MoveCardsToLocation(dsLocation, darkCards);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        assertEquals(Integer.MAX_VALUE, scn.GetLSBattleDestinyLimit());
        return scn.GetDSBattleDestinyLimit();
    }

    @Test
    public void AnotherPatheticLifeformOpponentMayNotDrawMoreThanTwoBattleDestinyWithNonUniqueAlienInBattle() {
        var scn = GetScenario();
        var lobel = scn.GetDSCard("lobel");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        assertEquals(2, BattleDestinyLimit(scn, vader, lobel));
    }

    @Test
    public void AnotherPatheticLifeformOpponentMayDrawAnyNumberOfBattleDestinyWithUniqueAlienInBattle() {
        var scn = GetScenario();
        var bossk = scn.GetDSCard("bossk");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        assertEquals(Integer.MAX_VALUE, BattleDestinyLimit(scn, vader, bossk, scn.GetDSFiller(1)));
    }

    @Test
    public void AnotherPatheticLifeformOpponentMayNotDrawMoreThanTwoBattleDestinyWithNonUniqueStarfighterInBattle() {
        var scn = GetScenario();
        var lifeform = scn.GetLSCard("lifeform");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(lifeform);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, tie, xwing);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(kessel);
        assertEquals(2, scn.GetDSBattleDestinyLimit());
    }

    @Test
    public void AnotherPatheticLifeformIsImmuneToAlter() {
        var scn = GetScenario();
        var lifeform = scn.GetLSCard("lifeform");
        var vader = scn.GetDSCard("vader");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(lifeform);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
