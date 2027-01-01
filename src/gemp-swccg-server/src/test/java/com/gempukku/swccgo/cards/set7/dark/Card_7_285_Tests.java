package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Jungle */
public class Card_7_285_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("alien", "1_30"); // Shistavanen Wolfman
                }},
                new HashMap<>() {{
                    put("jungle", "7_285"); // Jungle
                    put("kiffex", "2_147"); // Kiffex
                    put("tatooine", "1_289"); // Tatooine
                    put("hoth", "3_143"); // Hoth
                    put("alien", "5_91"); // Boba Fett
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JungleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("jungle").getBlueprint();

        assertEquals("Jungle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JUNGLE);
        }});
    }

    @Test
    public void JungleMayDeployToPlanetsButNotToThoseListed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveCardsToDSHand(scn.GetDSCard("jungle"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("jungle")));
        scn.SkipToLSTurn();
        scn.MoveLocationToTable(scn.GetDSCard("kiffex"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployLocation(scn.GetDSCard("jungle"));
        scn.PassAllResponses();
        assertEquals("Kiffex", scn.GetDSCard("jungle").getPartOfSystem());
    }
    @Test
    public void JungleAddsOneToPowerOfDarkSidesAliensHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kiffex"));
        scn.MoveLocationToTable(scn.GetDSCard("jungle"));
        scn.MoveCardsToLocation(scn.GetDSCard("jungle"), scn.GetDSCard("alien"), scn.GetDSCard("trooper"), scn.GetLSCard("alien"));
        assertEquals(4 + 1, scn.GetPower(scn.GetDSCard("alien")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper")));
        assertEquals(2, scn.GetPower(scn.GetLSCard("alien")));
    }
    @Test
    public void JungleReducesLightSidesForceDrainAndAttritionHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kiffex"));
        scn.MoveLocationToTable(scn.GetDSCard("jungle"));
        scn.MoveCardsToLocation(scn.GetDSCard("jungle"), scn.GetLSCard("luke"));
        assertEquals(1 - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("jungle"), scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("jungle"), scn.GetDSCard("alien"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSCard("jungle"));
        scn.PrepareLSDestiny(5);
        scn.SkipToDamageSegment(true);
        assertEquals(5 - 2, scn.GetUnpaidDSAttrition());
    }
}
