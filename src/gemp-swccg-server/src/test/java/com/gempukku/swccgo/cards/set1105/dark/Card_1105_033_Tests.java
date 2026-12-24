package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1105_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("fire", "1105_33");
                    put("dengar", "1105_34");
                    put("carbine", "4_176");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("boba", "108_5");
                    put("stormtrooper", "1_194");
                    put("blaster", "1_317");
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
    public void DefensiveFireStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fire").getBlueprint();

        assertEquals("Defensive Fire", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DefensiveFireIsPlayableWhenOpponentInitiatesBattleWithANonLightsaberWeaponPresent() {
        var scn = GetScenario();
        var fire = scn.GetDSCard("fire");
        var dengar = scn.GetDSCard("dengar");
        var carbine = scn.GetDSCard("carbine");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, dengar, luke);
        scn.AttachCardsTo(dengar, carbine);
        scn.MoveCardsToDSHand(fire);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertTrue(scn.DSCardPlayAvailable(fire));
    }

    /** Opponent (or you) starts a battle at Chasm Walkway; Defensive Fire is in hand and you have no Force. */
    private VirtualTableScenario BattleStarts(String initiator, String shooter, String weapon) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard(shooter), scn.GetLSCard("trooper"), scn.GetLSCard("leia"));
        if (weapon != null)
            scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard(weapon));
        scn.MoveCardsToDSHand(scn.GetDSCard("fire"));
        scn.SkipToTurn(initiator, 1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.DrainDSForcePileTo(initiator.equals(scn.DS) ? 1 : 0);
        scn.InitiateBattle(initiator, site);
        return scn;
    }

    private boolean Offered(VirtualTableScenario scn) {
        for (int i = 0; i < 6 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("fire")))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    private VirtualTableScenario FiredAt(String target, int destiny) {
        var scn = BattleStarts(VirtualTableScenario.LS, "stormtrooper", "blaster");
        assertTrue(Offered(scn));
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("fire"));
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DefensiveFireFiresForFreeWithWeaponDestinyPlusTwo() {
        // Leia has defense value 3: 2 + 2 is more, 1 + 2 is not
        var scn = FiredAt("leia", 2);
        assertTrue(scn.GetLSCard("leia").isHit());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("fire"));
        assertFalse(FiredAt("leia", 1).GetLSCard("leia").isHit());
    }

    @Test
    public void DefensiveFireLetsThatWeaponFireOnceMoreInTheSameBattle() {
        var scn = FiredAt("trooper", 6);
        scn.DSActivateForceCheat(3);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions() || scn.AwaitingDSWeaponsSegmentActions());
        if (scn.GetDecidingPlayer().equals(scn.LS)) scn.LSPass();
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        // No +2 for the normal shot: 3 is not more than 3
        assertFalse(scn.GetLSCard("leia").isHit());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("blaster")));
    }

    @Test
    public void DefensiveFireDoesNotFireLightsaber() {
        assertFalse(Offered(BattleStarts(VirtualTableScenario.LS, "vader", "saber")));
    }

    @Test
    public void DefensiveFireDoesNotFirePermanentWeapon() {
        assertFalse(Offered(BattleStarts(VirtualTableScenario.LS, "boba", null)));
    }

    @Test
    public void DefensiveFireIsNotPlayableWhenYouInitiateBattle() {
        assertFalse(Offered(BattleStarts(VirtualTableScenario.DS, "stormtrooper", "blaster")));
    }
}
