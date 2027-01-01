package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Projective Telepathy */
public class Card_216_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("djas", "1_171"); // Djas Puhr
                    put("card", "216_12"); // Projective Telepathy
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
    public void ProjectiveTelepathyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Projective Telepathy", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void ProjectiveTelepathyDrawsTopCardOfForcePile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        var top = scn.GetTopOfDSForcePile();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInHand(top);
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
    }
    private int LightSideBattleDestinyAfterTargeting(boolean here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("djas"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("card"), "location");
        scn.DSChooseCard(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        return scn.GetLSBattleDestinyCount();
    }
    @Test
    public void ProjectiveTelepathyRequiresOpponentToHaveAbilitySevenForBattleDestinyAtTargetedLocation() {
        assertEquals(0, LightSideBattleDestinyAfterTargeting(true));
        assertEquals(1, LightSideBattleDestinyAfterTargeting(false));
    }

    @Test
    public void ProjectiveTelepathyMayOnlyTargetLocationDuringOpponentsControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "location"));
    }

    @Test
    public void ProjectiveTelepathyMayBeTakenIntoHandIfDrawnForDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("djas"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.LSChooseNo();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("card"));
        scn.DSChooseYes();
        for (int i = 0; i < 30 && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("card"));
    }
}
