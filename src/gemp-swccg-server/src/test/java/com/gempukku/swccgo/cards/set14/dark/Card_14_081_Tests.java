package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_14_081_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("nute", "14_81");
                    put("droid", "12_104");
                    put("infantry", "14_80");
                    put("aat", "14_120");
                    put("away", "14_106");
                    put("trooper", "1_194");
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
    public void NuteGunrayNeimoidianViceroyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nute").getBlueprint();

        assertEquals("Nute Gunray, Neimoidian Viceroy", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void NuteGunrayNeimoidianViceroyIsImmuneToAttritionLessThanTwicePresenceDroidsPresent() {
        var scn = GetScenario();
        var nute = scn.GetDSCard("nute");
        var droid = scn.GetDSCard("droid");
        var infantry = scn.GetDSCard("infantry");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        var mq = scn.game().getModifiersQuerying();

        scn.StartGame();
        scn.MoveCardsToLocation(site, nute, trooper);
        assertEquals(0, mq.getImmunityToAttritionLessThan(scn.gameState(), nute), scn.epsilon);
        scn.MoveCardsToLocation(site, droid);
        assertEquals(2, mq.getImmunityToAttritionLessThan(scn.gameState(), nute), scn.epsilon);
        scn.MoveCardsToLocation(site, infantry);
        assertEquals(4, mq.getImmunityToAttritionLessThan(scn.gameState(), nute), scn.epsilon);
    }

    @Test
    public void NuteGunrayNeimoidianViceroyTakesTakeThemAwayIntoHandOncePerTurn() {
        var scn = GetScenario();
        var nute = scn.GetDSCard("nute");
        var away = scn.GetDSCard("away");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), nute);
        scn.MoveCardsToBottomOfDSReserveDeck(away);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(nute, "Take card into hand");
        scn.DSChooseCard(away);
        scn.PassAllResponses();
        assertInHand(away);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(nute, "Take card into hand"));
    }

    private int battleDestinyTotal(VirtualTableScenario scn, String drawn) {
        var nute = scn.GetDSCard("nute");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, nute, trooper, luke);
        scn.LSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(drawn));
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void NuteGunrayNeimoidianViceroyAddsOneToPresenceDroidsAndAATsDrawnForBattleDestiny() {
        var scn = GetScenario();
        assertEquals(3 + 1, battleDestinyTotal(scn, "infantry"));
        assertEquals(3 + 1, battleDestinyTotal(GetScenario(), "aat"));
        assertEquals(4, battleDestinyTotal(GetScenario(), "away"));
    }

    private boolean lukeIsHitByInfantryBattleDroidDrawnForWeaponDestiny(VirtualTableScenario scn, boolean withNute) {
        var nute = scn.GetDSCard("nute");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var infantry = scn.GetDSCard("infantry");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        //Blaster Rifle adds 1: an Infantry Battle Droid (destiny 3) exceeds the defense value of 4 only with 1 more
        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, luke);
        if (withNute) {
            scn.MoveCardsToLocation(site, nute);
        }
        scn.AttachCardsTo(trooper, rifle);
        scn.DSActivateForceCheat(2);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.MoveCardsToTopOfDSReserveDeck(infantry);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(luke);
        scn.PassResponses("Fire ");
        scn.PassAllResponses();
        return luke.isHit();
    }

    @Test
    public void NuteGunrayNeimoidianViceroyAddsOneToPresenceDroidDrawnForWeaponDestiny() {
        var scn = GetScenario();
        assertTrue(lukeIsHitByInfantryBattleDroidDrawnForWeaponDestiny(scn, true));
        assertFalse(lukeIsHitByInfantryBattleDroidDrawnForWeaponDestiny(GetScenario(), false));
    }
}
