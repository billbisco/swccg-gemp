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

/** Leia's Sporting Blaster */
public class Card_1_156o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_156o"); // Leia's Sporting Blaster
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LeiasSportingBlasterPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Leia's Sporting Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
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

    /** The given character fires for free at Boba Fett, ability 3 and armor 5, and draws the given destiny. */
    private void Fire(VirtualTableScenario scn, PhysicalCardImpl shooter, int destiny) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), shooter, scn.GetDSCard("boba"));
        scn.AttachCardsTo(shooter, scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void LeiasSportingBlasterPrintedHitsCharacterWhenDestinyMinusOneIsMoreThanAbilityWhateverItsArmor() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetLSCard("trooper"), 5);
        assertTrue(scn.GetDSCard("boba").isHit());
        assertEquals(6, scn.GetForfeit(scn.GetDSCard("boba")));
    }

    @Test
    public void LeiasSportingBlasterPrintedMissesCharacterWhenDestinyMinusOneEqualsAbility() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetLSCard("trooper"), 4);
        assertFalse(scn.GetDSCard("boba").isHit());
    }

    @Test
    public void LeiasSportingBlasterPrintedResetsForfeitToZeroWhenHitByLeia() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetLSCard("leia"), 5);
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("boba")));
    }

    @Test
    public void LeiasSportingBlasterPrintedUsesOneForceToDeployOnLeiaAndTwoOnOtherWarrior() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(1, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("card"), scn.GetLSCard("card"), scn.GetLSCard("leia"), false, null, false, 0, null, false), scn.epsilon);
    }
}
