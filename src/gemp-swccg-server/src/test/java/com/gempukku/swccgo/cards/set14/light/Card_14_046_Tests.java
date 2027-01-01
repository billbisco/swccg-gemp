package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_14_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wesa", "14_46");
                    put("fambaa", "14_59");
                    put("plains", "12_79");
                    put("chambers", "14_49");
                    put("gungan", "12_7");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("spy", "1_184");
                    put("blaster", "1_317");
                    put("trooper", "1_194");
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
    public void WesaGottaGrandArmyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wesa").getBlueprint();

        assertEquals("Wesa Gotta Grand Army", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void WesaGottaGrandArmyUsedTakesFambaaBattlePlainsOrBossNassChambersIntoHand() {
        var scn = GetScenario();
        var wesa = scn.GetLSCard("wesa");
        var fambaa = scn.GetLSCard("fambaa");
        var plains = scn.GetLSCard("plains");
        var chambers = scn.GetLSCard("chambers");
        var gungan = scn.GetLSCard("gungan");
        scn.StartGame();
        scn.MoveCardsToLSHand(wesa);
        scn.SkipToLSTurn(Phase.CONTROL);
        for (var card : new PhysicalCardImpl[] {fambaa, plains, chambers, gungan})
            scn.MoveCardsToBottomOfLSReserveDeck(card);
        scn.LSPlayCard(wesa, "into hand");
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(chambers);
        scn.PassAllResponses();
        assertInHand(chambers);
        assertInZone(Zone.USED_PILE, wesa);
    }

    /** Dark Side fires an Imperial Blaster at the Rebel Trooper (defense value 1) with destiny 2. */
    private boolean BlasterHits(VirtualTableScenario scn, boolean subtract) {
        var wesa = scn.GetLSCard("wesa");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, rebel, trooper);
        scn.AttachCardsTo(trooper, blaster);
        scn.MoveCardsToLSHand(wesa);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(blaster);
        scn.DSChooseCard(rebel);
        assertTrue(Offered(scn, VirtualTableScenario.LS, wesa));
        if (subtract)
            scn.LSPlayCard(wesa);
        scn.PassAllResponses();
        return rebel.isHit();
    }

    @Test
    public void WesaGottaGrandArmyUsedSubtractsOneFromJustDrawnWeaponDestiny() {
        var scn = GetScenario();
        assertTrue(BlasterHits(scn, false));
        assertFalse(BlasterHits(GetScenario(), true));
    }

    @Test
    public void WesaGottaGrandArmyLostMakesOpponentsUndercoverSpyWithYourGunganLost() {
        var scn = GetScenario();
        //test1: not without a Gungan at the same site
        //test2: with one the spy is lost
        var wesa = scn.GetLSCard("wesa");
        var gungan = scn.GetLSCard("gungan");
        var spy = scn.GetDSCard("spy");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, spy);
        scn.MakeCardGoUndercover(spy);
        scn.MoveCardsToLSHand(wesa);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(wesa, "spy")); //test1
        scn.MoveCardsToLocation(site, gungan);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(wesa, "spy");
        scn.LSChooseCard(spy);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, spy); //test2
        assertInZone(Zone.LOST_PILE, wesa); //test2
    }
}
