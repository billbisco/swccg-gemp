package com.gempukku.swccgo.cards.set1111.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1111_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("talz", "1_31");
                    put("madak", "1108_7");
                    put("trooper", "1_28");
                    put("commander", "2_17");
                    put("spy", "7_5");
                    put("kal", "1_15");
                }},
                new HashMap<>() {{
                    put("access", "1111_28");
                    put("wookiee", "3_127");
                }},
                10, 10,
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
    public void RestrictedAccessStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("access").getBlueprint();
        assertEquals("Restricted Access", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void RestrictedAccessSitsOnTableImmuneToAlter() {
        var scn = GetScenario();
        var access = scn.GetDSCard("access");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(access);
        assertInZone(Zone.SIDE_OF_TABLE, access);
        assertTrue(access.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    /** Opponent's deploy phase with the given Force and Luke and a Rebel Commander at Chasm Walkway. */
    private VirtualTableScenario opponentsDeployPhase(boolean withAccess, int force, String inHand) {
        var scn = GetScenario();
        scn.StartGame();
        if (withAccess) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("access"));
        }
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("madak"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("commander"));
        scn.MoveCardsToLSHand(scn.GetLSCard(inHand));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    /** Opponent deploys the card to Chasm Walkway for exactly the given Force. */
    private void deploysFor(String key, boolean withAccess, int cost) {
        var scn = opponentsDeployPhase(withAccess, 4, key);
        scn.LSDeployCard(scn.GetLSCard(key));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard(key));
        assertEquals(4 - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void RestrictedAccessCharacterDeployingForFreeCostsHalfItsPrintedDeployCost() {
        //a Bothan Spy, printed deploy 2, deploys free with the Rebel Commander
        deploysFor("spy", false, 0);
        deploysFor("spy", true, 1);
    }

    @Test
    public void RestrictedAccessCharacterDeployingForFreeByItsOwnGameTextCostsHalfToo() {
        deploysFor("trooper", false, 0);
        deploysFor("trooper", true, 1);
    }

    @Test
    public void RestrictedAccessCharacterDeployingForZeroForceCostsHalfItsPrintedDeployCost() {
        //a Talz, printed deploy 1, deploys for 0 Force with Ellorrs Madak
        deploysFor("talz", false, 0);
        deploysFor("talz", true, 1);
    }

    @Test
    public void RestrictedAccessPrintedDeployCostOfZeroCostsNothing() {
        deploysFor("kal", true, 0);
    }

    @Test
    public void RestrictedAccessCharacterCannotDeployForFreeWithoutTheForce() {
        var scn = opponentsDeployPhase(true, 0, "talz");
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("talz")));
    }

    @Test
    public void RestrictedAccessDoesNotRaiseANormalDeployCost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("access"));
        scn.MoveCardsToLSHand(scn.GetLSCard("commander"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.DrainLSForcePileTo(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("commander"), scn.GetLSStartingLocation());
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void RestrictedAccessIdJustAsSoonKissAWookieeMayNotBePlayed() {
        for (boolean withAccess : new boolean[]{false, true}) {
            var scn = GetScenario();
            scn.StartGame();
            if (withAccess) {
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("access"));
            }
            scn.MoveCardsToDSHand(scn.GetDSCard("wookiee"));
            scn.MoveCardsToLSHand(scn.GetLSCard("commander"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(3);
            scn.EnsureDSForcePile(3);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.LSDeployCard(scn.GetLSCard("commander"));
            scn.LSChooseCard(scn.GetLSStartingLocation());
            scn.PassForceUseResponses();
            scn.LSPass();
            assertEquals(!withAccess, scn.DSCardPlayAvailable(scn.GetDSCard("wookiee")));
        }
    }
}
