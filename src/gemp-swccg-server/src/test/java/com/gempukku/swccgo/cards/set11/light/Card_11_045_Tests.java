package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tatooine: Podracer Bay */
public class Card_11_045_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_45");
                    put("arena", "11_44");
                    put("podracer", "11_47");
                    put("one", "1_28");
                    put("two", "2_17");
                    put("five", "2_53");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("race", "11_79");
                    put("dspodracer", "11_96");
                    put("dsone", "1_194");
                    put("dsfive", "1_318");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TatooinePodracerBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: Podracer Bay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Each player has a Podracer with a race destiny and one other card on the Lost Pile; Light Side controls the Podracer Bay, or Dark Side does. */
    private VirtualTableScenario GetRace(boolean lightSideControls) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("arena"), scn.GetDSCard("race"), scn.GetLSCard("podracer"), scn.GetDSCard("dspodracer"));
        scn.StackCardsOn(scn.GetLSCard("podracer"), scn.GetLSCard("two"), scn.GetLSCard("one"));
        scn.GetLSCard("two").setRaceDestinyForPlayer(VirtualTableScenario.LS);
        scn.GetLSCard("one").setRaceDestinyForPlayer(VirtualTableScenario.LS);
        scn.StackCardsOn(scn.GetDSCard("dspodracer"), scn.GetDSCard("dsone"));
        scn.GetDSCard("dsone").setRaceDestinyForPlayer(VirtualTableScenario.DS);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("five"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("dsfive"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), lightSideControls ? scn.GetLSCard("luke") : scn.GetDSCard("vader"));
        return scn;
    }

    @Test
    public void TatooinePodracerBayLightSideMayExchangeTopRaceDestinyWithTopOfLostPileOncePerTurnIfItControls() {
        var scn = GetRace(true);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetLSCard("card")));
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("podracer"), scn.GetLSCard("five")));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("podracer"), scn.GetLSCard("two")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("one")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void TatooinePodracerBayDarkSideMayExchangeTopRaceDestinyWithTopOfLostPileOncePerTurnIfItControls() {
        var scn = GetRace(false);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("dspodracer"), scn.GetDSCard("dsfive")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("dsone")));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetLSCard("card")));
    }
}
