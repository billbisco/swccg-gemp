package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_122_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blaster", "1_152");
                    put("speeder", "3_69");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("atst", "8_172");
                    put("arnet", "8_110");
                    put("hit", "3_122");
                    put("rifle", "1_312");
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
    public void DirectHitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hit").getBlueprint();

        assertEquals("Direct Hit", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** A Stormtrooper fires a Blaster Rifle at the target with the destiny; the Interrupt is held. */
    private void FireAt(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        var hit = scn.GetDSCard("hit");
        var rifle = scn.GetDSCard("rifle");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(hit);
        scn.MoveCardsToLocation(dsLocation, target, scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetDSFiller(1), rifle);
        scn.EnsureDSForcePile(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsLocation);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(target);
    }

    @Test
    public void DirectHitUsedAddsOneToWeaponDestinyTargetingCombatVehicle() {
        var scn = GetScenario();
        //maneuver 4: 3 + 1 (rifle) misses, 1 more hits
        var speeder = scn.GetLSCard("speeder");
        var hit = scn.GetDSCard("hit");

        scn.StartGame();
        FireAt(scn, speeder, 3);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.GetDSAvailableActions().stream().anyMatch(x -> x.contains("Add 1 to weapon destiny")));
        scn.DSPlayUsedInterrupt(hit);
        scn.PassAllResponses();
        assertTrue(speeder.isHit());
        assertInZone(Zone.USED_PILE, hit);
    }

    @Test
    public void DirectHitWeaponDestinyMissesWithoutIt() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");

        scn.StartGame();
        FireAt(scn, speeder, 3);
        scn.PassAllResponses();
        assertFalse(speeder.isHit());
    }

    @Test
    public void DirectHitLostAddsThreeToWeaponDestinyTargetingCombatVehicle() {
        var scn = GetScenario();
        //test1: 1 + 1 (rifle) + 3 = 5 hits
        var speeder = scn.GetLSCard("speeder");
        var hit = scn.GetDSCard("hit");

        scn.StartGame();
        FireAt(scn, speeder, 1);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.GetDSAvailableActions().stream().anyMatch(x -> x.contains("Add 3 to weapon destiny")));
        scn.DSPlayLostInterrupt(hit);
        scn.PassAllResponses();
        assertTrue(speeder.isHit()); //test1
        assertInZone(Zone.LOST_PILE, hit);
    }

    @Test
    public void DirectHitMayNotBePlayedWhenCharacterIsTargeted() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        FireAt(scn, luke, 1);
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.GetDSAvailableActions().stream().anyMatch(x -> x.contains("weapon destiny")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertFalse(luke.isHit());
    }

    @Test
    public void DirectHitWorksForAnyWeaponDestinyWhenTargetingACombatVehicle() {
        //test1: opponent's weapon that targets your combat vehicle
        var scn = GetScenario();
        var hit = scn.GetDSCard("hit");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(hit);
        scn.MoveCardsToLocation(site, scn.GetDSCard("atst"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("atst"), scn.GetDSCard("arnet"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        scn.LSChooseCard(scn.GetDSCard("atst"));
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.GetDSAvailableActions().stream().anyMatch(x -> x.contains("Add 1 to weapon destiny")));
        scn.DSPlayUsedInterrupt(hit);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, hit); //test1
    }
}
