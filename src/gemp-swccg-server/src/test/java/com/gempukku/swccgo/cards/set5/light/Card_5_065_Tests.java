package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_065_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("put", "5_65");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("rifle", "1_317");
                    put("bossk", "4_92");
                    put("back", "5_136");
                    put("res", "4_146");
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
    public void PutThatDownStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("put").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** A stormtrooper targets a card at the Marketplace with an Imperial blaster in battle; Light Side has this much Force. */
    private void TrooperTargets(VirtualTableScenario scn, int force, PhysicalCardImpl target) {
        var put = scn.GetLSCard("put");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, trooper, luke, target);
        scn.AttachCardsTo(trooper, rifle);
        scn.MoveCardsToLSHand(put);
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(target);
        scn.PassForceUseResponses();
        scn.LSExpectDecision("ptional responses");
    }

    @Test
    public void PutThatDownCancelsWeaponTargetingOfYourCharacterDuringBattleForThreeForce() {
        var scn = GetScenario();
        //test1: the 7 would have 'hit' Luke
        var put = scn.GetLSCard("put");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        TrooperTargets(scn, 3, luke);
        scn.LSPlayCard(put, "Cancel weapon targeting");
        scn.PassAllResponses();
        assertFalse(luke.isHit()); //test1
        assertEquals(0, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, put);
        scn.LSExpectDecision("weapons segment");
    }

    @Test
    public void PutThatDownDeclinedLetsWeaponHit() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        TrooperTargets(scn, 3, luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
    }

    @Test
    public void PutThatDownCannotBePlayedWithOnlyTwoForce() {
        var scn = GetScenario();
        var put = scn.GetLSCard("put");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        TrooperTargets(scn, 2, luke);
        assertFalse(scn.LSCardPlayAvailable(put));
    }

    @Test
    public void PutThatDownCancelsDoubleBack() {
        var scn = GetScenario();
        //test1: Bossk stays in the Lost Pile
        var put = scn.GetLSCard("put");
        var bossk = scn.GetDSCard("bossk");
        var back = scn.GetDSCard("back");

        scn.StartGame();
        scn.MoveCardsToTopOfDSLostPile(bossk);
        scn.MoveCardsToDSHand(back);
        scn.MoveCardsToLSHand(put);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.DSPlayCard(back);
        scn.PassForceUseResponses();
        scn.LSPlayCard(put, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, bossk, back); //test1
        assertInZone(Zone.USED_PILE, put);
    }

    @Test
    public void PutThatDownCancelsResLukRaauf() {
        var scn = GetScenario();
        //test1: Dark Side's lone bounty hunter defending gets no extra battle destiny
        var put = scn.GetLSCard("put");
        var luke = scn.GetLSCard("luke");
        var bossk = scn.GetDSCard("bossk");
        var res = scn.GetDSCard("res");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bossk, luke);
        scn.MoveCardsToDSHand(res);
        scn.MoveCardsToLSHand(put);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();
        scn.LSPass();
        scn.DSPlayCard(res);
        scn.LSPlayCard(put, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, res);
        assertInZone(Zone.USED_PILE, put);
        assertEquals(0, scn.GetDSBattleDestinyCount()); //test1
    }
}
