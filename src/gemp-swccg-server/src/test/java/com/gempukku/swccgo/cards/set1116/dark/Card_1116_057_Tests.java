package com.gempukku.swccgo.cards.set1116.dark;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.ArrayList;
import java.util.HashMap;
import org.junit.Test;

public class Card_1116_057_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(new HashMap<>() {{ put("luke", "1_19"); put("rifle", "1_153"); put("momaw", "1_20"); }},
                new HashMap<>() {{ put("armor", "1116_57"); put("alien", "1_172"); put("jango", "201_25");
                    put("mandalorian", "1115_66"); put("trooper", "1_194"); put("djas", "1_171"); }},
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MandalorianArmorStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("armor").getBlueprint();
        assertEquals("Mandalorian Armor", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals("Contains wrist lasers, rocket dart launchers, a flame projector, a projected grappling hook, a concussion grenade launcher, four kinds of sensors and a broad band antenna.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.DEVICE); }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.CLOUD_CITY);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{ add(Keyword.DEPLOYS_ON_CHARACTERS); }});
    }

    @Test
    public void MandalorianArmorDeploysOnlyOnYourAlienOfAbilityLessThanFour() {
        //test1: your alien of ability < 4
        //test2: your alien of ability 4 or more
        //test3: your non-alien
        //test4: opponent's alien
        var scn = GetScenario();
        var armor = scn.GetDSCard("armor");
        var alien = scn.GetDSCard("alien");
        var mandalorian = scn.GetDSCard("mandalorian");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), alien, mandalorian, scn.GetDSCard("djas"),
                scn.GetDSCard("trooper"), scn.GetLSCard("momaw"));
        scn.MoveCardsToDSHand(armor);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(armor);
        assertTrue(scn.DSHasCardChoicesAvailable(alien, mandalorian)); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("djas"))); //test2
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("trooper"))); //test3
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("momaw"))); //test4
        scn.DSChooseCard(alien);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(alien, armor));
    }

    @Test
    public void MandalorianArmorGivesOnlyTheWearerBountyHunterSkillAndImmunityToAttrition() {
        var scn = GetScenario();
        var alien = scn.GetDSCard("alien");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), alien, trooper);
        assertFalse(scn.HasKeyword(alien, Keyword.BOUNTY_HUNTER));
        assertFalse(scn.IsImmuneToAttrition(alien));
        scn.AttachCardsTo(alien, scn.GetDSCard("armor"));
        assertTrue(scn.HasKeyword(alien, Keyword.BOUNTY_HUNTER));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), alien), scn.epsilon);
        assertFalse(scn.HasKeyword(trooper, Keyword.BOUNTY_HUNTER));
        assertFalse(scn.IsImmuneToAttrition(trooper));
    }

    private VirtualTableScenario WearerJustHit(String wearerName, String victimName) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(wearerName), scn.GetLSCard("luke"));
        if (!victimName.equals(wearerName)) scn.MoveCardsToLocation(site, scn.GetDSCard(victimName));
        scn.AttachCardsTo(scn.GetDSCard(wearerName), scn.GetDSCard("armor"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(victimName));
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
        assertTrue(scn.GetDSCard(victimName).isHit());
        return scn;
    }

    private void RestoreWearer(String wearerName, Zone pile) {
        var scn = WearerJustHit(wearerName, wearerName);
        var armor = scn.GetDSCard("armor");
        assertTrue(scn.DSCardActionAvailable(armor, "Restore wearer to normal"));
        scn.DSUseCardAction(armor, "Restore wearer to normal");
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard(wearerName).isHit());
        assertInZone(pile, armor);
    }

    @Test
    public void MandalorianArmorGoesToUsedPileWhenRestoringTheMandalorian() {
        RestoreWearer("mandalorian", Zone.USED_PILE);
    }

    @Test
    public void MandalorianArmorGoesToLostPileWhenRestoringJango() {
        RestoreWearer("jango", Zone.LOST_PILE);
    }

    @Test
    public void MandalorianArmorGoesToLostPileWhenRestoringAnotherAlien() {
        RestoreWearer("alien", Zone.LOST_PILE);
    }

    @Test
    public void MandalorianArmorMayDeclineToRestoreWearer() {
        var scn = WearerJustHit("alien", "alien");
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("armor"), "Restore wearer to normal"));
        scn.DSPass();
        assertTrue(scn.GetDSCard("alien").isHit());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("alien"), scn.GetDSCard("armor")));
    }

    @Test
    public void MandalorianArmorDoesNotRestoreAnotherCharacterJustHit() {
        var scn = WearerJustHit("alien", "trooper");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("armor")));
    }
}
