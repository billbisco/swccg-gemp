package com.gempukku.swccgo.cards.set203.dark;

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

/** Deflector Shield Generators (V) */
public class Card_203_029_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ywing", "1_147"); // Y-wing
                    put("ywing2", "1_147"); // Y-wing
                    put("cannon", "2_81"); // SW-4 Ion Cannon
                    put("cannon2", "2_81"); // SW-4 Ion Cannon
                    put("combined", "1_75"); // Combined Attack
                }},
                new HashMap<>() {{
                    put("card", "203_29"); // Deflector Shield Generators
                    put("devastator", "1_301"); // Devastator
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeflectorShieldGeneratorsVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Deflector Shield Generators", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DeflectorShieldGeneratorsVAddsToPowerArmorAndImmunityOfCapitalStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("devastator"), scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        int power = scn.GetPower(scn.GetDSCard("devastator"));
        float armor = scn.game().getModifiersQuerying().getArmor(scn.gameState(), scn.GetDSCard("devastator"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("tie")));
        scn.DSChooseCard(scn.GetDSCard("devastator"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("devastator"), scn.GetDSCard("card")));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("devastator")));
        assertEquals(armor + 2, scn.game().getModifiersQuerying().getArmor(scn.gameState(), scn.GetDSCard("devastator")), VirtualTableScenario.epsilon);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("devastator")), VirtualTableScenario.epsilon);
    }

    @Test
    public void DeflectorShieldGeneratorsVKeepsStarfightersHereFromAttaching() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("devastator"), scn.GetLSCard("ywing"));
        assertFalse(scn.game().getModifiersQuerying().isAttachingCardProhibited(scn.gameState(), scn.GetLSCard("ywing")));
        scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().isAttachingCardProhibited(scn.gameState(), scn.GetLSCard("ywing")));
    }

    @Test
    public void DeflectorShieldGeneratorsVMayCancelCombinedAttackTargetingThisStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("devastator"), scn.GetLSCard("ywing"), scn.GetLSCard("ywing2"));
        scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("ywing"), scn.GetLSCard("cannon"));
        scn.AttachCardsTo(scn.GetLSCard("ywing2"), scn.GetLSCard("cannon2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("combined"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureLSForcePile(3);
        scn.LSPlayCard(scn.GetLSCard("combined"));
        scn.LSChooseCard(scn.GetDSCard("devastator"));
        scn.LSChooseCards(scn.GetLSCard("cannon"), scn.GetLSCard("cannon2"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Cancel")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("combined"));
    }
}
