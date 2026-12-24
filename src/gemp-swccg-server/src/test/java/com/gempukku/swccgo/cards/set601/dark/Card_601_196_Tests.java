package com.gempukku.swccgo.cards.set601.dark;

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

public class Card_601_196_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sense", "1_109"); // Sense
                    put("other", "15_9"); // Old Ben Kenobi
                    put("effect", "2_34"); // Logistical Delay
                    put("political", "12_43"); // I Will Not Defer
                    put("utinni", "1_69"); // Yerka Mig
                    put("immune", "4_21"); // Do, Or Do Not, immune to Alter
                }},
                new HashMap<>() {{
                    put("weapon", "1_312"); // Blaster Rifle
                    put("alter", "601_196"); // Alter (V)
                    put("strong", "15_165"); // Lord Vader, Lord Of The Sith, ability 6
                    put("weak", "15_157"); // Boba Fett, ability 3
                    put("played", "5_160"); // Weapon Levitation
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
        var card = scn.GetDSCard("alter").getBlueprint();
        assertEquals("Alter", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertTrue(card.isImmuneToOpponentsObjective());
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
    public void AlterCancelsSenseAsUsedInterrupt() {
        var scn = GetScenario();
        var alter = scn.GetDSCard("alter");
        var sense = scn.GetLSCard("sense");
        var played = scn.GetDSCard("played");
        scn.StartGame();
        scn.MoveCardsToHand(alter, played);
        scn.MoveCardsToHand(sense);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("strong"), scn.GetLSCard("other"));
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("weapon"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(0);
        scn.DSPlayCard(played, "Take");
        scn.LSPlayCard(sense);
        if (scn.LSAnyDecisionsAvailable())
            scn.LSChooseCard(scn.GetLSCard("other"));
        scn.DSPlayCard(alter);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sense);
        scn.DSChooseCard(scn.GetDSCard("weapon"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("weapon"));
        assertInZone(Zone.USED_PILE, alter, played);
    }

    /** Plays Alter in your control phase on the named Effect, targeting the ability of the given character. */
    private void AlterEffectOnTable(VirtualTableScenario scn, PhysicalCardImpl effect, String character, int destiny) {
        var alter = scn.GetDSCard("alter");
        scn.MoveCardsToHand(alter);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(alter);
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(effect))
            scn.DSChooseCard(effect);
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard(character)))
            scn.DSChooseCard(scn.GetDSCard(character));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, alter);
    }

    private VirtualTableScenario StartWithEffects() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        return scn;
    }

    @Test
    public void AlterCancelsEffectWithDestinyLessThanAbility() {
        var scn = StartWithEffects();
        AlterEffectOnTable(scn, scn.GetLSCard("effect"), "strong", 5);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("effect"));
    }

    @Test
    public void AlterDoesNotCancelEffectWithDestinyEqualToAbility() {
        var scn = StartWithEffects();
        AlterEffectOnTable(scn, scn.GetLSCard("effect"), "strong", 6);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("effect"));
    }

    @Test
    public void AlterUsesAbilityOfTargetedCharacterNotHighestAbility() {
        var scn = StartWithEffects();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("strong"));
        AlterEffectOnTable(scn, scn.GetLSCard("effect"), "weak", 5);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("effect"));
    }

    @Test
    public void AlterCancelsPoliticalEffect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("political"));
        AlterEffectOnTable(scn, scn.GetLSCard("political"), "strong", 1);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("political"));
    }

    @Test
    public void AlterCancelsUtinniEffect() {
        var scn = GetScenario();
        scn.StartGame();
        var utinni = scn.GetLSCard("utinni");
        var target = scn.GetDSCard("weak");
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
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("immune"));
        scn.MoveCardsToHand(scn.GetDSCard("alter"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("strong"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    @Test
    public void AlterNeedsOneOfYourCharactersOnTable() {
        var scn = StartWithEffects();
        scn.MoveCardsToHand(scn.GetDSCard("alter"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("other"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    @Test
    public void AlterCancelsEffectJustBeingDeployed() {
        var scn = GetScenario();
        var alter = scn.GetDSCard("alter");
        var effect = scn.GetLSCard("effect");
        scn.StartGame();
        scn.MoveCardsToHand(alter);
        scn.MoveCardsToHand(effect);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("strong"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(effect);
        scn.PassForceUseResponses();
        scn.PrepareDSDestiny(5);
        scn.DSPlayCard(alter);
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("strong")))
            scn.DSChooseCard(scn.GetDSCard("strong"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, effect, alter);
    }

    @Test
    public void AlterMakesYouLoseNoForceToDoOrDoNot() {
        var scn = StartWithEffects();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("immune"));
        int lost = scn.GetDSLostPileCount();
        AlterEffectOnTable(scn, scn.GetLSCard("effect"), "strong", 5);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("effect"));
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(lost + 1, scn.GetDSLostPileCount()); // only Alter itself
    }
}
