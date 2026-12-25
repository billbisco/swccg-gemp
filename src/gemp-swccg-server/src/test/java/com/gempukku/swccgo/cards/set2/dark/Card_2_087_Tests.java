package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Defel */
public class Card_2_087_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tatooine", "1_127"); // Tatooine
                    put("nightfall", "1_56"); // Nightfall
                    put("revolution", "1_62"); // Revolution
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "2_87"); // Defel
                    put("stormtrooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DefelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Defel", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.DEFEL, card.getSpecies());
        assertFalse(card.hasKeyword(Keyword.FEMALE));
    }

    private VirtualTableScenario GetBattle(boolean nighttime) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        if (nighttime)
            scn.AttachCardsTo(scn.GetLSCard("tatooine"), scn.GetLSCard("nightfall"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("stormtrooper"), scn.GetLSCard("trooper"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void DefelMayUseOneForceToHideFromBattleOnlyUnderNighttimeConditions() {
        var scn = GetBattle(true);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Hide");
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("card")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("stormtrooper")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn = GetBattle(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void DefelMakesOpponentLoseOneForceDuringYourControlPhaseAtSiteAffectedByRevolution() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("revolution"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        assertEquals(0, scn.GetLSLostPileCount());
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(Phase.DEPLOY, scn.GetCurrentPhase());
    }

    @Test
    public void DefelCausesNoForceLossWithoutRevolution() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, scn.GetLSLostPileCount());
    }
}
