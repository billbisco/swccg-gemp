package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_082_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("gunray", "14_82");
                    put("droid", "14_80");
                    put("droid2", "14_80");
                    put("aat", "14_120");
                    put("walker", "3_155");
                    put("rifle", "1_317");
                    put("trooper", "1_194");
                    put("away", "14_106");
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
        var card = scn.GetDSCard("gunray").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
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
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.GUNRAY);
        }});
    }

    /** Gunray battles Luke and Dark Side's one battle destiny draw is this card. */
    private void DSDrawsBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl destiny, int expected) {
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfDSReserveDeck(destiny);
        scn.PassWeaponsSegmentActions();
        for (int i = 0; i < 20 && !scn.DSDecisionAvailable("Do you want to draw"); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSChooseYes();
        for (int i = 0; i < 20 && scn.GetDSTotalDestiny() == 0; i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(expected, scn.GetDSTotalDestiny());
    }

    @Test
    public void NuteGunrayNeimoidianViceroyAddsOneToPresenceDroidDrawnForBattleDestiny() {
        var scn = GetScenario();
        //test1: an Infantry Battle Droid is destiny 3
        var gunray = scn.GetDSCard("gunray");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, gunray);
        DSDrawsBattleDestiny(scn, droid, 4); //test1
    }

    @Test
    public void NuteGunrayNeimoidianViceroyAddsOneToAatDrawnForBattleDestiny() {
        var scn = GetScenario();
        //test1: AAT Assault Leader is destiny 3
        var gunray = scn.GetDSCard("gunray");
        var aat = scn.GetDSCard("aat");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, gunray);
        DSDrawsBattleDestiny(scn, aat, 4); //test1
    }

    @Test
    public void NuteGunrayNeimoidianViceroyAddsNothingToAtAtDrawnForBattleDestiny() {
        var scn = GetScenario();
        //test1: Blizzard 2 is destiny 2
        var gunray = scn.GetDSCard("gunray");
        var walker = scn.GetDSCard("walker");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, gunray);
        DSDrawsBattleDestiny(scn, walker, 2); //test1
    }

    /** A stormtrooper fires an Imperial Blaster at Leia (defense value 3) and draws this card for weapon destiny. */
    private void TrooperFiresAtLeia(VirtualTableScenario scn, PhysicalCardImpl destiny) {
        var leia = scn.GetLSCard("leia");
        var rifle = scn.GetDSCard("rifle");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, trooper, leia);
        scn.AttachCardsTo(trooper, rifle);
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfDSReserveDeck(destiny);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
    }

    @Test
    public void NuteGunrayNeimoidianViceroyAddsOneToAatDrawnForWeaponDestiny() {
        var scn = GetScenario();
        //test1: 3 + 1 against 3
        var leia = scn.GetLSCard("leia");
        var gunray = scn.GetDSCard("gunray");
        var aat = scn.GetDSCard("aat");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, gunray);
        TrooperFiresAtLeia(scn, aat);
        assertTrue(leia.isHit()); //test1
    }

    @Test
    public void NuteGunrayNeimoidianViceroyAatDrawnForWeaponDestinyMissesWithoutHim() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var aat = scn.GetDSCard("aat");

        scn.StartGame();
        TrooperFiresAtLeia(scn, aat);
        assertFalse(leia.isHit());
    }

    @Test
    public void NuteGunrayNeimoidianViceroyTakesTakeThemAwayIntoHandOncePerTurn() {
        var scn = GetScenario();
        var gunray = scn.GetDSCard("gunray");
        var away = scn.GetDSCard("away");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, gunray);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(away);
        scn.DSUseCardAction(gunray);
        scn.PassAllResponses();
        scn.DSChooseCard(away);
        scn.PassAllResponses();
        assertInHand(away);
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardActionAvailable(gunray));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(gunray));
    }

    @Test
    public void NuteGunrayNeimoidianViceroyIsImmuneToAttritionLessThanTwiceNumberOfPresenceDroidsPresent() {
        var scn = GetScenario();
        //test1: an AAT is no droid and a droid elsewhere does not count
        var gunray = scn.GetDSCard("gunray");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");
        var aat = scn.GetDSCard("aat");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, gunray, aat);
        scn.MoveCardsToLocation(chasm, droid, droid2);
        assertEquals(0, q.getImmunityToAttritionLessThan(scn.gameState(), gunray), scn.epsilon); //test1
        scn.MoveCardsToLocation(site, droid);
        assertEquals(2, q.getImmunityToAttritionLessThan(scn.gameState(), gunray), scn.epsilon);
        scn.MoveCardsToLocation(site, droid2);
        assertEquals(4, q.getImmunityToAttritionLessThan(scn.gameState(), gunray), scn.epsilon);
    }
}
