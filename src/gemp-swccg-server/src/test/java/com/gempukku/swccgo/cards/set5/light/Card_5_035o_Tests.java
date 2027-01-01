package com.gempukku.swccgo.cards.set5.light;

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

/** Blaster Proficiency */
public class Card_5_035o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_35o"); // Blaster Proficiency
                    put("leia", "1_17"); // Leia Organa
                    put("blaster", "1_152"); // Blaster
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("attack", "5_146"); // Levitation Attack
                    put("dsblaster", "1_317"); // Imperial Blaster
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlasterProficiencyPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Blaster Proficiency", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Leia fires a blaster at Vader (defense value 6), drawing the given destiny; Light Side holds Blaster Proficiency. */
    private VirtualTableScenario GetFired(int destiny, boolean addThree) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("blaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(4);
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassForceUseResponses();
        if (addThree) {
            PassUntilOffered(scn, "Add 3");
            scn.LSPlayCard(scn.GetLSCard("card"), "Add 3");
        }
        return scn;
    }

    /** Passes responses until Blaster Proficiency's action is offered, or no responses are left. */
    private boolean PassUntilOffered(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.LSDecisionAvailable("esponses") && scn.LSCardPlayAvailable(scn.GetLSCard("card"), text)) return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
    @Test
    public void BlasterProficiencyPrintedAddsThreeToTotalWeaponDestinyWhenYouTargetWithBlaster() {
        var scn = GetFired(4, true);
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("vader").isHit());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }
    @Test
    public void BlasterProficiencyPrintedAddsExactlyThree() {
        var scn = GetFired(3, true);
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("vader").isHit());
    }
    @Test
    public void BlasterProficiencyPrintedMakesJustHitCharacterImmediatelyLostForOneForce() {
        var scn = GetFired(7, false);
        int lost = scn.GetLSLostPileCount();
        assertTrue(PassUntilOffered(scn, "lost"));
        scn.LSPlayCard(scn.GetLSCard("card"), "lost");
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("vader"));
        assertEquals(lost + 1 + 1, scn.GetLSLostPileCount());
    }
    @Test
    public void BlasterProficiencyPrintedMayNotMakeCharacterLostThatWasNotHit() {
        var scn = GetFired(5, false);
        assertFalse(PassUntilOffered(scn, "lost"));
    }
    @Test
    public void BlasterProficiencyPrintedCancelsLevitationAttack() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("attack"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("dsblaster"));
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 5 && !scn.DSDecisionAvailable("esponses"); i++) scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("attack"));
        assertTrue(PassUntilOffered(scn, "Cancel"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("attack"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
}
