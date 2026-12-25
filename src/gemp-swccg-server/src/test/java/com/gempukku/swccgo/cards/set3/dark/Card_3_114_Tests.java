package com.gempukku.swccgo.cards.set3.dark;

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

/** Weapon Malfunction */
public class Card_3_114_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("tatooine", "1_127"); // Tatooine
                    put("leia", "1_17"); // Leia Organa
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "3_114"); // Weapon Malfunction
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WeaponMalfunctionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Weapon Malfunction", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Weapon Malfunction is on Docking Bay 94, targeting the X-wing's torpedoes; the X-wing faces a TIE at Tatooine. */
    private VirtualTableScenario GetDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("torpedoes"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetLSCard("bay"))) scn.DSChooseCard(scn.GetLSCard("bay"));
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetLSCard("torpedoes"))) {
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("blaster")));
            scn.DSChooseCard(scn.GetLSCard("torpedoes"));
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bay"), scn.GetDSCard("card")));
        return scn;
    }
    @Test
    public void WeaponMalfunctionPreventsTargetedWeaponFromBeingFired() {
        var scn = GetDeployed();
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("torpedoes")));
    }
    @Test
    public void WeaponMalfunctionIsCanceledWhenReachedByTargetSoWeaponMayFire() {
        var scn = GetDeployed();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.BATTLE);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("torpedoes"), "Fire"));
    }
}
