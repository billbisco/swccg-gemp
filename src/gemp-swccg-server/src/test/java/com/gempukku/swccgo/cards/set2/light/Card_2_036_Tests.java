package com.gempukku.swccgo.cards.set2.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_36");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("paploo", "8_24");
                    put("rifle", "1_153");
                    put("rifle2", "1_153");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("comlink", "1_201");
                    put("vader", "1_168");
                    put("levitation", "5_160");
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
    public void MercSunletStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Merc Sunlet", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
    }

    private void giveThiefSkill(VirtualTableScenario scn) {
        var lsite = scn.GetLSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var paploo = scn.GetLSCard("paploo");
        var trooper = scn.GetDSCard("trooper");
        var comlink = scn.GetDSCard("comlink");
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(lsite, rebel, paploo, trooper);
        scn.AttachCardsTo(trooper, comlink);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(card, "Deploy");
    }

    @Test
    public void MercSunletGivesThiefSkillToANonThiefAndStealsADeviceWhenDestinyIsLess() {
        var scn = GetScenario();
        var paploo = scn.GetLSCard("paploo");
        var rebel = scn.GetLSCard("rebel");
        var comlink = scn.GetDSCard("comlink");
        var card = scn.GetLSCard("card");

        giveThiefSkill(scn);
        assertFalse(scn.LSHasCardChoiceAvailable(paploo));
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        assertTrue(scn.HasKeyword(rebel, Keyword.THIEF));
        scn.SkipToLSTurn(Phase.CONTROL);
        int destiny = scn.GetDestiny(comlink);
        scn.PrepareLSDestiny(destiny - 1);
        scn.LSUseCardAction(card, "Steal device");
        scn.LSChooseCard(comlink);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(rebel, comlink));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card, "Steal device"));
    }

    @Test
    public void MercSunletDoesNotStealWhenDestinyEqualsTheDevicesDestiny() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var comlink = scn.GetDSCard("comlink");
        var card = scn.GetLSCard("card");
        var trooper = scn.GetDSCard("trooper");

        giveThiefSkill(scn);
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(scn.GetDestiny(comlink));
        scn.LSUseCardAction(card, "Steal device");
        scn.LSChooseCard(comlink);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, comlink));
    }

    @Test
    public void MercSunletOnAWeaponPreventsItsTheft() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var rifle = scn.GetLSCard("rifle");
        var rifle2 = scn.GetLSCard("rifle2");
        var card = scn.GetLSCard("card");
        var levitation = scn.GetDSCard("levitation");

        scn.StartGame();
        scn.MoveCardsToLocation(lsite, rebel, luke, vader);
        scn.AttachCardsTo(rebel, rifle);
        scn.AttachCardsTo(luke, rifle2);
        scn.MoveCardsToLSHand(card);
        scn.MoveCardsToDSHand(levitation);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(card, "weapon");
        scn.LSChooseCard(rifle);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(rifle, card));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(lsite);
        scn.DSPlayCard(levitation, "Steal");
        assertTrue(scn.DSHasCardChoiceAvailable(rifle2));
        assertFalse(scn.DSHasCardChoiceAvailable(rifle));
    }
}
