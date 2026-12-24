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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("chewie", "2_3");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("rifle", "1_317");
                    put("saber", "1_324");
                    put("vader", "1_168");
                    put("atst", "8_171");
                    put("cannon", "8_178");
                    put("losses", "1230_35");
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

    /** A Stormtrooper with a blaster and Vader with his lightsaber lose a battle against Luke and Obi-Wan. */
    private VirtualTableScenario battleDamageToPay() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("losses"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetLSCard("chewie"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        return scn;
    }

    @Test
    public void InconsequentialLossesForfeitsANonLightsaberWeaponForThreeIntoUsedPile() {
        var scn = battleDamageToPay();
        int damage = scn.GetUnpaidDSBattleDamage();
        scn.DSUseCardAction(scn.GetDSCard("losses"), "Forfeit a weapon");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("saber")));
        scn.DSChooseCard(scn.GetDSCard("rifle"));
        scn.PassAllResponsesUntil("");
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetDSCard("saber")));
        assertEquals(damage - 3, scn.GetUnpaidDSBattleDamage());
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("rifle")));
    }
    @Test
    public void InconsequentialLossesDeploysAWeaponForFreeOnAJustDeployedVehicle() {
        var scn = GetScenario();
        var losses = scn.GetDSCard("losses");
        var atst = scn.GetDSCard("atst");
        var cannon = scn.GetDSCard("cannon");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(losses);
        scn.MoveCardsToDSHand(atst);
        scn.MoveCardsToBottomOfDSReserveDeck(cannon, scn.GetDSCard("rifle"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(atst);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !(scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(losses)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(losses, "Deploy a weapon");
        scn.PassAllResponsesUntil("Choose card");
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("rifle")));
        scn.DSChooseCard(cannon);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(atst, cannon));
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
