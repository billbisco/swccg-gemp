package com.gempukku.swccgo.cards.set7.light;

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

import static org.junit.Assert.assertEquals;

public class Card_7_148_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ship", "7_148");
                    put("pilot", "7_29");
                    put("other", "1_3");
                    put("sys", "2_60");
                    put("tatooine", "1_127");
                    put("cannon", "7_162");
                }},
                new HashMap<>() {{
                    put("tie", "1_303");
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
    public void Red9StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ship").getBlueprint();

        assertEquals("Red 9", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.X_WING);
        }});
    }

    @Test
    public void Red9DeploysFreeOnlyToClakdorVII() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("sys"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("ship"), scn.GetLSCard("pilot"));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        assertEquals(0, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("ship"), scn.GetLSCard("ship"), scn.GetLSCard("sys"), false, null, false, 0, null, false), scn.epsilon);
        assertEquals(2, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("ship"), scn.GetLSCard("ship"), scn.GetLSCard("tatooine"), false, null, false, 0, null, false), scn.epsilon);
    }

    @Test
    public void Red9IsImmuneToAttritionLessThanFourOnlyWithMatchingPilot() {
        for (String pilot : new String[]{"pilot", "other"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ship"));
            scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard(pilot));
            assertEquals(pilot.equals("pilot") ? 4 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("ship")), scn.epsilon);
        }
    }

    /** Fires the X-wing Laser Cannon with 0 Force at a TIE Advanced (defense value 2 or its maneuver). */
    @Test
    public void Red9AddsOneToTotalWeaponDestinyWhenFiringXwingLaserCannon() {
        for (int destiny : new int[]{1, 2}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ship"), scn.GetDSCard("tie"));
            scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("pilot"));
            scn.AttachCardsTo(scn.GetLSCard("ship"), scn.GetLSCard("cannon"));
            int defense = scn.GetDefense(scn.GetDSCard("tie"));
            assertEquals(2, defense);
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
            scn.PrepareLSDestiny(destiny);
            scn.LSUseCardAction(scn.GetLSCard("cannon"));
            if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("tie")))
                scn.LSChooseCard(scn.GetDSCard("tie"));
            scn.LSDecided(0);
            scn.PassAllResponses();
            assertEquals(destiny == 2, scn.GetDSCard("tie").isHit());
        }
    }
}
