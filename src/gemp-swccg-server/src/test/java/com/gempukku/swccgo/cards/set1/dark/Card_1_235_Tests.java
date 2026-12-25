package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_235_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("demotion", "1_47");
                    put("report", "4_34");
                    put("planners", "1_60");
                    put("scomp", "1_108");
                    put("reinforcements", "1_106");
                    put("gift", "1_82");
                    put("panic", "1_103");
                    put("cocky", "1_76");
                    put("skywalkers", "1_110");
                    put("surprise", "1_113");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("obi", "1_21");
                    put("r2", "2_14");
                    put("bay", "1_129");
                    put("back", "1_95");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("boring", "1_235");
                    put("boring2", "1_235");
                    put("boring3", "1_235");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("dsTrooper", "1_194");
                    put("dsTrooper2", "1_194");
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
    public void BoringConversationAnywayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("boring").getBlueprint();

        assertEquals("Boring Conversation Anyway", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
    }

    private void CancelJustPlayed(VirtualTableScenario scn, PhysicalCardImpl boring, PhysicalCardImpl played) {
        scn.PassForceUseResponses();
        scn.DSPlayCard(boring);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(played) || scn.GetLSUsedPile().contains(played));
        assertTrue(scn.GetDSUsedPile().contains(boring));
    }

    @Test
    public void BoringConversationAnywayCancelsListedEffectsOnTable() {
        var scn = GetScenario();
        var demotion = scn.GetLSCard("demotion");
        var report = scn.GetLSCard("report");
        var planners = scn.GetLSCard("planners");
        var bay = scn.GetLSCard("bay");
        var boring = scn.GetDSCard("boring");
        var boring2 = scn.GetDSCard("boring2");
        var boring3 = scn.GetDSCard("boring3");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var dsTrooper = scn.GetDSCard("dsTrooper");

        //test1: Demotion
        //test2: Report To Lord Vader
        //test3: Rebel Planners
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, tarkin);
        scn.MoveCardsToDSHand(boring, boring2, boring3);
        scn.AttachCardsTo(tarkin, demotion);
        scn.AttachCardsTo(vader, report);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), dsTrooper);
        report.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, null, dsTrooper, Filters.sameCardId(dsTrooper));
        scn.AttachCardsTo(bay, planners);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(boring, "Demotion");
        scn.DSChooseCard(demotion);
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.GetLSLostPile().contains(demotion)); //test1
        scn.DSPlayCard(boring2, "Report");
        scn.DSChooseCard(report);
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.GetLSLostPile().contains(report)); //test2
        scn.DSPlayCard(boring3, "Planners");
        scn.DSChooseCard(planners);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(planners)); //test3
    }

    @Test
    public void BoringConversationAnywayCancelsBattleDestinyInterruptsAsTheyArePlayed() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var obi = scn.GetLSCard("obi");
        var gift = scn.GetLSCard("gift");
        var cocky = scn.GetLSCard("cocky");
        var skywalkers = scn.GetLSCard("skywalkers");
        var boring = scn.GetDSCard("boring");
        var boring2 = scn.GetDSCard("boring2");
        var boring3 = scn.GetDSCard("boring3");
        var vader = scn.GetDSCard("vader");

        //test1: none of the canceled Interrupts adds battle destiny
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, han, leia, obi, vader);
        scn.MoveCardsToLSHand(gift, cocky, skywalkers);
        scn.MoveCardsToDSHand(boring, boring2, boring3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(gift);
        CancelJustPlayed(scn, boring, gift);
        scn.DSPass();
        scn.LSPlayCard(cocky);
        CancelJustPlayed(scn, boring2, cocky);
        scn.DSPass();
        scn.LSPlayCard(skywalkers);
        CancelJustPlayed(scn, boring3, skywalkers);
        assertEquals(destinies, scn.GetLSBattleDestinyCount()); //test1
    }

    @Test
    public void BoringConversationAnywayCancelsRebelReinforcementsAsItIsPlayed() {
        var scn = GetScenario();
        var reinforcements = scn.GetLSCard("reinforcements");
        var boring = scn.GetDSCard("boring");
        var dsTrooper = scn.GetDSCard("dsTrooper");
        var dsTrooper2 = scn.GetDSCard("dsTrooper2");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dsTrooper, dsTrooper2);
        scn.MoveCardsToLSHand(reinforcements);
        scn.MoveCardsToDSHand(boring);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(reinforcements);
        CancelJustPlayed(scn, boring, reinforcements);
    }

    @Test
    public void BoringConversationAnywayCancelsScompLinkAccessAsItIsPlayed() {
        var scn = GetScenario();
        var scomp = scn.GetLSCard("scomp");
        var r2 = scn.GetLSCard("r2");
        var bay = scn.GetLSCard("bay");
        var boring = scn.GetDSCard("boring");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, r2);
        scn.MoveCardsToLSHand(scomp);
        scn.MoveCardsToDSHand(boring);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scomp);
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        CancelJustPlayed(scn, boring, scomp);
    }

    @Test
    public void BoringConversationAnywayCancelsPanicAsItIsPlayed() {
        var scn = GetScenario();
        var panic = scn.GetLSCard("panic");
        var trooper = scn.GetLSCard("trooper");
        var boring = scn.GetDSCard("boring");
        var vader = scn.GetDSCard("vader");

        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, vader);
        scn.MoveCardsToLSHand(panic);
        scn.MoveCardsToDSHand(boring);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.DSPass();
        scn.LSPlayCard(panic);
        CancelJustPlayed(scn, boring, panic);
    }

    @Test
    public void BoringConversationAnywayCancelsSurpriseAssaultAsItIsPlayed() {
        var scn = GetScenario();
        var surprise = scn.GetLSCard("surprise");
        var boring = scn.GetDSCard("boring");
        var vader = scn.GetDSCard("vader");

        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLSHand(surprise);
        scn.MoveCardsToDSHand(boring);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.DSPass();
        scn.LSPlayCard(surprise);
        CancelJustPlayed(scn, boring, surprise);
        assertTrue(scn.IsActiveForceDrain());
    }

    @Test
    public void BoringConversationAnywayMayNotCancelUnlistedInterrupt() {
        var scn = GetScenario();
        var back = scn.GetLSCard("back");
        var boring = scn.GetDSCard("boring");

        scn.StartGame();
        scn.MoveCardsToDSHand(boring);
        scn.MoveCardsToLSHand(back);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(back, "Reserve Deck");
        scn.PassForceUseResponses();
        scn.DSExpectDecision("Optional responses");

        assertFalse(scn.DSCardPlayAvailable(boring));
    }
}
