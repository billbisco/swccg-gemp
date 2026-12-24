package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_035B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("losses", "1230_35");
                    put("vader", "1_168");
                    put("blaster", "1_317");
                    put("rifle", "1_312");
                    put("saber", "1_324");
                    put("system", "1_289");
                    put("tie", "1_304");
                    put("cannon", "2_158");
                    put("battery", "1_323");
                    put("bast", "1_165");
                    put("trooper", "1_194");
                    put("scout", "8_171");
                    put("dual", "8_178");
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
    public void InconsequentialLossesStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("losses").getBlueprint();
        assertEquals("Inconsequential Losses", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void InconsequentialLossesDeploysOnTable() {
        var scn = GetScenario();
        var losses = scn.GetDSCard("losses");
        scn.StartGame();
        scn.MoveCardsToDSHand(losses);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(losses));
        scn.DSPlayCard(losses);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, losses);
    }

    private VirtualTableScenario Losing(boolean effectOnTable, String character, String... weapons) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        if (effectOnTable)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("losses"));
        scn.MoveCardsToLocation(site, scn.GetDSCard(character), scn.GetLSCard("luke"));
        for (String weapon : weapons)
            scn.AttachCardsTo(scn.GetDSCard(character), scn.GetDSCard(weapon));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(6);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(true);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void InconsequentialLossesLetsYouForfeitEachWeaponForThreeIntoUsedPile() {
        var scn = Losing(true, "trooper", "blaster", "rifle");
        assertTrue(scn.AwaitingDSAttritionPayment() || scn.AwaitingDSBattleDamagePayment());
        int attrition = scn.GetUnpaidDSAttrition();
        assertTrue(attrition > 3);
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.PassAllResponses();
        assertEquals(attrition - 3, scn.GetUnpaidDSAttrition());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("blaster"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("rifle")));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void InconsequentialLossesIsNeededToForfeitWeapons() {
        var scn = Losing(false, "trooper", "blaster");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("blaster")));
    }

    @Test
    public void InconsequentialLossesDoesNotLetYouForfeitLightsaber() {
        var scn = Losing(true, "vader", "saber", "blaster");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("blaster")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("saber")));
    }

    private VirtualTableScenario Deployed(String card) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("losses"));
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.DrainDSForcePileTo(3);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("cannon"), scn.GetDSCard("battery"), scn.GetDSCard("blaster"));
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(card.equals("tie") ? scn.GetDSCard("system") : scn.GetDSStartingLocation());
        return scn;
    }

    private boolean Offered(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("losses")))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void InconsequentialLossesDeploysWeaponForFreeOnJustDeployedStarship() {
        var scn = Deployed("tie");
        assertTrue(Offered(scn));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("losses"));
        scn.PassAllResponses();
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("blaster")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("battery")));
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("tie"), scn.GetDSCard("cannon")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void InconsequentialLossesDeploysWeaponForFreeOnJustDeployedVehicle() {
        var scn = Deployed("scout");
        assertTrue(Offered(scn));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("dual"));
        scn.DSUseCardAction(scn.GetDSCard("losses"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("dual"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("scout"), scn.GetDSCard("dual")));
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void InconsequentialLossesDoesNotDeployWeaponAfterDeployingCharacter() {
        assertFalse(Offered(Deployed("bast")));
    }

    @Test
    public void InconsequentialLossesDeployMayBeDeclinedAndIgnoresOpponentsStarship() {
        var scn = Deployed("tie");
        assertTrue(Offered(scn));
        scn.PassAllResponses();
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("cannon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(scn.GetLSCard("xwing"));
        scn.LSChooseCard(scn.GetDSCard("system"));
        assertFalse(Offered(scn));
        assertAtLocation(scn.GetDSCard("system"), scn.GetLSCard("xwing"));
    }
}
