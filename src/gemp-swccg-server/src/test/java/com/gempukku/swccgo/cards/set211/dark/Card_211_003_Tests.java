package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Lady Proxima */
public class Card_211_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "211_3"); // Lady Proxima
                    put("dengar", "4_100"); // Dengar
                    put("zuckuss", "4_107"); // Zuckuss
                    put("trooper", "1_194"); // Stormtrooper
                    put("snowtrooper", "3_91"); // Snowtrooper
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
    public void LadyProximaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lady Proxima", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.GANGSTER);
            add(Keyword.LEADER);
        }});
        assertTrue(card.hasPersona(Persona.PROXIMA));
        assertEquals(Species.GRINDALID, card.getSpecies());
    }

    @Test
    public void LadyProximaIsLostAtExteriorSite() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, card);
    }

    @Test
    public void LadyProximaAddsBattleDestinyWithTwoOtherAliens() {
        var scn = GetScenario();


        assertEquals(1 + 1, BattleDestinies(scn, "zuckuss"));
    }

    @Test
    public void LadyProximaAddsNoBattleDestinyWithOnlyOneOtherAlien() {
        var scn = GetScenario();


        assertEquals(1, BattleDestinies(scn, "trooper"));
    }

    @Test
    public void LadyProximaTakesAlienFromTopThreeCardsIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var dengar = scn.GetDSCard("dengar");
        var trooper = scn.GetDSCard("trooper");
        var snowtrooper = scn.GetDSCard("snowtrooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(dengar, trooper, snowtrooper);
        scn.DSUseCardAction(card, "Reveal");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(dengar);
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertInHand(dengar);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card));
    }

    private int BattleDestinies(VirtualTableScenario scn, String companion) {
        var lsSite = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, scn.GetDSCard("card"), scn.GetDSCard("dengar"), scn.GetDSCard(companion), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        return scn.GetDSBattleDestinyCount();
    }
}
