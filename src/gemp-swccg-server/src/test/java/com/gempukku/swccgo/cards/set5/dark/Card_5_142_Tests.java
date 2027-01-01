package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_142_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("field", "5_142");
                    put("vader", "1_168");
                    put("motti", "1_164");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ForceFieldStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("field").getBlueprint();

        assertEquals("Force Field", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A Rebel in battle at the Marketplace fires a Blaster Rifle at the target; Dark Side may respond. */
    private void FireAt(VirtualTableScenario scn, PhysicalCardImpl target, int force) {
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var field = scn.GetDSCard("field");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(field);
        scn.MoveCardsToLocation(dsLocation, luke, target);
        scn.AttachCardsTo(luke, rifle);
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsLocation);
        scn.EnsureDSForcePile(6);
        scn.DrainDSForcePileTo(force);
        scn.LSUseCardAction(rifle);
        scn.LSChooseCard(target);
        scn.PassForceUseResponses();
    }

    @Test
    public void ForceFieldUsedCancelsCharacterWeaponTargetingOfDarkJedi() {
        var scn = GetScenario();
        var field = scn.GetDSCard("field");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        FireAt(scn, vader, 6);
        scn.DSPlayUsedInterrupt(field);
        scn.PassAllResponses();
        assertFalse(vader.isHit());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertEquals(6, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, field);
    }

    @Test
    public void ForceFieldUsedMayNotProtectCharacterWhoIsNotDarkJedi() {
        var scn = GetScenario();
        var field = scn.GetDSCard("field");
        var motti = scn.GetDSCard("motti");

        scn.StartGame();
        FireAt(scn, motti, 6);
        assertFalse(scn.DSPlayUsedInterruptAvailable(field));
    }

    @Test
    public void ForceFieldLostCancelsWeaponTargetingOfYourCharacterInBattleForThreeForce() {
        var scn = GetScenario();
        var field = scn.GetDSCard("field");
        var motti = scn.GetDSCard("motti");

        scn.StartGame();
        FireAt(scn, motti, 6);
        scn.DSPlayLostInterrupt(field);
        scn.PassAllResponses();
        assertFalse(motti.isHit());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertEquals(6 - 3, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, field);
    }

    @Test
    public void ForceFieldLostMayNotBePlayedWithTwoForce() {
        var scn = GetScenario();
        var field = scn.GetDSCard("field");
        var motti = scn.GetDSCard("motti");

        scn.StartGame();
        FireAt(scn, motti, 2);
        assertFalse(scn.DSCardPlayAvailable(field));
    }
}
