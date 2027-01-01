package com.gempukku.swccgo.cards.set601.dark;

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

/** Force Field (Virtual Block 6) */
public class Card_601_079_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("rifle", "1_153"); // Blaster Rifle
                    put("rebel", "209_3"); // CT-5385 (Tup)
                }},
                new HashMap<>() {{
                    put("card", "601_79"); // Force Field
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ForceFieldBlock6StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Force Field", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Light Side is firing a weapon at the given character with Force Field in Dark Side's hand. */
    private VirtualTableScenario GetTargeted(boolean permanentWeapon, String target) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), permanentWeapon ? scn.GetLSCard("rebel") : scn.GetLSCard("luke"), scn.GetDSCard(target));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(2);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(permanentWeapon ? scn.GetLSCard("rebel") : scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        return scn;
    }

    @Test
    public void ForceFieldBlock6UsedCancelsCharacterWeaponTargetingCharacterOfAbilityMoreThanFour() {
        var scn = GetTargeted(false, "vader");
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "USED: ")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayUsedInterrupt(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("vader").isHit());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void ForceFieldBlock6DoesNotCancelCharacterWeaponTargetingCharacterOfLowerAbility() {
        var scn = GetTargeted(false, "trooper");
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("trooper").isHit());
    }

    @Test
    public void ForceFieldBlock6LostUsesTwoForceToCancelPermanentWeapon() {
        var scn = GetTargeted(true, "trooper");
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "LOST: ")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        int force = scn.GetDSForcePileCount();
        scn.DSPlayLostInterrupt(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("trooper").isHit());
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }
}
