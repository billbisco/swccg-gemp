package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_10_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sense", "1_109");
                    put("alter", "1_71");
                    put("atrocity", "7_65");
                    put("whirl", "6_57");
                    put("desert", "6_85");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("sense2", "1_109");
                    put("obiwan", "1_21");
                    put("encampment", "4_22");
                }},
                new HashMap<>() {{
                    put("combo", "10_34");
                    put("vader", "1_168");
                    put("barrier", "1_249");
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
    public void ControlAndSetForStunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals("Control & Set For Stun", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String STUN = "Return character";

    @Test
    public void ControlAndSetForStunHasBothTitles() {
        var scn = GetScenario();
        assertTrue(Filters.title(Title.Control).accepts(scn.game(), scn.GetDSCard("combo")));
        assertTrue(Filters.title(Title.Set_For_Stun).accepts(scn.game(), scn.GetDSCard("combo")));
    }

    /** Dark Side has played Imperial Barrier on Luke and Light Side answers with Sense. */
    @Test
    public void ControlAndSetForStunCancelsSenseAndIsImmuneToSense() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var sense = scn.GetLSCard("sense");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToDSHand(combo, scn.GetDSCard("barrier"));
        scn.MoveCardsToLSHand(luke, sense, scn.GetLSCard("sense2"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassForceUseResponses();
        scn.DSPlayCard(scn.GetDSCard("barrier"));
        scn.PassForceUseResponses();
        scn.LSPlayCard(sense);
        scn.LSChooseCard(scn.GetLSCard("obiwan"));
        scn.DSPlayCard(combo);
        scn.LSExpectDecision("Playing");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense2")));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, sense, combo);
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("barrier")));
    }

    private VirtualTableScenario lukeWithBlaster(int force, int destiny) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToDSHand(scn.GetDSCard("combo"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, scn.GetDSCard("vader"));
        scn.AttachCardsTo(luke, scn.GetLSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.PassControlActions();
        scn.PrepareDSDestiny(destiny);
        return scn;
    }

    @Test
    public void ControlAndSetForStunReturnsCharacterAndItsCardsToHandIfDestinyMoreThanAbility() {
        var scn = lukeWithBlaster(3, 5);
        var luke = scn.GetLSCard("luke");
        scn.DSPlayCard(scn.GetDSCard("combo"), STUN);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertInHand(luke, scn.GetLSCard("blaster"));
        assertEquals(0, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("combo"));
    }

    @Test
    public void ControlAndSetForStunFailsIfDestinyEqualsAbility() {
        var scn = lukeWithBlaster(3, 4);
        var luke = scn.GetLSCard("luke");
        scn.DSPlayCard(scn.GetDSCard("combo"), STUN);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), luke);
        assertTrue(scn.IsAttachedTo(luke, scn.GetLSCard("blaster")));
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void ControlAndSetForStunNeedsThreeForceToTargetCharacter() {
        var scn = lukeWithBlaster(2, 5);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("combo"), STUN));
    }

    @Test
    public void ControlAndSetForStunCancelsForceDrain() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        scn.MoveCardsToDSHand(combo);
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCardAndPassResponses(combo, "Cancel Force drain");
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, combo);
    }

    @Test
    public void ControlAndSetForStunCancelsImmediateOrMobileEffectOnTable() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var atrocity = scn.GetLSCard("atrocity");
        var whirl = scn.GetLSCard("whirl");
        var encampment = scn.GetLSCard("encampment");
        scn.MoveCardsToDSHand(combo);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("desert"));
        scn.AttachCardsTo(scn.GetLSCard("desert"), whirl, encampment);
        scn.AttachCardsTo(scn.GetLSStartingLocation(), atrocity);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(combo, "Cancel");
        assertTrue(scn.DSHasCardChoicesAvailable(atrocity, whirl));
        assertFalse(scn.DSHasCardChoiceAvailable(encampment));
        scn.DSChooseCard(atrocity);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, atrocity, combo);
        assertTrue(whirl.getZone().isInPlay());
    }

    @Test
    public void ControlAndSetForStunCancelsMobileEffectBeingDeployed() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var whirl = scn.GetLSCard("whirl");
        scn.MoveCardsToDSHand(combo);
        scn.MoveCardsToLSHand(whirl);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("desert"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(whirl);
        scn.LSChooseCard(scn.GetLSCard("desert"));
        scn.DSPlayCardAndPassResponses(combo);
        assertInZone(Zone.TOP_OF_LOST_PILE, whirl);
    }
}
