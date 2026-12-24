package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_321_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("rifle", "7_321");
                    put("trevagg", "1_176");
                    put("djas", "1_171");
                    put("trooper", "1_194");
                    put("bounty", "5_113");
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
    public void FeltipernTrevaggsStunRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rifle").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RIFLE);
        }});
    }

    /** Dark Side deploys the rifle on this character for exactly this much Force. */
    private void DSDeploysRifleOn(VirtualTableScenario scn, PhysicalCardImpl bearer, int cost) {
        var rifle = scn.GetDSCard("rifle");
        var trevagg = scn.GetDSCard("trevagg");
        var djas = scn.GetDSCard("djas");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, trevagg, djas, trooper);
        scn.MoveCardsToDSHand(rifle);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(rifle);
        assertTrue(scn.DSHasCardChoicesAvailable(trevagg, djas));
        assertFalse(scn.DSHasCardChoiceAvailable(trooper));
        scn.DSChooseCard(bearer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bearer, rifle));
        assertEquals(force - cost, scn.GetDSForcePileCount());
    }

    @Test
    public void FeltipernTrevaggsStunRifleDeploysFreeOnFeltipernTrevagg() {
        var scn = GetScenario();
        var trevagg = scn.GetDSCard("trevagg");

        scn.StartGame();
        DSDeploysRifleOn(scn, trevagg, 0);
    }

    @Test
    public void FeltipernTrevaggsStunRifleDeploysOnYourOtherBountyHunterForTwoForce() {
        var scn = GetScenario();
        var djas = scn.GetDSCard("djas");

        scn.StartGame();
        DSDeploysRifleOn(scn, djas, 2);
    }

    /** Djas Puhr fires at Luke (defense value 4) for 2 Force and draws this destiny. */
    private void DjasFiresAtLuke(VirtualTableScenario scn, int destiny) {
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetDSCard("rifle");
        var djas = scn.GetDSCard("djas");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, djas, luke);
        scn.AttachCardsTo(djas, rifle);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void FeltipernTrevaggsStunRifleMayCaptureTargetWhenDestinyExceedsDefenseValue() {
        var scn = GetScenario();
        //test1: Djas Puhr seizes Luke
        var luke = scn.GetLSCard("luke");
        var djas = scn.GetDSCard("djas");

        scn.StartGame();
        DjasFiresAtLuke(scn, 5);
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(luke.isCaptive());
        assertTrue(scn.IsAttachedTo(djas, luke));
    }

    @Test
    public void FeltipernTrevaggsStunRifleDoesNotCaptureTargetWhenDestinyEqualsDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DjasFiresAtLuke(scn, 4);
        assertAtLocation(site, luke);
        assertFalse(luke.isCaptive());
        assertFalse(luke.isHit());
    }

    @Test
    public void FeltipernTrevaggsStunRifleAddsTwoWhenTargetHasBounty() {
        var scn = GetScenario();
        //test1: 3 + 2 against 4
        var luke = scn.GetLSCard("luke");
        var bounty = scn.GetDSCard("bounty");

        scn.StartGame();
        scn.AttachCardsTo(luke, bounty);
        DjasFiresAtLuke(scn, 3);
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(luke.isCaptive());
    }
}
