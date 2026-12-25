package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_13_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("hallway", "13_57");
                    put("bay", "14_111");
                    put("stormtrooper", "1_194");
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
    public void BlockadeFlagshipHallwayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hallway").getBlueprint();

        assertEquals("Blockade Flagship: Hallway", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals("Your Jedi deploy +2 here.", card.getLocationLightSideGameText());
        assertEquals("If you occupy, your Force generation is +1 here, and opponent's characters may not move from here.", card.getLocationDarkSideGameText());
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.STARSHIP_SITE);
            add(Icon.MOBILE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BlockadeFlagshipHallwayMakesLightSideJediDeployTwoMoreHere() {
        var scn = GetScenario();
        var hallway = scn.GetDSCard("hallway");
        var obiwan = scn.GetLSCard("obiwan");

        scn.StartGame();
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLSHand(obiwan);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(obiwan);
        scn.LSChooseCard(hallway);
        scn.PassAllResponses();
        assertEquals(force - 7, scn.GetLSForcePileCount());
    }

    @Test
    public void BlockadeFlagshipHallwayAddsForceGenerationAndStopsOpponentsMovementOnlyWhileDarkSideOccupies() {
        //test1: Dark Side does not occupy; test2: Dark Side occupies: Force generation +1 and the opponent's character stays; test3: Dark Side's own may move
        for (boolean occupied : new boolean[] {false, true}) {
            var scn = GetScenario();
            var hallway = scn.GetDSCard("hallway");
            var stormtrooper = scn.GetDSCard("stormtrooper");
            var trooper = scn.GetLSCard("trooper");
            var mq = scn.game().getModifiersQuerying();

            scn.StartGame();
            scn.MoveLocationToTable(hallway);
            scn.MoveLocationToTable(scn.GetDSCard("bay"));
            float generation = mq.getForceGenerationFromLocation(scn.gameState(), hallway, VirtualTableScenario.DS);
            scn.MoveCardsToLocation(hallway, trooper);
            if (occupied) scn.MoveCardsToLocation(hallway, stormtrooper);
            assertEquals(occupied ? generation + 1 : generation, mq.getForceGenerationFromLocation(scn.gameState(), hallway, VirtualTableScenario.DS), scn.epsilon);
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(occupied, scn.DSCardActionAvailable(stormtrooper, "Move")); //test3
            scn.SkipToLSTurn(Phase.MOVE);
            assertEquals(!occupied, scn.LSCardActionAvailable(trooper, "Move")); //test1 //test2
        }
    }
}
