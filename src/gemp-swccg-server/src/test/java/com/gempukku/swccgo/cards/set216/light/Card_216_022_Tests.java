package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bowcaster", "216_22");
                    put("warrior", "216_48"); // Wookiee Warrior (non-unique)
                    put("chewie", "2_3"); // Chewbacca (unique)
                    put("han", "1_11");
                    put("kachirho", "215_14"); // Kashyyyk: Kachirho
                    put("depths", "215_13"); // Kashyyyk: Forest Depths
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader (ability 6)
                    put("scout", "8_172"); // Tempest Scout 1 (armor 4)
                    put("stormtrooper", "1_194");
                    put("driver", "8_91"); // AT-ST Pilot
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BowcasterStatsAreCorrect() {
        /**
         * Title: Bowcaster
         * Side: Light
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNRESTRICTED
         * Destiny: 2
         * Icons: Weapon, A New Hope, Virtual Set 16
         * Keywords: Bowcaster
         * Set: Virtual Set 16
         * Lore: Hand-crafted weapon of choice among Wookiees. Fires explosive 'quarrels' (which look like blaster bolts). Requires great strength to use. Extra ammo carried on bandoliers.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("bowcaster").getBlueprint();

        assertEquals("Bowcaster", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals("Hand-crafted weapon of choice among Wookiees. Fires explosive 'quarrels' (which look like blaster bolts). Requires great strength to use. Extra ammo carried on bandoliers.", card.getLore());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOWCASTER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void BowcasterDeploysOnlyOnYourWookiee() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("warrior"), scn.GetLSCard("chewie"), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("bowcaster"));
        LSReady(scn, 1);
        scn.LSDeployCard(scn.GetLSCard("bowcaster"));
        assertTrue(LSMayChoose(scn, scn.GetLSCard("warrior")));
        assertTrue(LSMayChoose(scn, scn.GetLSCard("chewie")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("han")));
        scn.LSChooseCard(scn.GetLSCard("warrior"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("warrior"), scn.GetLSCard("bowcaster")));
    }

    @Test
    public void BowcasterAddsOneToPowerOnlyIfWookieeIsNonUnique() {
        for (String wookiee : new String[]{"warrior", "chewie"}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(wookiee));
            float power = scn.GetPower(scn.GetLSCard(wookiee));
            scn.AttachCardsTo(scn.GetLSCard(wookiee), scn.GetLSCard("bowcaster"));
            assertEquals(wookiee.equals("warrior") ? power + 1 : power, scn.GetPower(scn.GetLSCard(wookiee)), scn.epsilon);
        }
    }

    private VirtualTableScenario Fire(String target, int destiny, int kashyyykSites) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        if (kashyyykSites > 0) {
            scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
            scn.MoveCardsToLocation(scn.GetLSCard("kachirho"), scn.GetLSCard("trooper"));
        }
        if (kashyyykSites > 1) {
            scn.MoveLocationToTable(scn.GetLSCard("depths"));
            scn.MoveCardsToLocation(scn.GetLSCard("depths"), scn.GetLSCard("han"));
        }
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetDSCard(target), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(scn.GetLSCard("chewie"), scn.GetLSCard("bowcaster"));
        if (target.equals("scout")) scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("driver"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("bowcaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void BowcasterHitsCharacterForFreeOnlyIfDestinyMoreThanDefenseValueAndMakesItPowerMinusThree() {
        //test1: 7 against 6; test2: 6 against 6
        var scn = Fire("vader", 7, 0);
        assertTrue(scn.GetDSCard("vader").isHit()); //test1
        assertEquals(6 - 3, scn.GetPower(scn.GetDSCard("vader")), scn.epsilon);
        scn = Fire("vader", 6, 0);
        assertFalse(scn.GetDSCard("vader").isHit()); //test2
        assertEquals(6, scn.GetPower(scn.GetDSCard("vader")), scn.epsilon);
    }

    @Test
    public void BowcasterReducesPowerOfTheHitTargetOnlyOnce() {
        var scn = Fire("vader", 7, 0);
        long reductions = scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.gameState(), ModifierType.POWER, scn.GetDSCard("vader")).stream()
                .filter(modifier -> modifier.getSource(scn.gameState()) == scn.GetLSCard("bowcaster")).count();
        assertEquals(1, reductions);
    }

    @Test
    public void BowcasterAddsOneForEachKashyyykLocationYouControl() {
        //test1: 5 + 1 is not more than 6; test2: 5 + 2 is
        assertFalse(Fire("vader", 5, 1).GetDSCard("vader").isHit()); //test1
        assertTrue(Fire("vader", 5, 2).GetDSCard("vader").isHit()); //test2
    }

    @Test
    public void BowcasterMayTargetVehicle() {
        //test1: 5 against 4; test2: 4 against 4
        assertTrue(Fire("scout", 5, 0).GetDSCard("scout").isHit()); //test1
        assertFalse(Fire("scout", 4, 0).GetDSCard("scout").isHit()); //test2
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        return mayChoose(scn, VirtualTableScenario.LS, card);
    }
}
