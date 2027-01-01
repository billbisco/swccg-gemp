package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_102_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("saber", "1_155");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("dinner", "3_102");
                    put("cave", "3_150");
                    put("wampa", "3_93");
                    put("plains", "3_148");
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
    public void FrozenDinnerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dinner").getBlueprint();

        assertEquals("Frozen Dinner", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String CANCEL = "Cancel";

    private VirtualTableScenario dinnerInHand(String... rebelsAtCave) {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("dinner"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cave"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        for (var rebel : rebelsAtCave) {
            scn.MoveCardsToLocation(scn.GetDSCard("cave"), scn.GetLSCard(rebel));
        }
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void FrozenDinnerDeploysOnOpponentsCharacterAloneAtWampaCaveMakingItPowerZero() {
        var scn = dinnerInHand("luke");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));
        assertEquals(3, scn.GetPower(luke));
        scn.DSDeployCard(scn.GetDSCard("dinner"));
        assertTrue(scn.DSHasCardChoiceAvailable(luke));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("rebel")));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, scn.GetDSCard("dinner")));
        assertEquals(0, scn.GetPower(luke));
    }

    @Test
    public void FrozenDinnerMayNotDeployOnCharacterWhoIsNotAlone() {
        var scn = dinnerInHand("luke", "rebel");
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("dinner")));
    }

    private VirtualTableScenario dinnerOnRebelAtCave(String... others) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cave"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("cave"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetLSCard("rebel"), scn.GetDSCard("dinner"));
        for (var other : others) {
            scn.MoveCardsToLocation(scn.GetDSCard("cave"), scn.GetLSCard(other));
        }
        return scn;
    }

    @Test
    public void FrozenDinnerKeepsCharacterFromMoving() {
        var scn = dinnerOnRebelAtCave("leia");
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("cave"), scn.GetDSCard("plains")));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("leia")));
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("rebel")));
    }

    @Test
    public void FrozenDinnerMayBeCanceledByOpponentWithTotalAbilityMoreThanFourPresent() {
        //1 for the Rebel Trooper and 4 for Luke
        var scn = dinnerOnRebelAtCave("luke");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetDSCard("dinner"), CANCEL);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("dinner"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("rebel")));

        //1 for the Rebel Trooper and 3 for Leia
        var notEnough = dinnerOnRebelAtCave("leia");
        notEnough.SkipToLSTurn(Phase.CONTROL);
        assertFalse(notEnough.LSCardActionAvailable(notEnough.GetDSCard("dinner"), CANCEL));
    }

    @Test
    public void FrozenDinnerMayBeCanceledByOpponentWithLightsaberPresent() {
        var scn = dinnerOnRebelAtCave("leia");
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(scn.GetDSCard("dinner"), CANCEL));
    }

    @Test
    public void FrozenDinnerAddsTwoToFerocityOfCreatureThatEatsTheCharacter() {
        var scn = dinnerOnRebelAtCave();
        var wampa = scn.GetDSCard("wampa");
        scn.MoveCardsToLocation(scn.GetDSCard("cave"), wampa);
        scn.SkipToPhase(Phase.BATTLE);
        float ferocity = scn.game().getModifiersQuerying().getFerocity(scn.gameState(), wampa, null);
        scn.DSChooseAction("Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("rebel"));
        assertEquals(ferocity + 2, scn.game().getModifiersQuerying().getFerocity(scn.gameState(), wampa, null), scn.epsilon);
    }
}
