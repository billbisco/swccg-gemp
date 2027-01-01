package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_101_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blaster", "1_156");
                    put("armed", "108_2");
                    put("proficiency", "5_35");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("cease", "14_101");
                    put("droid", "14_80");
                    put("droid2", "14_80");
                    put("vader", "1_168");
                    put("naboo", "12_188");
                    put("fett", "5_91");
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
    public void CeaseFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cease").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CeaseFirePreventsAllWeaponsFromBeingFiredForRemainderOfBattle() {
        var scn = GetScenario();
        //test1: 2 Force are lost as the cost
        //test2: neither player may fire a weapon, a permanent weapon included
        //test3: weapons may be fired again in a later battle
        var blaster = scn.GetLSCard("blaster");
        var armed = scn.GetLSCard("armed");
        var luke = scn.GetLSCard("luke");
        var cease = scn.GetDSCard("cease");
        var naboo = scn.GetDSCard("naboo");
        var fett = scn.GetDSCard("fett");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(cease);
        scn.MoveCardsToLocation(site, luke, armed, fett);
        scn.AttachCardsTo(luke, blaster);
        scn.AttachCardsTo(fett, naboo);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(cease, "Prevent all weapons");
        scn.PassResponses("FORCE_LOSS_INITIATED");
        scn.PassForceDrainPendingResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test1
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(blaster)); //test2
        assertFalse(scn.LSCardActionAvailable(armed));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(naboo));
    }

    @Test
    public void CeaseFireKeepsForfeitOfYourBattleDroidsAtOneSiteFromBeingReducedForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: both battle droids at the chosen site
        //test2: not one at another site
        //test3: only for the rest of the turn
        var cease = scn.GetDSCard("cease");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var other = scn.GetLSStartingLocation();
        scn.MoveCardsToDSHand(cease);
        scn.MoveCardsToLocation(site, droid);
        scn.MoveCardsToLocation(other, droid2);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(cease, "Prevent battle droids");
        assertTrue(scn.DSHasCardChoicesAvailable(site, other));
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        var query = scn.game().getModifiersQuerying();
        assertTrue(query.isProhibitedFromHavingForfeitReduced(scn.gameState(), droid)); //test1
        assertFalse(query.isProhibitedFromHavingForfeitReduced(scn.gameState(), droid2)); //test2
        scn.SkipToLSTurn();
        assertFalse(query.isProhibitedFromHavingForfeitReduced(scn.gameState(), droid)); //test3
    }

    @Test
    public void CeaseFireHasNoDroidModeWithoutYourBattleDroidAtASite() {
        var scn = GetScenario();
        var cease = scn.GetDSCard("cease");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSHand(cease);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.SkipToDSTurn(Phase.CONTROL);

        assertFalse(scn.DSCardPlayAvailable(cease));
    }

    @Test
    public void CeaseFireCancelsBlasterProficiency() {
        var scn = GetScenario();
        var proficiency = scn.GetLSCard("proficiency");
        var blaster = scn.GetLSCard("blaster");
        var luke = scn.GetLSCard("luke");
        var cease = scn.GetDSCard("cease");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(cease);
        scn.MoveCardsToLSHand(proficiency);
        scn.MoveCardsToLocation(site, luke, vader);
        scn.AttachCardsTo(luke, blaster);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(blaster);
        scn.LSChooseCard(vader);
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSPlayCard(proficiency);
        scn.DSPlayCard(cease, "Cancel");
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, proficiency);
        assertInZone(Zone.USED_PILE, cease);
    }
}
