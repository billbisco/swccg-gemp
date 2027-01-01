package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Han, Chewie, And The Falcon */
public class Card_205_007_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "205_7");
                    put("yavin", "1_135");
                    put("han", "1_11");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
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
    public void HanChewieAndTheFalconVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Han, Chewie, And The Falcon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(6, card.getManeuver(), scn.epsilon);
        assertEquals(7, card.getHyperspeed(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.REFLECTIONS_III);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.FALCON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.HEAVILY_MODIFIED_LIGHT_FREIGHTER);
        }});
    }

    @Test
    public void HanChewieAndTheFalconVPermanentPilotsHanAndChewieProvideAbilityOfFive() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
        assertEquals(5, scn.GetLSAbilityAtLocation(scn.GetLSCard("yavin")));
        scn.MoveCardsToLSHand(scn.GetLSCard("han"), scn.GetLSCard("chewie"));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("han")));
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("chewie")));
    }

    @Test
    public void HanChewieAndTheFalconVAddsOneDestinyToTotalPowerInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("vader"));
        assertEquals(0, GetDestiniesToPower(scn));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("yavin"));
        assertEquals(1, GetDestiniesToPower(scn));
    }

    private int GetDestiniesToPower(VirtualTableScenario scn) {
        return scn.game().getGameState().isDuringBattle() ? scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.game().getGameState(), scn.LS, false, false) : 0;
    }

    @Test
    public void HanChewieAndTheFalconVIsImmuneToComeWithMeLifeDebtAndAttritionLessThanSix() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
        assertTrue(Filters.immuneToCardTitle(Title.Come_With_Me).accepts(scn.game(), scn.GetLSCard("card")));
        assertTrue(Filters.immuneToCardTitle(Title.Life_Debt).accepts(scn.game(), scn.GetLSCard("card")));
        assertFalse(Filters.immuneToCardTitle(Title.Alter).accepts(scn.game(), scn.GetLSCard("card")));
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetLSCard("card")), scn.epsilon);
    }
}
