package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_154_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("wounded", "8_154");
                    put("stormtrooper", "1_194");
                    put("rifle", "1_312");
                    put("vader", "1_168");
                    put("saber", "1_314");
                    put("guard", "1_170");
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
    public void WoundedWarriorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wounded").getBlueprint();

        assertEquals("Wounded Warrior", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float ImmunityLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void PassUntilHit(VirtualTableScenario scn) {
        scn.PassResponses("Use ");
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
    }

    private void HitWith(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl shooter, PhysicalCardImpl target) {
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var wounded = scn.GetDSCard("wounded");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, stormtrooper, vader, trooper, luke);
        scn.AttachCardsTo(shooter, weapon);
        scn.MoveCardsToDSHand(wounded);
        scn.DSActivateForceCheat(8);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(weapon, "Fire");
        scn.DSChooseCard(target);
        PassUntilHit(scn);
    }

    @Test
    public void WoundedWarriorCancelsLeiasGameTextForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only Leia
        //test2: her immunity to attrition is gone
        //test3: until end of turn
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var wounded = scn.GetDSCard("wounded");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia, luke);
        scn.MoveCardsToDSHand(wounded);
        assertEquals(2, ImmunityLessThan(scn, leia), scn.epsilon);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(wounded);
        assertTrue(scn.DSHasCardChoiceAvailable(leia)); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(luke));
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        assertEquals(0, ImmunityLessThan(scn, leia), scn.epsilon); //test2
        assertInZone(Zone.TOP_OF_USED_PILE, wounded);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(2, ImmunityLessThan(scn, leia), scn.epsilon); //test3
    }

    @Test
    public void WoundedWarriorResetsPowerAndAbilityOfCharacterHitByYourWeapon() {
        var scn = GetScenario();
        //test1: power 0, no ability for battle destiny
        //test2: until end of turn
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var wounded = scn.GetDSCard("wounded");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");

        HitWith(scn, rifle, stormtrooper, luke);
        scn.LSPass();
        scn.DSPlayCard(wounded, "power to 0");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(0, scn.GetPower(luke)); //test1
        assertEquals(0, scn.GetBattleDestinyAbility(luke));
        assertEquals(1, scn.GetBattleDestinyAbility(trooper));
        assertInZone(Zone.TOP_OF_USED_PILE, wounded);
    }

    @Test
    public void WoundedWarriorCannotBePlayedAfterHitByLightsaber() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var wounded = scn.GetDSCard("wounded");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");

        HitWith(scn, saber, vader, luke);
        scn.LSPass();
        scn.DSExpectDecision("HIT");
        assertFalse(scn.DSCardPlayAvailable(wounded, "power to 0"));
    }

    @Test
    public void WoundedWarriorCannotBePlayedAfterHitByOpponentsWeapon() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var trooper = scn.GetLSCard("trooper");
        var blaster = scn.GetLSCard("blaster");
        var wounded = scn.GetDSCard("wounded");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, stormtrooper, trooper, leia);
        scn.AttachCardsTo(leia, blaster);
        scn.MoveCardsToDSHand(wounded);
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(stormtrooper);
        PassUntilHit(scn);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(wounded, "power to 0"));
    }
}
