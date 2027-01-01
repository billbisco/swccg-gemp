package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Podracer Collision */
public class Card_11_085_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("anakins", "11_47"); // Anakin's Podracer
                    put("backup", "2_58"); // Wookiee Roar
                    put("gift", "1_86"); // Help Me Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("card", "11_85"); // Podracer Collision
                    put("arena", "11_94"); // Tatooine: Podrace Arena
                    put("boonta", "11_79"); // Boonta Eve Podrace
                    put("sebulbas", "11_97"); // Sebulba's Podracer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PodracerCollisionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Podracer Collision", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PodracerCollisionSearchesReserveDeckJustVerifiedAndPlacesOneInterruptOutOfPlay() {
        var scn = GetScenario();
        //test1: only the Interrupt may be chosen; test2: out of play; test3: Used Interrupt
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("backup"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("gift"));
        scn.LSPlayCard(scn.GetLSCard("backup"), "Take Chewie");
        scn.PassAllResponsesUntil("Verify");
        scn.LSPass();
        scn.DSPass();
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponsesUntil("out of play");
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(scn.GetLSCard("gift"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("gift")); //test2
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card")); //test3
    }

    @Test
    public void PodracerCollisionLosesOneForceToReturnRandomRaceDestinyFromPodracerToOwnersHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("arena"));
        scn.AttachCardsTo(scn.GetDSCard("arena"), scn.GetDSCard("boonta"));
        scn.MoveCardsToLocation(scn.GetDSCard("arena"), scn.GetLSCard("anakins"), scn.GetDSCard("sebulbas"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn.DSUseCardAction(scn.GetDSCard("boonta"), "Initiate a Podrace");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetDSCard("boonta"), "Draw race destiny");
        scn.PassAllResponsesUntil("as a race destiny");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("as a race destiny");
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("anakins"), scn.GetLSDestiny(7)));
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Return a race destiny");
        scn.DSChooseCard(scn.GetLSCard("anakins"));
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInHand(scn.GetLSDestiny(7));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
        assertEquals(lost + 2, scn.GetDSLostPileCount());
    }
}
