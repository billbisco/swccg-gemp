package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Han's Heavy Blaster Pistol */
public class Card_1_154o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_154o"); // Han's Heavy Blaster Pistol
                    put("han", "1_11"); // Han Solo
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("walker", "3_156"); // Blizzard Scout 1
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HansHeavyBlasterPistolPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Han's Heavy Blaster Pistol", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    /** The given character fires at the target in a battle and draws the given destiny. */
    private void Fire(VirtualTableScenario scn, PhysicalCardImpl shooter, PhysicalCardImpl target, int destiny) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), shooter, target);
        scn.AttachCardsTo(shooter, scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void HansHeavyBlasterPistolPrintedHitsCharacterWhenDestinyPlusOneIsMoreThanAbilityWhateverItsArmor() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetLSCard("trooper"), scn.GetDSCard("boba"), 3);
        assertTrue(scn.GetDSCard("boba").isHit());
        assertEquals(6, scn.GetForfeit(scn.GetDSCard("boba")));
    }

    @Test
    public void HansHeavyBlasterPistolPrintedMissesCharacterWhenDestinyPlusOneEqualsAbility() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetLSCard("trooper"), scn.GetDSCard("boba"), 2);
        assertFalse(scn.GetDSCard("boba").isHit());
    }

    @Test
    public void HansHeavyBlasterPistolPrintedResetsForfeitToZeroWhenHitByHan() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetLSCard("han"), scn.GetDSCard("boba"), 3);
        assertTrue(scn.GetDSCard("boba").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("boba")));
    }

    @Test
    public void HansHeavyBlasterPistolPrintedHitsVehicleWhenDestinyPlusOneIsMoreThanArmor() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetLSCard("trooper"), scn.GetDSCard("walker"), 4);
        assertTrue(scn.GetDSCard("walker").isHit());
    }

    @Test
    public void HansHeavyBlasterPistolPrintedMissesVehicleWhenDestinyPlusOneEqualsArmor() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetLSCard("trooper"), scn.GetDSCard("walker"), 3);
        assertFalse(scn.GetDSCard("walker").isHit());
    }
}
