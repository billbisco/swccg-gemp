package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1220_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("fire", "1220_58");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("vader", "1_168");
                    put("saber", "1_324");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @org.junit.Test
    public void DefensiveFireHasTheLatestText() {
        var scn = new com.gempukku.swccgo.framework.VirtualTableScenario(
                new java.util.HashMap<String, String>() {{  }},
                new java.util.HashMap<String, String>() {{ put("latest", "1220_58"); }},
                10, 10,
                com.gempukku.swccgo.framework.StartingSetup.DefaultLSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.DefaultDSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.NoLSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoDSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoLSShields,
                com.gempukku.swccgo.framework.StartingSetup.NoDSShields,
                com.gempukku.swccgo.framework.VirtualTableScenario.Open);
        var card = scn.GetDSCard("latest").getBlueprint();
        org.junit.Assert.assertEquals("If opponent just initiated battle, immediately fire a non-lightsaber, non-[Permanent Weapon] weapon present (for free and each weapon destiny is +2). That weapon may fire again this battle.",
                card.getGameText());
        org.junit.Assert.assertNull(card.getLegacyVersion());
        // batch R8: the current text is the Master List wording again
        org.junit.Assert.assertTrue(card.getGameText().contains("each weapon destiny is +2"));
    }

    @Test
    public void DefensiveFireStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fire").getBlueprint();

        assertEquals("Defensive Fire", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void opponentInitiatesBattle(VirtualTableScenario scn, PhysicalCardImpl shooter, PhysicalCardImpl weapon) {
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, shooter, scn.GetLSCard("han"));
        scn.AttachCardsTo(shooter, weapon);
        scn.MoveCardsToDSHand(scn.GetDSCard("fire"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
    }


    @Test
    public void DefensiveFireFiresAWeaponForFreeWithDestinyPlusTwoAndItMayFireAgain() {
        var scn = GetScenario();
        var fire = scn.GetDSCard("fire");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var han = scn.GetLSCard("han");
        opponentInitiatesBattle(scn, trooper, blaster);
        scn.DSActivateForceCheat(2);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(2);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(fire, "Fire a weapon");
        scn.DSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(han.isHit()); //2 +2 against defense value 3
        assertEquals(force, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, fire);

        //it may fire again this battle, normally
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(blaster, "Fire"));
    }

    @Test
    public void DefensiveFireCannotFireALightsaber() {
        var scn = GetScenario();
        var fire = scn.GetDSCard("fire");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        opponentInitiatesBattle(scn, vader, saber);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertInHand(fire);
    }

    @Test
    public void DefensiveFireCannotBePlayedWhenYouInitiateTheBattle() {
        var scn = GetScenario();
        var fire = scn.GetDSCard("fire");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var han = scn.GetLSCard("han");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, han);
        scn.AttachCardsTo(trooper, blaster);
        scn.MoveCardsToDSHand(fire);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertInHand(fire);
    }
}
