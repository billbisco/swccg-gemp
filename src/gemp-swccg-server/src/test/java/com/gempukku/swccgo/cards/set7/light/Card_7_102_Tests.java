package com.gempukku.swccgo.cards.set7.light;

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

public class Card_7_102_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("slight", "7_102");
                    put("luke", "1_19");
                    put("rifle", "1_153");
                    put("saber", "1_155");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("rifle2", "1_312");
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
    public void SlightWeaponsMalfunctionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("slight").getBlueprint();

        assertEquals("Slight Weapons Malfunction", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side battles Vader; the weapon is fired at him and misses. */
    private void Fire(VirtualTableScenario scn, PhysicalCardImpl weapon) {
        var slight = scn.GetLSCard("slight");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(slight);
        scn.MoveCardsToLocation(dsLocation, luke, leia, vader);
        scn.AttachCardsTo(luke, weapon);
        scn.EnsureLSForcePile(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsLocation);
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(weapon);
        scn.LSChooseCard(vader);
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** Passes all responses; Light Side may not play the Interrupt at any of them. */
    private void PassResponsesWithoutInterruptOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.GetLSAvailableActions().stream().anyMatch(x -> x.contains("Add one battle destiny")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertFalse(scn.GetCurrentDecision().getText().contains("esponses"));
    }

    @Test
    public void SlightWeaponsMalfunctionAddsOneBattleDestinyIfYourWeaponWasJustFired() {
        var scn = GetScenario();
        var slight = scn.GetLSCard("slight");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        Fire(scn, rifle);
        int before = scn.GetLSBattleDestinyCount();
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.GetLSAvailableActions().stream().anyMatch(x -> x.contains("Add one battle destiny")));
        scn.LSPlayCard(slight);
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.USED_PILE, slight);
    }

    @Test
    public void SlightWeaponsMalfunctionMayNotBePlayedAfterLightsaber() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");

        scn.StartGame();
        Fire(scn, saber);
        PassResponsesWithoutInterruptOffered(scn);
    }

    @Test
    public void SlightWeaponsMalfunctionMayNotBePlayedAfterOpponentsWeapon() {
        var scn = GetScenario();
        var slight = scn.GetLSCard("slight");
        var luke = scn.GetLSCard("luke");
        var rifle2 = scn.GetDSCard("rifle2");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(slight);
        scn.MoveCardsToLocation(dsLocation, luke, scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetDSFiller(1), rifle2);
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsLocation);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(rifle2);
        scn.DSChooseCard(luke);
        PassResponsesWithoutInterruptOffered(scn);
    }
}
