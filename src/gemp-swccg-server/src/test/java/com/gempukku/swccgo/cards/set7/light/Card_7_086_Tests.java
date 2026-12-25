package com.gempukku.swccgo.cards.set7.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_86");
                    put("speeder", "3_69");
                    put("cannon", "3_74");
                    put("rebel", "1_28");
                    put("madine", "8_14");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("tarkin", "1_179");
                }},
                60, 60,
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
    public void DesperateTacticsStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Desperate Tactics", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    private void battle(VirtualTableScenario scn, boolean armed) {
        var dsite = scn.GetDSStartingLocation();
        var speeder = scn.GetLSCard("speeder");
        var rebel = scn.GetLSCard("rebel");
        var madine = scn.GetLSCard("madine");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(dsite, speeder, rebel, madine, vader, trooper);
        if (armed) scn.AttachCardsTo(speeder, scn.GetLSCard("cannon"));
        scn.MoveCardsToLSHand(card);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsite);
    }

    @Test
    public void DesperateTacticsAddsABattleDestinyWhenYourVehicleWeaponWasJustFired() {
        var scn = GetScenario();
        var cannon = scn.GetLSCard("cannon");
        var trooper = scn.GetDSCard("trooper");
        var card = scn.GetLSCard("card");

        battle(scn, true);
        int count = scn.GetLSBattleDestinyCount();
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(cannon, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.DSPass();
        scn.LSPlayCard(card, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(count + 1, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.USED_PILE, card);
    }

    @Test
    public void DesperateTacticsCancelsOpponentsImmunityToAttritionForRemainderOfBattle() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var card = scn.GetLSCard("card");

        battle(scn, true);
        assertTrue(scn.IsImmuneToAttrition(vader) || scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader) == 5);
        scn.LSPlayCard(card, "Cancel immunity to attrition");
        scn.PassAllResponses();
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
    }

    @Test
    public void DesperateTacticsNotPlayableInABattleWithoutAVehicleOrArtilleryWeapon() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        battle(scn, false);
        assertFalse(scn.LSCardPlayAvailable(card));
    }
}
