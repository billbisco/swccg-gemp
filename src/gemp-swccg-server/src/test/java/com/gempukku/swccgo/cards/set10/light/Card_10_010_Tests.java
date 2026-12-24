package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_10_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "10_10");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                }},
                new HashMap<>() {{
                    put("walker", "3_157");
                    put("walker2", "3_157");
                    put("vader", "1_168");
                    put("stomach", "8_135");
                    put("throne", "9_147");
                    put("pilot", "1_179");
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
    public void LukeSkywalkerRebelScoutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();

        assertEquals("Luke Skywalker, Rebel Scout", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.LUKE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REFLECTIONS_II);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    private static final String CANCEL_IMMUNITY = "Cancel immunity";
    private static final String RELOCATE = "Relocate Vader and Luke";

    private float attritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private VirtualTableScenario lukeWithWalker() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("pilot"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("walker2"));
        scn.BoardAsPilot(scn.GetDSCard("walker2"), scn.GetDSCard("vader"));
        assertEquals(4, attritionImmunity(scn, scn.GetDSCard("walker")), scn.epsilon);
        return scn;
    }

    @Test
    public void LukeSkywalkerRebelScoutIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(5, attritionImmunity(scn, scn.GetLSCard("luke")), scn.epsilon);
    }

    @Test
    public void LukeSkywalkerRebelScoutCancelsImmunityToAttritionOfVehicleHereOutsideBattleUntilItLeavesTable() {
        var scn = lukeWithWalker();
        var walker = scn.GetDSCard("walker");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("luke"), CANCEL_IMMUNITY);
        assertTrue(scn.LSHasCardChoiceAvailable(walker));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("walker2")));
        scn.LSChooseCard(walker);
        scn.PassAllResponses();
        assertEquals(0, attritionImmunity(scn, walker), scn.epsilon);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(0, attritionImmunity(scn, walker), scn.epsilon);
    }

    @Test
    public void LukeSkywalkerRebelScoutCancelsImmunityToAttritionDuringBattleUntilEndOfThatBattle() {
        var scn = lukeWithWalker();
        var walker = scn.GetDSCard("walker");
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        scn.LSUseCardAction(scn.GetLSCard("luke"), CANCEL_IMMUNITY);
        scn.LSChooseCard(walker);
        scn.PassAllResponses();
        assertEquals(0, attritionImmunity(scn, walker), scn.epsilon);
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(false);
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(4, attritionImmunity(scn, walker), scn.epsilon);
    }

    private VirtualTableScenario lukeEscortedByVader(boolean fathersPlace) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        if (fathersPlace) {
            var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "9_151");
            scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
            scn.MoveCardsToDSSideOfTable(objective);
            objective.setObjectiveDeploymentComplete(true);
            scn.gameState().flipCard(scn.game(), objective, true);
        }
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void LukeSkywalkerRebelScoutMayRelocateVaderWithHimToThroneRoom() {
        var scn = lukeEscortedByVader(true);
        scn.LSUseCardAction(scn.GetLSCard("luke"), RELOCATE);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("throne"), scn.GetDSCard("vader"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetLSCard("luke")));
    }

    @Test
    public void LukeSkywalkerRebelScoutMayNotRelocateVaderWithoutTakeYourFathersPlace() {
        var scn = lukeEscortedByVader(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("luke"), RELOCATE));
    }

    @Test
    public void LukeSkywalkerRebelScoutMayNotBeMadeMissingByAlwaysThinkingWithYourStomach() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("stomach"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("rebel"), scn.GetLSCard("rebel2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(scn.GetDSCard("stomach"));
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("rebel"), scn.GetLSCard("rebel2")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
    }
}
