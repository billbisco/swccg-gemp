package com.gempukku.swccgo.cards.set7.light;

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
public class Card_7_122_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jungle", "7_122"); // Jungle
                    put("kiffex", "6_83"); // Kiffex
                    put("tatooine", "1_127"); // Tatooine
                    put("hoth", "3_55"); // Hoth
                    put("alien", "1_30"); // Shistavanen Wolfman
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("alien", "1_171"); // Djas Puhr
                    put("vader", "1_168"); // Darth Vader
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
        var card = scn.GetLSCard("jungle").getBlueprint();

        assertEquals("Jungle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveCardsToLSHand(scn.GetLSCard("jungle"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("jungle")));
        scn.SkipToDSTurn();
        scn.MoveLocationToTable(scn.GetLSCard("kiffex"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(scn.GetLSCard("jungle"));
        scn.PassAllResponses();
        assertEquals("Kiffex", scn.GetLSCard("jungle").getPartOfSystem());
    }
    @Test
    public void JungleAddsOneToPowerOfLightSidesAliensHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kiffex"));
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetLSCard("alien"), scn.GetLSCard("leia"), scn.GetDSCard("alien"));
        assertEquals(2 + 1, scn.GetPower(scn.GetLSCard("alien")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("leia")));
    }
    @Test
    public void JungleReducesDarkSidesForceDrainAndAttritionHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kiffex"));
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetDSCard("vader"));
        assertEquals(1 - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("jungle"), scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetLSCard("leia"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("jungle"));
        scn.PrepareDSDestiny(5);
        scn.SkipToDamageSegment(true);
        assertEquals(5 + 1 - 2, scn.GetUnpaidLSAttrition());
    }
}
