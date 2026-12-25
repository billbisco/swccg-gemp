package com.gempukku.swccgo.cards.set2.dark;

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

public class Card_2_098_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("evax", "2_98");
                    put("site", "1_287");
                    put("deathStar", "2_143");
                    put("star", "1_302");
                    put("tatooine", "1_289");
                    put("tie", "1_304");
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
    public void OfficerEvaxStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("evax").getBlueprint();

        assertEquals("Officer Evax", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void OfficerEvaxAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("star"));
        scn.BoardAsPilot(scn.GetDSCard("star"), scn.GetDSCard("evax"));
        assertEquals(8 + 2, scn.GetPower(scn.GetDSCard("star")));
    }

    /** Light Side initiates a battle at the Death Star; may a Star Destroyer at Tatooine react there? */
    private boolean MayReact(boolean evaxOnDeathStar) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathStar"));
        scn.MoveLocationToTable(scn.GetDSCard("site"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.GetDSCard("deathStar").setParsec(7);
        scn.MoveCardsToLocation(evaxOnDeathStar ? scn.GetDSCard("site") : scn.GetDSStartingLocation(), scn.GetDSCard("evax"));
        scn.MoveCardsToLocation(scn.GetDSCard("deathStar"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("star"));
        scn.EnsureDSForcePile(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSCard("deathStar"), "Initiate battle");
        scn.PassForceUseResponses();
        if (scn.LSAnyDecisionsAvailable())
            scn.LSPass();
        scn.DSExpectDecision("attle");
        return scn.DSActionAvailable("react");
    }

    @Test
    public void OfficerEvaxLetsImperialStarshipsReactToDeathStarSystemWhenAtDeathStarSite() {
        assertTrue(MayReact(true));
        assertFalse(MayReact(false));
    }
}
