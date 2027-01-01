package com.gempukku.swccgo.cards.set4.dark;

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

/** Dengar's Blaster Carbine */
public class Card_4_176o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("harc", "7_20"); // Harc Seff
                }},
                new HashMap<>() {{
                    put("card", "4_176o"); // Dengar's Blaster Carbine
                    put("dengar", "4_100"); // Dengar
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DengarsBlasterCarbinePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dengar's Blaster Carbine", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    /** The given character fires for 1 Force at Harc Seff, ability 2 and armor 3, and draws the given destiny. */
    private void Fire(VirtualTableScenario scn, PhysicalCardImpl shooter, int destiny) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), shooter, scn.GetLSCard("harc"));
        scn.AttachCardsTo(shooter, scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("harc"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void DengarsBlasterCarbinePrintedHitsCharacterWhenDestinyPlusOneIsMoreThanAbilityWhateverItsArmor() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetDSCard("trooper"), 2);
        assertTrue(scn.GetLSCard("harc").isHit());
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("harc")));
    }

    @Test
    public void DengarsBlasterCarbinePrintedMissesCharacterWhenDestinyPlusOneEqualsAbility() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetDSCard("trooper"), 1);
        assertFalse(scn.GetLSCard("harc").isHit());
    }

    @Test
    public void DengarsBlasterCarbinePrintedResetsForfeitToZeroWhenHitByDengar() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetDSCard("dengar"), 2);
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("harc")));
    }
}
