package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Weapons Display */
public class Card_601_069_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                    put("kessel", "1_126"); // Kessel
                    put("leia", "1_17"); // Leia Organa
                    put("card", "601_69"); // Weapons Display
                }},
                new HashMap<>() {{
                    put("zuckuss", "223_3"); // Zuckuss With Snare Rifle
                    put("storm", "1_194"); // Stormtrooper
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
    public void WeaponsDisplayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Weapons Display", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.LEGACY_BLOCK_D);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void WeaponsDisplayMakesOpponentLoseTwoForceWhenTheyExcludeCharacterFromBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetDSCard("zuckuss"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareDSDestiny(3);
        int life = scn.GetDSLifeForceRemaining();
        scn.DSUseCardAction(scn.GetDSCard("zuckuss"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 2, scn.GetDSLifeForceRemaining());
    }
    private VirtualTableScenario EndOfOpponentsTurn(boolean deploy, boolean controlSystem) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        if (controlSystem) scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("xwing"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("leia"));
        scn.MoveCardsToDSHand(scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.DEPLOY);
        if (deploy) {
            scn.DSDeployCard(scn.GetDSCard("storm"));
            scn.DSChooseCard(scn.GetLSStartingLocation());
            scn.PassAllResponses();
        }
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        return scn;
    }
    @Test
    public void WeaponsDisplayRetrievesForceAtEndOfTurnOpponentDeployedAbilityButDidNotBattle() {
        var scn = EndOfOpponentsTurn(true, true);
        for (int i = 0; i < 30 && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
    }
    @Test
    public void WeaponsDisplayDoesNotRetrieveWithoutDeployedAbilityOrTwoBattlegrounds() {
        var scn = EndOfOpponentsTurn(false, true);
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(1, scn.GetLSLostPileCount());
        scn = EndOfOpponentsTurn(true, false);
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(1, scn.GetLSLostPileCount());
    }
}
