package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

public class Card_601_195_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("memorial", "1_45");
                    put("political", "12_45");
                    put("noTry", "4_21");
                    put("sense", "1_109");
                    put("foe", "1_19");
                }},
                new HashMap<>()
                {{
                    put("plain", "1_234");
                    put("alter", "601_195");
                    put("alter2", "601_195");
                    put("thinker", "1_191");
                    put("grunt", "1_194");
                }},
                10,
                10,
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
    public void AlterStatsAndKeywordsAreCorrect() {
        /**
         * Title: Alter
         * Side: Dark
         * Type: Interrupt
         * Subtype: Used Or Lost
         * Uniqueness: Unrestricted
         * Destiny: 4
         * Icons: Episode I Coruscant
         * Lore: Those who can use the Force are able to manipulate the objects around them to their advantage.
         * Game Text: USED: Cancel Sense. LOST: Target an Effect, Political Effect, or Utinni Effect, and one of your
         *              characters on table. Draw destiny. If destiny < character’s ability, target Effect is
         *              canceled (you lose no Force to Do, Or Do Not). (Immune to opponent’s Objective.)
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("alter").getBlueprint();

        assertEquals("Alter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.INTERRUPT, card.getCardCategory());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AlterLostCancelsEffectWhenDestinyIsLessThanAbility() {
        var scn = GetScenario();

        var alter = scn.GetDSCard("alter");
        var thinker = scn.GetDSCard("thinker");
        var memorial = scn.GetLSCard("memorial");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), thinker);
        scn.MoveCardsToLSSideOfTable(memorial);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(memorial);
        scn.DSChooseCard(thinker);
        scn.PrepareDSDestiny(3);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, memorial, alter);
    }

    @Test
    public void AlterLostDoesNotCancelEffectWhenDestinyEqualsAbility() {
        var scn = GetScenario();

        var alter = scn.GetDSCard("alter");
        var thinker = scn.GetDSCard("thinker");
        var memorial = scn.GetLSCard("memorial");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), thinker);
        scn.MoveCardsToLSSideOfTable(memorial);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(memorial);
        scn.DSChooseCard(thinker);
        scn.PrepareDSDestiny(4);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, memorial);
        assertInZone(Zone.LOST_PILE, alter);
    }

    @Test
    public void AlterLostTargetsPoliticalEffectsAndOnlyYourCharacters() {
        var scn = GetScenario();

        var alter = scn.GetDSCard("alter");
        var thinker = scn.GetDSCard("thinker");
        var grunt = scn.GetDSCard("grunt");
        var political = scn.GetLSCard("political");
        var noTry = scn.GetLSCard("noTry");
        var foe = scn.GetLSCard("foe");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), thinker, grunt, foe);
        scn.MoveCardsToLSSideOfTable(political, noTry);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter);
        assertTrue(scn.DSHasCardChoiceAvailable(political));
        //an Effect which is immune to Alter
        assertFalse(scn.DSHasCardChoiceAvailable(noTry));
        scn.DSChooseCard(political);
        assertTrue(scn.DSHasCardChoicesAvailable(thinker, grunt));
        assertFalse(scn.DSHasCardChoiceAvailable(foe));
    }

    @Test
    public void AlterLostNeedsYourCharacter() {
        var scn = GetScenario();

        var alter = scn.GetDSCard("alter");
        var memorial = scn.GetLSCard("memorial");
        var foe = scn.GetLSCard("foe");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), foe);
        scn.MoveCardsToLSSideOfTable(memorial);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }

    @Test
    public void AlterLostCancelsEffectBeingDeployed() {
        var scn = GetScenario();

        var alter = scn.GetDSCard("alter");
        var thinker = scn.GetDSCard("thinker");
        var memorial = scn.GetLSCard("memorial");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), thinker);
        scn.MoveCardsToLSHand(memorial);
        scn.MoveCardsToDSHand(alter);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(memorial);
        scn.PassForceUseResponses();
        scn.DSPlayCard(alter);
        scn.DSChooseCard(thinker);
        scn.PrepareDSDestiny(3);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, memorial, alter);
    }

    @Test
    public void AlterUsedCancelsSense() {
        var scn = GetScenario();

        var alter = scn.GetDSCard("alter");
        var alter2 = scn.GetDSCard("alter2");
        var thinker = scn.GetDSCard("thinker");
        var memorial = scn.GetLSCard("memorial");
        var sense = scn.GetLSCard("sense");
        var foe = scn.GetLSCard("foe");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), thinker, foe);
        scn.MoveCardsToLSSideOfTable(memorial);
        scn.MoveCardsToLSHand(sense);
        scn.MoveCardsToDSHand(alter, alter2);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(memorial);
        scn.DSChooseCard(thinker);
        scn.LSPlayCard(sense);
        scn.LSChooseCard(foe);
        scn.DSPlayCard(alter2);
        scn.PrepareDSDestiny(3);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sense, memorial, alter);
        assertInZone(Zone.USED_PILE, alter2);
    }

    @Test
    public void AlterLosesNoForceToItsNamedEffectWhenSuccessful() {
        var scn = GetScenario();

        var alter = scn.GetDSCard("alter");
        var thinker = scn.GetDSCard("thinker");
        var memorial = scn.GetLSCard("memorial");
        var noTry = scn.GetLSCard("noTry");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), thinker);
        scn.MoveCardsToLSSideOfTable(memorial, noTry);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(memorial);
        scn.DSChooseCard(thinker);
        scn.PrepareDSDestiny(3);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, memorial, alter);
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void AlterIsImmuneToOpponentsObjective() {
        var scn = GetScenario();

        var alter = scn.GetDSCard("alter");
        var plain = scn.GetDSCard("plain");

        assertTrue(alter.getBlueprint().isImmuneToOpponentsObjective());
        assertFalse(plain.getBlueprint().isImmuneToOpponentsObjective());
    }
}
