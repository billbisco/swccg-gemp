package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_5_179_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("speeder", "3_69");
                }},
                new HashMap<>() {{
                    put("rifle", "5_179");
                    put("boba", "5_91");
                    put("dengar", "4_100");
                    put("trooper", "1_194");
                }},
                10,
                10,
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
    public void BobaFettsBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rifle").getBlueprint();

        assertEquals("Boba Fett's Blaster Rifle", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    @Test
    public void BobaFettsBlasterRifleCostsOneForceOnBobaFettAndThreeOnYourOtherBountyHunter() {
        var scn = GetScenario();
        var rifle = scn.GetDSCard("rifle");
        var boba = scn.GetDSCard("boba");
        var dengar = scn.GetDSCard("dengar");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, boba, dengar, trooper);
        scn.MoveCardsToDSHand(rifle);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(rifle);
        assertTrue(scn.DSHasCardChoicesAvailable(boba, dengar));
        assertTrue(scn.DSHasCardChoiceNotAvailable(trooper));
        scn.DSChooseCard(boba);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(boba, rifle));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void BobaFettsBlasterRifleCostsThreeForceOnDengar() {
        var scn = GetScenario();
        var rifle = scn.GetDSCard("rifle");
        var dengar = scn.GetDSCard("dengar");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, dengar);
        scn.MoveCardsToDSHand(rifle);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(rifle, dengar);
        assertTrue(scn.IsAttachedTo(dengar, rifle));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void BobaFettsBlasterRifleFiresRepeatedlyAndHitsOnlyAboveDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetDSCard("rifle");
        var boba = scn.GetDSCard("boba");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, boba, luke);
        scn.AttachCardsTo(boba, rifle);
        scn.EnsureDSForcePile(8);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(luke);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertFalse(luke.isHit());
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.DSChooseYes();
        scn.PrepareDSDestiny(5);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void BobaFettsBlasterRifleAddsOneWhenTargetingAVehicle() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");
        var rifle = scn.GetDSCard("rifle");
        var boba = scn.GetDSCard("boba");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, boba, speeder);
        scn.AttachCardsTo(boba, rifle);
        scn.EnsureDSForcePile(8);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(speeder);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(speeder.isHit());
    }

    @Test
    public void BobaFettsBlasterRifleMayDeployAsAReact() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetDSCard("rifle");
        var boba = scn.GetDSCard("boba");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, boba, luke);
        scn.MoveCardsToDSHand(rifle);
        scn.EnsureDSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(boba);
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.IsAttachedTo(boba, rifle));
    }
}
