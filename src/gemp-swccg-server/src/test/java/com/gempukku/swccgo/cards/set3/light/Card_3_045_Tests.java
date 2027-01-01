package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Lucky Shot */
public class Card_3_045_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_45"); // Lucky Shot
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("scout", "3_156"); // Blizzard Scout 1
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LuckyShotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lucky Shot", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Luke fires a blaster at the given target; the next decision is Light Side's, just before the given destiny is drawn. */
    private VirtualTableScenario GetFiring(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("scout"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureLSForcePile(1);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        return scn;
    }

    @Test
    public void LuckyShotUsedAddsOneToWeaponDestinyTargetingCombatVehicle() {
        var scn = GetFiring("scout", 4);
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("scout").isHit());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void LuckyShotUsedDoesNotAddMoreThanOne() {
        var scn = GetFiring("scout", 3);
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("scout").isHit());
    }

    @Test
    public void LuckyShotLostAddsThreeToWeaponDestinyTargetingCombatVehicle() {
        var scn = GetFiring("scout", 2);
        scn.LSPlayLostInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("scout").isHit());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void LuckyShotMayNotBePlayedWhenTargetingCharacter() {
        var scn = GetFiring("trooper", 0);
        assertFalse(scn.ActionAvailable(scn.LS, scn.GetLSCard("card"), "Add"));
    }
}
