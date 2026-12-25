package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rogue", "3_68");
                    put("pilot", "2_23");
                    put("biggs", "1_3");
                    put("trench", "3_63");
                    put("ridge", "3_62");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("tk", "1_194");
                    put("eisley", "1_295");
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
    public void Rogue3StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rogue").getBlueprint();

        assertEquals("Rogue 3", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
            add(Keyword.SNOWSPEEDER);
            add(Keyword.ROGUE_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.T_47);
        }});
    }

    @Test
    public void Rogue3IsImmuneToAttritionLessThanThreeOnlyIfWedgePiloting() {
        for (String who : new String[]{"pilot", "biggs"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rogue"));
            scn.BoardAsPilot(scn.GetLSCard("rogue"), scn.GetLSCard(who));
            assertEquals(who.equals("pilot") ? 3 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("rogue")), scn.epsilon);
        }
    }

    /** Rogue 3 is next to the site where Dark Side initiates a battle; may it react there? */
    private boolean MayReact(boolean hoth) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        var battle = hoth ? scn.GetLSCard("trench") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(hoth ? scn.GetLSCard("ridge") : scn.GetDSCard("eisley"), scn.GetLSCard("rogue"));
        scn.BoardAsPilot(scn.GetLSCard("rogue"), scn.GetLSCard("pilot"));
        scn.MoveCardsToLocation(battle, scn.GetDSCard("tk"), scn.GetLSCard("rebel"));
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(battle, "Initiate battle");
        scn.PassForceUseResponses();
        if (scn.DSAnyDecisionsAvailable())
            scn.DSPass();
        scn.LSExpectDecision("attle");
        if (!scn.LSCardActionAvailable(scn.GetLSCard("rogue"), "react"))
            return false;
        scn.LSUseCardAction(scn.GetLSCard("rogue"), "react");
        if (scn.LSHasCardChoiceAvailable(battle))
            scn.LSChooseCard(battle);
        scn.PassAllResponses();
        assertAtLocation(battle, scn.GetLSCard("rogue"));
        return true;
    }

    @Test
    public void Rogue3MayMoveAsReactOnlyToHothSites() {
        assertTrue(MayReact(true));
        assertFalse(MayReact(false));
    }
}
