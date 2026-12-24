package com.gempukku.swccgo.cards.set1111.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1111_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("disarming", "1111_3");
                    put("assault", "1_113");
                    put("han", "1_11");
                    put("blaster", "1_152");
                    put("blaster2", "1_152");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("colo", "13_60");
                    put("bane", "1107_12");
                    put("reeyees", "6_121");
                    put("womprat", "7_215");
                    put("rancor", "6_139");
                    put("pit", "6_166");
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
    public void DisarmingCreatureStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("disarming").getBlueprint();

        assertEquals("Disarming Creature", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.HOTH);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DisarmingCreatureSitsOnTableAndCancelsColoClawFish() {
        var scn = GetScenario();
        var disarming = scn.GetLSCard("disarming");
        var colo = scn.GetDSCard("colo");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(disarming);
        scn.MoveCardsToDSSideOfTable(colo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PassAllResponses();
        assertTrue(colo.getZone() == Zone.LOST_PILE || colo.getZone() == Zone.TOP_OF_LOST_PILE);
    }

    /** Bane Malar is at Marketplace and Ree-Yees at Chasm Walkway; opponent drains at one of them. */
    private boolean surpriseAssaultMayCancelDrain(VirtualTableScenario scn, boolean withShield, boolean atBanesSite) {
        var marketplace = scn.GetDSStartingLocation();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("disarming"));
        }
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("bane"));
        scn.MoveCardsToLocation(walkway, scn.GetDSCard("reeyees"));
        scn.MoveCardsToLSHand(scn.GetLSCard("assault"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DSForceDrainAt(atBanesSite ? marketplace : walkway);
        return offered(scn, scn.LS, scn.GetLSCard("assault"), "");
    }

    @Test
    public void DisarmingCreatureBaneMalarNoLongerProtectsForceDrainsAtReeYeesSite() {
        var scn = GetScenario();
        assertTrue(surpriseAssaultMayCancelDrain(scn, true, false));
    }

    @Test
    public void DisarmingCreatureBaneMalarStillProtectsForceDrainsAtHisSite() {
        var scn = GetScenario();
        assertFalse(surpriseAssaultMayCancelDrain(scn, true, true));
    }

    @Test
    public void DisarmingCreatureBaneMalarProtectsForceDrainsAtReeYeesSiteWithoutTheShield() {
        var scn = GetScenario();
        assertFalse(surpriseAssaultMayCancelDrain(scn, false, false));
    }

    /** Opponent's creature attacks one of your two armed Rebels at this site; the number of blasters that may be fired. */
    private int blastersThatMayFireDuringAttack(VirtualTableScenario scn, boolean withShield, String creatureKey, PhysicalCardImpl site) {
        var creature = scn.GetDSCard(creatureKey);
        var blaster = scn.GetLSCard("blaster");
        var blaster2 = scn.GetLSCard("blaster2");
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("disarming"));
        }
        if (site.getZone() != Zone.LOCATIONS) {
            scn.MoveLocationToTable(site);
        }
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetLSCard("trooper"), creature);
        scn.AttachCardsTo(scn.GetLSCard("han"), blaster);
        scn.AttachCardsTo(scn.GetLSCard("trooper"), blaster2);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.DSUseCardAction(creature, "Initiate attack");
        scn.PassAllResponses();
        if (!scn.LSDecisionAvailable("weapons segment action")) {
            scn.DSPass();
        }
        return (scn.LSCardActionAvailable(blaster, "Fire") ? 1 : 0) + (scn.LSCardActionAvailable(blaster2, "Fire") ? 1 : 0);
    }

    @Test
    public void DisarmingCreatureAllYourCharactersAtTheSiteMayFireAtAnAttackingCreature() {
        var scn = GetScenario();
        assertEquals(2, blastersThatMayFireDuringAttack(scn, true, "womprat", scn.GetDSStartingLocation()));
    }

    @Test
    public void DisarmingCreatureOnlyTheAttackedCharacterMayFireWithoutTheShield() {
        var scn = GetScenario();
        assertEquals(1, blastersThatMayFireDuringAttack(scn, false, "womprat", scn.GetDSStartingLocation()));
    }

    @Test
    public void DisarmingCreatureDoesNotHelpAtAPit() {
        var scn = GetScenario();
        assertEquals(1, blastersThatMayFireDuringAttack(scn, true, "rancor", scn.GetDSCard("pit")));
    }

    @Test
    public void DisarmingCreatureNonParticipantMayHitTheCreature() {
        var scn = GetScenario();
        var womprat = scn.GetDSCard("womprat");
        assertEquals(2, blastersThatMayFireDuringAttack(scn, true, "womprat", scn.GetDSStartingLocation()));
        var bystander = scn.gameState().isParticipatingInAttack(scn.GetLSCard("han")) ? scn.GetLSCard("blaster2") : scn.GetLSCard("blaster");
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(bystander, "Fire");
        scn.LSChooseCard(womprat);
        scn.PassAllResponses();
        assertTrue(womprat.isHit());
    }

    /** Passes optional responses until this response is offered to this player; false if there are none left. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 80; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().contains("ptional response")) {
                return false;
            }
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, text)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
