package com.gempukku.swccgo.cards.set601.light;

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

public class Card_601_239_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("plain", "1_71");
                    put("alter", "601_239");
                    put("alter2", "601_239");
                    put("thinker", "1_19");
                    put("grunt", "1_28");
                }},
                new HashMap<>()
                {{
                    put("memorial", "1_228");
                    put("political", "12_127");
                    put("noTry", "4_134");
                    put("sense", "1_267");
                    put("foe", "1_191");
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
         * Side: Light
         * Type: Interrupt
         * Subtype: Used Or Lost
         * Uniqueness: Unrestricted
         * Destiny: 4
         * Lore: A user of the Force can alter the environment to affect the minds of others. ‘The Force can have a strong influence on the weak-minded.’
         * Game Text: USED: Cancel Sense. LOST: Target an Effect, Political Effect, or Utinni Effect, and one of your
         *              characters on table. Draw destiny. If destiny < character’s ability, target Effect is
         *              canceled (you lose no Force to There Is No Try). (Immune to opponent’s Objective.)
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("alter").getBlueprint();

        assertEquals("Alter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.INTERRUPT, card.getCardCategory());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AlterLostCancelsEffectWhenDestinyIsLessThanAbility() {
        var scn = GetScenario();

        var alter = scn.GetLSCard("alter");
        var thinker = scn.GetLSCard("thinker");
        var memorial = scn.GetDSCard("memorial");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), thinker);
        scn.MoveCardsToDSSideOfTable(memorial);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(memorial);
        scn.LSChooseCard(thinker);
        scn.PrepareLSDestiny(3);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, memorial, alter);
    }

    @Test
    public void AlterLostDoesNotCancelEffectWhenDestinyEqualsAbility() {
        var scn = GetScenario();

        var alter = scn.GetLSCard("alter");
        var thinker = scn.GetLSCard("thinker");
        var memorial = scn.GetDSCard("memorial");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), thinker);
        scn.MoveCardsToDSSideOfTable(memorial);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(memorial);
        scn.LSChooseCard(thinker);
        scn.PrepareLSDestiny(4);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, memorial);
        assertInZone(Zone.LOST_PILE, alter);
    }

    @Test
    public void AlterLostTargetsPoliticalEffectsAndOnlyYourCharacters() {
        var scn = GetScenario();

        var alter = scn.GetLSCard("alter");
        var thinker = scn.GetLSCard("thinker");
        var grunt = scn.GetLSCard("grunt");
        var political = scn.GetDSCard("political");
        var noTry = scn.GetDSCard("noTry");
        var foe = scn.GetDSCard("foe");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), thinker, grunt, foe);
        scn.MoveCardsToDSSideOfTable(political, noTry);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        assertTrue(scn.LSHasCardChoiceAvailable(political));
        //an Effect which is immune to Alter
        assertFalse(scn.LSHasCardChoiceAvailable(noTry));
        scn.LSChooseCard(political);
        assertTrue(scn.LSHasCardChoicesAvailable(thinker, grunt));
        assertFalse(scn.LSHasCardChoiceAvailable(foe));
    }

    @Test
    public void AlterLostNeedsYourCharacter() {
        var scn = GetScenario();

        var alter = scn.GetLSCard("alter");
        var memorial = scn.GetDSCard("memorial");
        var foe = scn.GetDSCard("foe");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), foe);
        scn.MoveCardsToDSSideOfTable(memorial);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(alter));
    }

    @Test
    public void AlterLostCancelsEffectBeingDeployed() {
        var scn = GetScenario();

        var alter = scn.GetLSCard("alter");
        var thinker = scn.GetLSCard("thinker");
        var memorial = scn.GetDSCard("memorial");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), thinker);
        scn.MoveCardsToDSHand(memorial);
        scn.MoveCardsToLSHand(alter);
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(memorial);
        scn.PassForceUseResponses();
        scn.LSPlayCard(alter);
        scn.LSChooseCard(thinker);
        scn.PrepareLSDestiny(3);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, memorial, alter);
    }

    @Test
    public void AlterUsedCancelsSense() {
        var scn = GetScenario();

        var alter = scn.GetLSCard("alter");
        var alter2 = scn.GetLSCard("alter2");
        var thinker = scn.GetLSCard("thinker");
        var memorial = scn.GetDSCard("memorial");
        var sense = scn.GetDSCard("sense");
        var foe = scn.GetDSCard("foe");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), thinker, foe);
        scn.MoveCardsToDSSideOfTable(memorial);
        scn.MoveCardsToDSHand(sense);
        scn.MoveCardsToLSHand(alter, alter2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(memorial);
        scn.LSChooseCard(thinker);
        scn.DSPlayCard(sense);
        scn.DSChooseCard(foe);
        scn.LSPlayCard(alter2);
        scn.PrepareLSDestiny(3);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sense, memorial, alter);
        assertInZone(Zone.USED_PILE, alter2);
    }

    @Test
    public void AlterLosesNoForceToItsNamedEffectWhenSuccessful() {
        var scn = GetScenario();

        var alter = scn.GetLSCard("alter");
        var thinker = scn.GetLSCard("thinker");
        var memorial = scn.GetDSCard("memorial");
        var noTry = scn.GetDSCard("noTry");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), thinker);
        scn.MoveCardsToDSSideOfTable(memorial, noTry);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(memorial);
        scn.LSChooseCard(thinker);
        scn.PrepareLSDestiny(3);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, memorial, alter);
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void AlterIsImmuneToOpponentsObjective() {
        var scn = GetScenario();

        var alter = scn.GetLSCard("alter");
        var plain = scn.GetLSCard("plain");

        assertTrue(alter.getBlueprint().isImmuneToOpponentsObjective());
        assertFalse(plain.getBlueprint().isImmuneToOpponentsObjective());
    }
}
