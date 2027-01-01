package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_5_093_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("vaporator", "1_41");
                }},
                new HashMap<>() {{
                    put("retwin", "5_93");
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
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
    public void ChiefRetwinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("retwin").getBlueprint();

        assertEquals("Chief Retwin", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ChiefRetwinHidesFromBattleForThreeForce() {
        var scn = GetScenario();
        var retwin = scn.GetDSCard("retwin");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, retwin, stormtrooper, luke);
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        int force = scn.GetDSForcePileCount();
        assertTrue(scn.IsParticipatingInBattle(retwin));
        scn.DSUseCardAction(retwin, "from battle");
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(retwin));
        assertTrue(scn.IsParticipatingInBattle(stormtrooper));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void ChiefRetwinMayNotHideWithTwoForce() {
        var scn = GetScenario();
        var retwin = scn.GetDSCard("retwin");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, retwin, stormtrooper, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(3);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSForcePileCount());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(retwin));
    }

    /** Retwin targets Vaporator (deploy cost 1) and draws the given destiny. */
    private VirtualTableScenario TargetVaporator(int destiny) {
        var scn = GetScenario();
        var retwin = scn.GetDSCard("retwin");
        var vaporator = scn.GetLSCard("vaporator");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, retwin);
        scn.AttachCardsTo(site, vaporator);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(retwin, "Target device or weapon");
        scn.DSChooseCard(vaporator);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void ChiefRetwinDestroysDeviceWhenDestinyExceedsDeployCost() {
        assertInZone(Zone.TOP_OF_LOST_PILE, TargetVaporator(2).GetLSCard("vaporator"));
    }

    @Test
    public void ChiefRetwinDeviceSurvivesWhenDestinyEqualsDeployCost() {
        var scn = TargetVaporator(1);
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetLSCard("vaporator")));
    }

    @Test
    public void ChiefRetwinMayNotTargetCharacterWeaponOrDeviceAtAnotherSite() {
        var scn = GetScenario();
        var retwin = scn.GetDSCard("retwin");
        var vader = scn.GetDSCard("vader");
        var blaster = scn.GetDSCard("blaster");
        var vaporator = scn.GetLSCard("vaporator");
        var site = scn.GetDSStartingLocation();
        var elsewhere = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(elsewhere, retwin, vader);
        scn.AttachCardsTo(vader, blaster);
        scn.AttachCardsTo(site, vaporator);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(retwin));
    }
}
