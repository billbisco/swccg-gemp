package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Bowcaster */
public class Card_2_077o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_77o"); // Bowcaster
                    put("chewie", "2_3"); // Chewbacca
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("bubo", "6_138"); // Bubo
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BowcasterPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Bowcaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOWCASTER);
        }});
    }

    /** The given character fires for the given Force at the target and draws the given destiny. */
    private void Fire(VirtualTableScenario scn, PhysicalCardImpl shooter, int cost, int destiny) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), shooter, scn.GetDSCard("boba"));
        scn.AttachCardsTo(shooter, scn.GetLSCard("card"));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void BowcasterPrintedHitsCharacterWhenDestinyPlusOneIsMoreThanAbilityWhateverItsArmor() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetLSCard("trooper"), 7 - 1, 3);
        assertTrue(scn.GetDSCard("boba").isHit());
    }

    @Test
    public void BowcasterPrintedMissesCharacterWhenDestinyPlusOneEqualsAbility() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetLSCard("trooper"), 7 - 1, 2);
        assertFalse(scn.GetDSCard("boba").isHit());
    }

    @Test
    public void BowcasterPrintedMakesCreatureLostWhenDestinyPlusTwoIsMoreThanDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"));
        scn.AttachCardsTo(scn.GetLSCard("chewie"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bubo"));
        scn.PassDeployActions();
        scn.PassAllResponses();
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate attack on creature");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("bubo"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("bubo"));
    }

    @Test
    public void BowcasterPrintedUsesAtLeastOneForceWhenFiredByWarriorOfPowerSix() {
        var scn = GetScenario();
        scn.StartGame();
        Fire(scn, scn.GetLSCard("chewie"), 1, 3);
        assertTrue(scn.GetDSCard("boba").isHit());
    }
}
