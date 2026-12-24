package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** We Wish To Board At Once */
public class Card_12_072_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("weWishToBoardAtOnce", "12_72");
                    put("siesta", "1_51"); // Jawa Siesta
                    put("kessel", "1_52"); // Kessel Run
                    put("radiant", "12_92"); // Radiant VII
                    put("racer", "11_30"); // A Step Backward
                    put("sense", "1_109"); // Sense
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{ }},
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
    public void WeWishToBoardAtOnceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("weWishToBoardAtOnce").getBlueprint();
        
        assertEquals("We Wish To Board At Once", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void WeWishToBoardAtOnceTakesAnEffectOfAnyKindIntoHandForThreeForce() {
        var scn = GetScenario();
        //test1: Effect and Utinni Effect
        var weWishToBoardAtOnce = scn.GetLSCard("weWishToBoardAtOnce");
        var siesta = scn.GetLSCard("siesta");
        var kessel = scn.GetLSCard("kessel");
        var radiant = scn.GetLSCard("radiant");
        var racer = scn.GetLSCard("racer");
        var sense = scn.GetLSCard("sense");
        scn.StartGame();
        scn.MoveCardsToLSHand(weWishToBoardAtOnce);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.MoveCardsToTopOfLSReserveDeck(siesta, kessel, radiant, racer, sense);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(weWishToBoardAtOnce, "Take Effect");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(siesta, kessel)); //test1
        assertTrue(scn.LSGetSelectableCount() < 5);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertInHand(kessel);
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, weWishToBoardAtOnce);
    }

    @Test
    public void WeWishToBoardAtOnceTakesRadiantVIIOrAPodracerInterruptIntoHandForFree() {
        var scn = GetScenario();
        var weWishToBoardAtOnce = scn.GetLSCard("weWishToBoardAtOnce");
        var siesta = scn.GetLSCard("siesta");
        var radiant = scn.GetLSCard("radiant");
        var racer = scn.GetLSCard("racer");
        var sense = scn.GetLSCard("sense");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveCardsToLSHand(weWishToBoardAtOnce);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.MoveCardsToTopOfLSReserveDeck(siesta, radiant, racer, sense, xwing);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(weWishToBoardAtOnce, "Take Effect"));
        scn.LSPlayCard(weWishToBoardAtOnce);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(radiant, racer));
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(racer);
        scn.PassAllResponses();
        assertInHand(racer);
    }
}
