package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Blue Squadron 5 */
public class Card_9_063_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_63"); // Blue Squadron 5
                    put("numb", "9_29"); // Ten Numb
                    put("luke", "1_19"); // Luke Skywalker
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("ion", "2_81"); // SW-4 Ion Cannon
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("interceptor", "9_175"); // TIE Interceptor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlueSquadron5StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Blue Squadron 5", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(1, card.getPilotCapacity());
        assertEquals(0, card.getPassengerCapacity());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLUE_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.B_WING);
        }});
    }

    @Test
    public void BlueSquadron5FiresTwoWeaponsInBattleWithTwoAddedToEachDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"), scn.GetDSCard("tie"), scn.GetDSCard("interceptor"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("torpedoes"), scn.GetLSCard("ion"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSInitiateBattle(scn.GetLSCard("tatooine"));
        scn.PassAllResponses();
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(scn.GetLSCard("torpedoes"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("tie").isHit());
        scn.DSPass();
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("ion"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("interceptor"));
        scn.PassAllResponses();
        assertTrue(scn.IsIonized(scn.GetDSCard("interceptor")));
    }

    @Test
    public void BlueSquadron5ImmuneToAttritionLessThanFourOnlyWithTenNumbPiloting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("numb"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("numb"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }
}
