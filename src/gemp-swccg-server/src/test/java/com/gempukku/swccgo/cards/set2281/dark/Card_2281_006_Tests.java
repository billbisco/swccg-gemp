package com.gempukku.swccgo.cards.set2281.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.assertCharacterMayNotDeployWhileOtherIsOnTable;
import static com.gempukku.swccgo.cards.Vb89VersionAsserts.assertSameCard;
import static com.gempukku.swccgo.cards.Vb89VersionAsserts.assertVersion;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** R'tic H'weei: original version of 1281_6 (Virtual Block 8.1 release sheet (2012-05-11)). Anything Goes only. */
public class Card_2281_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("rtic", "2281_6");
                    put("jawablaster", "2_159"); // Jawa Blaster
                    put("trooper1", "1_194"); // Stormtrooper, deploy 1
                    put("trooper2", "1_194");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation, // Tatooine: Marketplace (battleground)
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void RticHweeiStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rtic").getBlueprint();
        assertEquals("R'tic H'weei", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.JAWA, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.LEGACY_BLOCK_8);
            add(Icon.TATOOINE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_8_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void RticHweeiTakesJawaBlasterIntoHandFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        var rtic = scn.GetDSCard("rtic");
        var jawablaster = scn.GetDSCard("jawablaster");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rtic);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(jawablaster);
        assertTrue(scn.DSCardActionAvailable(rtic, "Take card into hand from Reserve Deck"));
        scn.DSUseCardAction(rtic, "Take card into hand from Reserve Deck");
        scn.DSChooseCard(jawablaster);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, jawablaster);
        scn.MoveCardsToTopOfOwnReserveDeck(jawablaster);
        if (scn.AwaitingLSDeployPhaseActions()) {
            scn.LSPass();
        }
        assertFalse(scn.DSCardActionAvailable(rtic, "Take card into hand from Reserve Deck"));
    }

    @Test
    public void RticHweeiUsesOneForceInOpponentsForcePileOncePerTurnWhenPresentAtTatooineBattleground() {
        var scn = GetScenario();
        var rtic = scn.GetDSCard("rtic");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, rtic);
        scn.MoveCardsToHand(trooper1, trooper2);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        int lsForce = scn.GetLSForcePile().size();
        int dsForce = scn.GetDSForcePile().size();
        scn.DSDeployCard(trooper1);
        scn.DSChooseCard(site);
        scn.LSPass();
        assertTrue(scn.DSActionAvailable("Use 1 Force in opponent's Force Pile"));
        scn.DSChooseAction("Use 1 Force in opponent's Force Pile");
        scn.PassAllResponses();
        assertEquals(lsForce - 1, scn.GetLSForcePile().size());
        assertEquals(dsForce, scn.GetDSForcePile().size());

        if (scn.AwaitingLSDeployPhaseActions()) {
            scn.LSPass();
        }
        scn.DSDeployCard(trooper2);
        scn.DSChooseCard(site);
        scn.LSPass();
        assertFalse(scn.DSActionAvailable("Use 1 Force in opponent's Force Pile"));
    }

    @Test
    public void RticHweeiRTicHWeeiVersionIdentityAndText() {
        assertVersion("2281_6", "1281_6", "R'tic H'weei",
                "Once per game, may ▲ Jawa Blaster or a card with 'sandcrawler' in title or gametext. Once per turn, if present at a Tatooine battleground and there is more than 1 Force in opponent's Force Pile, you may use 1 Force in opponent's Force Pile.",
                "", java.time.LocalDate.of(2012, 5, 11), java.time.LocalDate.of(2012, 7, 21));
        assertSameCard("2281_6", "1281_6");
    }

    @Test
    public void RticHweeiRTicHWeeiVersionIsTheSameUniqueCardAsTheCurrentOne() {
        assertCharacterMayNotDeployWhileOtherIsOnTable("2281_6", "1281_6");
    }
}
