package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_048_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ship", "1_146"); // X-wing, target of the Utinni Effect
                    put("weapon", "9_90"); // Luke's Lightsaber
                    put("alter", "200_48"); // Alter (V)
                    put("strong", "15_9"); // Old Ben Kenobi, ability 6
                    put("weak", "15_16"); // Wedge, ability 3
                    put("played", "6_79"); // Weapon Levitation
                }},
                new HashMap<>() {{
                    put("sense", "1_267"); // Sense
                    put("other", "15_165"); // Lord Vader, Lord Of The Sith
                    put("effect", "1_232"); // Wrong Turn
                    put("political", "12_137"); // Motion Supported
                    put("utinni", "5_117"); // Forced Landing
                    put("immune", "4_134"); // There Is No Try, immune to Alter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AlterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("alter").getBlueprint();
        assertEquals("Alter", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertTrue(card.isImmuneToOpponentsObjective());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AlterCancelsSenseAsUsedInterrupt() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        var sense = scn.GetDSCard("sense");
        var played = scn.GetLSCard("played");
        scn.StartGame();
        scn.MoveCardsToHand(alter, played);
        scn.MoveCardsToHand(sense);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("strong"), scn.GetDSCard("other"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("weapon"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.LSPlayCard(played, "Take");
        scn.DSPlayCard(sense);
        if (scn.DSAnyDecisionsAvailable())
            scn.DSChooseCard(scn.GetDSCard("other"));
        scn.LSPlayCard(alter);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sense);
        scn.LSChooseCard(scn.GetLSCard("weapon"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("weapon"));
        assertInZone(Zone.USED_PILE, alter, played);
    }

    /** Plays Alter in your control phase on the named Effect, targeting the ability of the given character. */
    private void AlterEffectOnTable(VirtualTableScenario scn, PhysicalCardImpl effect, String character, int destiny) {
        var alter = scn.GetLSCard("alter");
        scn.MoveCardsToHand(alter);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(alter);
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(effect))
            scn.LSChooseCard(effect);
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard(character)))
            scn.LSChooseCard(scn.GetLSCard(character));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, alter);
    }

    private VirtualTableScenario StartWithEffects() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        return scn;
    }

    @Test
    public void AlterCancelsEffectWithDestinyLessThanAbility() {
        var scn = StartWithEffects();
        AlterEffectOnTable(scn, scn.GetDSCard("effect"), "strong", 5);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("effect"));
    }

    @Test
    public void AlterDoesNotCancelEffectWithDestinyEqualToAbility() {
        var scn = StartWithEffects();
        AlterEffectOnTable(scn, scn.GetDSCard("effect"), "strong", 6);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("effect"));
    }

    @Test
    public void AlterUsesAbilityOfTargetedCharacterNotHighestAbility() {
        var scn = StartWithEffects();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("strong"));
        AlterEffectOnTable(scn, scn.GetDSCard("effect"), "weak", 5);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("effect"));
    }

    @Test
    public void AlterCancelsPoliticalEffect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("political"));
        AlterEffectOnTable(scn, scn.GetDSCard("political"), "strong", 1);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("political"));
    }

    @Test
    public void AlterCancelsUtinniEffect() {
        var scn = GetScenario();
        scn.StartGame();
        var utinni = scn.GetDSCard("utinni");
        var target = scn.GetLSCard("ship");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), target);
        scn.AttachCardsTo(scn.GetDSStartingLocation(), utinni);
        utinni.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, target, Filters.any);
        AlterEffectOnTable(scn, utinni, "strong", 1);
        assertInZone(Zone.LOST_PILE, utinni);
    }

    @Test
    public void AlterDoesNotTargetEffectImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("immune"));
        scn.MoveCardsToHand(scn.GetLSCard("alter"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("strong"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }

    @Test
    public void AlterNeedsOneOfYourCharactersOnTable() {
        var scn = StartWithEffects();
        scn.MoveCardsToHand(scn.GetLSCard("alter"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("other"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }

    @Test
    public void AlterCancelsEffectJustBeingDeployed() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        var effect = scn.GetDSCard("effect");
        scn.StartGame();
        scn.MoveCardsToHand(alter);
        scn.MoveCardsToHand(effect);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("strong"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(effect);
        scn.PassForceUseResponses();
        scn.PrepareLSDestiny(5);
        scn.LSPlayCard(alter);
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("strong")))
            scn.LSChooseCard(scn.GetLSCard("strong"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, effect, alter);
    }

    @Test
    public void AlterMakesYouLoseNoForceToThereIsNoTry() {
        var scn = StartWithEffects();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("immune"));
        int lost = scn.GetLSLostPileCount();
        AlterEffectOnTable(scn, scn.GetDSCard("effect"), "strong", 5);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("effect"));
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(lost + 1, scn.GetLSLostPileCount()); // only Alter itself
    }
}
