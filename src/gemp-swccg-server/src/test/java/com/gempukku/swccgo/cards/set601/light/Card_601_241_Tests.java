package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Don't Tread On Me */
public class Card_601_241_Tests {
    protected VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DeclineLSStartingInterrupt);
    }

    protected VirtualTableScenario GetScenario(StartingSetup startingInterrupt) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "11_18"); // Great Shot, Kid!
                    put("bacta", "3_32"); // Bacta Tank
                    put("card", "601_241"); // Don't Tread On Me
                }},
                new HashMap<>() {{

                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                startingInterrupt,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DontTreadOnMeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Don't Tread On Me", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_1);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Plays the card as the starting interrupt. */
    private static final StartingSetup PLAY_CARD = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("card"));
        }
    };
    @Test
    public void DontTreadOnMeDeploysFreeEffectAlwaysImmuneToAlterFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("effect"), scn.GetLSCard("bacta"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("effect"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("effect").getZone().isInPlay());
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("card")));
    }
    @Test
    public void DontTreadOnMeAsStartingInterruptDrawsUpToTwelveCards() {
        var scn = GetScenario(PLAY_CARD);
        scn.StartGame(false);
        scn.LSExpectDecision("Choose number of cards to draw in starting hand");
        assertEquals("12", scn.LSGetFirstADParam("max"));
        scn.LSDecided(12);
        scn.PassAllResponses();
        assertEquals(12, scn.GetLSHandCount());
        assertFalse(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }
}
